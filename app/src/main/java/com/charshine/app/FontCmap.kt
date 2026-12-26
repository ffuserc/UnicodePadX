package com.charshine.app

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** 解析字体文件 cmap 表，得到该字体覆盖的全部 Unicode 码位 */
object FontCmap {

    fun readCodePoints(context: Context, entry: FontStore.FontEntry): List<Int> {
        val data: ByteArray = try {
            when {
                entry.asset != null -> context.assets.open(entry.asset).use { it.readBytes() }
                entry.file != null -> entry.file.readBytes()
                else -> return emptyList()
            }
        } catch (t: Throwable) {
            return emptyList()
        }
        return parse(data)
    }

    fun parse(data: ByteArray): List<Int> {
        try {
            val buf = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN)
            if (buf.limit() < 12) return emptyList()
            var base = 0
            val sig = buf.getInt(0)
            if (sig == 0x74746366) { // 'ttcf' 字体集合：取第一个字体
                if (buf.limit() < 16) return emptyList()
                base = buf.getInt(12)
            }
            val numTables = buf.getShort(base + 4).toInt() and 0xFFFF
            var cmapOff = -1
            for (i in 0 until numTables) {
                val p = base + 12 + i * 16
                if (p + 16 > buf.limit()) break
                if (buf.getInt(p) == 0x636D6170) { // 'cmap'
                    cmapOff = buf.getInt(p + 8)
                    break
                }
            }
            if (cmapOff < 0 || cmapOff + 4 > buf.limit()) return emptyList()

            val present = BooleanArray(0x110000)
            val numSub = buf.getShort(cmapOff + 2).toInt() and 0xFFFF
            for (i in 0 until numSub) {
                val rec = cmapOff + 4 + i * 8
                if (rec + 8 > buf.limit()) break
                val sub = cmapOff + buf.getInt(rec + 4)
                if (sub < 0 || sub + 4 > buf.limit()) continue
                when (buf.getShort(sub).toInt() and 0xFFFF) {
                    4 -> parseFormat4(buf, sub, present)
                    12 -> parseFormat12(buf, sub, present)
                }
            }

            var n = 0
            for (b in present) if (b) n++
            val out = ArrayList<Int>(n)
            for (cp in 0..0x10FFFF) if (present[cp]) out.add(cp)
            return out
        } catch (t: Throwable) {
            return emptyList()
        }
    }

    private fun parseFormat4(buf: ByteBuffer, s: Int, out: BooleanArray) {
        if (s + 14 > buf.limit()) return
        val segCount = (buf.getShort(s + 6).toInt() and 0xFFFF) / 2
        val endOff = s + 14
        val startOff = endOff + segCount * 2 + 2
        val deltaOff = startOff + segCount * 2
        val rangeOff = deltaOff + segCount * 2
        if (rangeOff + segCount * 2 > buf.limit()) return
        for (i in 0 until segCount) {
            val end = buf.getShort(endOff + i * 2).toInt() and 0xFFFF
            val start = buf.getShort(startOff + i * 2).toInt() and 0xFFFF
            val delta = buf.getShort(deltaOff + i * 2).toInt()
            val ro = buf.getShort(rangeOff + i * 2).toInt() and 0xFFFF
            if (start > end || start == 0xFFFF) continue
            for (cp in start..end) {
                val gid: Int
                if (ro == 0) {
                    gid = (cp + delta) and 0xFFFF
                } else {
                    val idx = rangeOff + i * 2 + ro + (cp - start) * 2
                    gid = if (idx + 2 > buf.limit()) 0 else {
                        val g = buf.getShort(idx).toInt() and 0xFFFF
                        if (g == 0) 0 else (g + delta) and 0xFFFF
                    }
                }
                if (gid != 0 && cp <= 0x10FFFF) out[cp] = true
            }
        }
    }

    private fun parseFormat12(buf: ByteBuffer, s: Int, out: BooleanArray) {
        if (s + 16 > buf.limit()) return
        val nGroups = buf.getInt(s + 12)
        if (nGroups < 0 || nGroups > 200000) return
        for (i in 0 until nGroups) {
            val p = s + 16 + i * 12
            if (p + 12 > buf.limit()) break
            val start = buf.getInt(p)
            val end = buf.getInt(p + 4)
            val gidStart = buf.getInt(p + 8)
            if (start < 0 || end > 0x10FFFF || start > end) continue
            for (cp in start..end) {
                if (gidStart + (cp - start) != 0) out[cp] = true
            }
        }
    }
}
