package com.charshine.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** 从 GitHub Releases 检查更新 */
object UpdateChecker {
    const val REPO = "ffuserc/UnicodePadX"

    data class Info(val version: String, val tag: String, val url: String, val apkUrl: String?, val body: String)

    private fun get(url: String): String? {
        var conn: HttpURLConnection? = null
        try {
            conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000
            conn.readTimeout = 15000
            conn.setRequestProperty("User-Agent", "UnicodePadX")
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            if (conn.responseCode !in 200..299) return null
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (t: Throwable) {
            return null
        } finally {
            try { conn?.disconnect() } catch (t: Throwable) { }
        }
    }

    /** 取最新 Release；返回 null 表示失败/没发布 */
    fun latest(): Info? {
        val s = get("https://api.github.com/repos/$REPO/releases/latest") ?: return null
        return try {
            val o = JSONObject(s)
            val tag = o.optString("tag_name", "")
            val version = tag.removePrefix("v").removePrefix("V").trim()
            if (version.isEmpty()) return null
            var apk: String? = null
            val assets = o.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val u = assets.getJSONObject(i).optString("browser_download_url", "")
                    if (u.endsWith(".apk", true)) {
                        apk = u
                        break
                    }
                }
            }
            val body = o.optString("body", "").trim().let { if (it.length > 1200) it.take(1200) + "\n…" else it }
            Info(version, tag, o.optString("html_url", ""), apk, body)
        } catch (t: Throwable) {
            null
        }
    }

    /** latest > current ? */
    fun isNewer(latest: String, current: String): Boolean {
        val a = latest.split(".").map { it.toIntOrNull() ?: 0 }
        val b = current.split(".").map { it.toIntOrNull() ?: 0 }
        val n = maxOf(a.size, b.size)
        for (i in 0 until n) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }
}
