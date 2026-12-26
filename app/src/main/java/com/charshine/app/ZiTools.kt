package com.charshine.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** zi.tools（字统网）组字接口的小封装（非官方文档，前端逆向所得） */
object ZiTools {

    private fun get(url: String): String? {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(url).openConnection() as HttpURLConnection)
            conn.connectTimeout = 8000
            conn.readTimeout = 20000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 UnicodePadX")
            conn.setRequestProperty("Accept", "application/json")
            val code = conn.responseCode
            if (code !in 200..299) return null
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (t: Throwable) {
            return null
        } finally {
            try { conn?.disconnect() } catch (t: Throwable) { }
        }
    }

    private fun enc(s: String): String = try {
        URLEncoder.encode(s, "UTF-8")
    } catch (t: Throwable) {
        s
    }

    /** 直接按 zuids（如 ⿱龍⿰龍龍、⿱口⿰口口）取合成字形；绕过 lookup 的已有字符匹配 */
    fun composeDirect(zuids: String): Pair<List<List<GlyphPoint>>, String>? {
        if (zuids.isBlank()) return null
        val t = get("https://zi.tools/api/ids/zu/${enc(zuids)}") ?: return null
        return try {
            val j = JSONObject(t)
            val svg = j.optString("svg", "")
            if (svg.isEmpty()) return null
            val cs = GlyphFont.parseZiSvg(svg, unionOrientation = true)
            if (cs.isEmpty()) null else cs to "zi.tools 组字：$zuids"
        } catch (t: Throwable) {
            null
        }
    }

    /** 根据 IDS（如 ⿰女力、⿱亠口）从 zi.tools 取合成字形轮廓；返回 (轮廓, 说明) */
    fun compose(ids: String): Pair<List<List<GlyphPoint>>, String>? {
        if (ids.isBlank()) return null
        val t = get("https://zi.tools/api/ids/lookupidsasync/${enc(ids)}?replace_token") ?: return null
        val root = try { JSONObject(t) } catch (e: Throwable) { return null }

        // 找结果对象（键形如 ⿰女力 或 ⿰女龘.）
        var res: JSONObject? = root.optJSONObject(ids)
        if (res == null) {
            val keys = root.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (k == "font" || k == "replaced_map" || k == "__zi") continue
                val v = root.optJSONObject(k) ?: continue
                if (v.has("zuids") || v.has("lv0") || v.has("lv1")) {
                    res = v
                    break
                }
            }
        }
        if (res == null) return null

        // 1) 动态组字：先拿 zuids，再调 /api/ids/zu/{zuids} 取 svg
        val zuids = res.optString("zuids", "")
        if (zuids.isNotEmpty()) {
            val t2 = get("https://zi.tools/api/ids/zu/${enc(zuids)}") ?: return null
            val j2 = try { JSONObject(t2) } catch (e: Throwable) { return null }
            val svg = j2.optString("svg", "")
            if (svg.isNotEmpty()) {
                val cs = GlyphFont.parseZiSvg(svg, unionOrientation = true)
                if (cs.isNotEmpty()) return cs to "zi.tools 动态组字"
            }
        }

        // 2) 命中已有字符：用 /font 里的 svg 路径
        val id = res.optJSONObject("lv1")?.optString("id", "")?.takeIf { it.isNotEmpty() }
            ?: res.optJSONObject("lv0")?.optString("id", "")?.trimEnd('.')?.takeIf { it.isNotEmpty() }
        if (!id.isNullOrEmpty()) {
            val path = root.optJSONObject("font")?.optString(id, "") ?: ""
            if (path.isNotEmpty()) {
                val cs = GlyphFont.parseZiSvg(path)
                if (cs.isNotEmpty()) {
                    return cs to "zi.tools 匹配到字符 $id（${UnicodeInfo.formatCp(id.codePointAt(0))}）"
                }
            }
        }
        return null
    }
}
