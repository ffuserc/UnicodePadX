package com.charshine.app

import java.io.ByteArrayOutputStream

/**
 * 把「手绘/拼字」字形合并进已有的 TrueType 字体（glyf 轮廓）。
 * 追加新字形并重写 cmap / loca / glyf / hmtx / hhea / maxp / post，其余表原样保留。
 * 只支持带 glyf 表的 TrueType（0x00010000 / 'true'），不支持 CFF（OTTO）和 TTC。
 */
object FontMerge {

    private class Buf {
        val out = ByteArrayOutputStream()
        fun u8(v: Int) { out.write(v and 0xFF) }
        fun u16(v: Int) { u8(v ushr 8); u8(v) }
        fun s16(v: Int) { u16(v and 0xFFFF) }
        fun u32(v: Int) { u16(v ushr 16); u16(v) }
        fun bytes(b: ByteArray) { out.write(b) }
        fun toByteArray(): ByteArray = out.toByteArray()
    }

    private fun u16(b: ByteArray, o: Int): Int =
        ((b[o].toInt() and 0xFF) shl 8) or (b[o + 1].toInt() and 0xFF)

    private fun s16(b: ByteArray, o: Int): Int = u16(b, o).toShort().toInt()

    private fun u32(b: ByteArray, o: Int): Int = (u16(b, o) shl 16) or u16(b, o + 2)

    private fun putU16(b: ByteArray, o: Int, v: Int) {
        b[o] = (v ushr 8).toByte()
        b[o + 1] = v.toByte()
    }

    private fun putS16(b: ByteArray, o: Int, v: Int) = putU16(b, o, v and 0xFFFF)

    private fun putU32(b: ByteArray, o: Int, v: Int) {
        putU16(b, o, v ushr 16)
        putU16(b, o + 2, v)
    }

    private fun pad4(b: ByteArray): ByteArray {
        val n = (b.size + 3) and 3.inv()
        return if (n == b.size) b else b.copyOf(n)
    }

    private fun tableChecksum(b: ByteArray): Int {
        var sum = 0
        var i = 0
        while (i < b.size) {
            var v = 0
            for (k in 0 until 4) v = (v shl 8) or (if (i + k < b.size) (b[i + k].toInt() and 0xFF) else 0)
            sum += v
            i += 4
        }
        return sum
    }

    /** 把 glyph 写进 glyf（坐标按 upm/1000 缩放），返回 [xMin,yMin,xMax,yMax]，空轮廓返回 null */
    private fun writeGlyph(out: ByteArrayOutputStream, contours: List<List<GlyphPoint>>, scale: Double): IntArray? {
        val cs = contours.filter { it.isNotEmpty() }
        if (cs.isEmpty()) return null
        val pts = ArrayList<GlyphPoint>()
        for (ct in cs) for (p in ct) {
            pts.add(GlyphPoint(Math.round(p.x * scale).toInt(), Math.round(p.y * scale).toInt()))
        }
        if (pts.isEmpty()) return null
        var xMin = pts[0].x
        var xMax = pts[0].x
        var yMin = pts[0].y
        var yMax = pts[0].y
        for (p in pts) {
            if (p.x < xMin) xMin = p.x
            if (p.x > xMax) xMax = p.x
            if (p.y < yMin) yMin = p.y
            if (p.y > yMax) yMax = p.y
        }
        val b = Buf()
        b.s16(cs.size)
        b.s16(xMin); b.s16(yMin); b.s16(xMax); b.s16(yMax)
        var e = 0
        for (ct in cs) {
            e += ct.size
            b.u16(e - 1)
        }
        b.u16(0)
        for (i in pts.indices) b.u8(0x01)
        var prevX = 0
        for (p in pts) {
            b.s16(p.x - prevX)
            prevX = p.x
        }
        var prevY = 0
        for (p in pts) {
            b.s16(p.y - prevY)
            prevY = p.y
        }
        out.write(b.toByteArray())
        return intArrayOf(xMin, yMin, xMax, yMax)
    }

    fun merge(base: ByteArray, glyphs: Map<Int, List<List<GlyphPoint>>>): ByteArray? {
        try {
            if (base.size < 12) return null
            val sfnt = u32(base, 0)
            if (sfnt != 0x00010000 && sfnt != 0x74727565) return null // 'true'
            val numTables = u16(base, 4)
            if (12 + numTables * 16 > base.size) return null
            val tables = LinkedHashMap<String, ByteArray>()
            for (i in 0 until numTables) {
                val p = 12 + i * 16
                val tag = String(base, p, 4, Charsets.US_ASCII)
                val off = u32(base, p + 8)
                val len = u32(base, p + 12)
                if (off < 0 || len < 0 || off + len > base.size) return null
                tables[tag] = base.copyOfRange(off, off + len)
            }
            val head = tables["head"] ?: return null
            val hhea = tables["hhea"] ?: return null
            val maxp = tables["maxp"] ?: return null
            val hmtx = tables["hmtx"] ?: return null
            val cmap = tables["cmap"] ?: return null
            val loca = tables["loca"] ?: return null
            val glyf = tables["glyf"] ?: return null
            if (head.size < 54 || hhea.size < 36 || maxp.size < 32) return null
            if (u32(maxp, 0) != 0x00010000) return null
            val upm = u16(head, 18)
            if (upm <= 0) return null
            val scale = upm / 1000.0
            val indexToLocFormat = s16(head, 50)
            val oldNum = u16(maxp, 4)
            if (oldNum <= 0) return null
            val numberOfHMetrics = u16(hhea, 34)
            if (numberOfHMetrics <= 0 || numberOfHMetrics > oldNum) return null
            if (indexToLocFormat == 1 && (oldNum + 1) * 4 > loca.size) return null
            if (indexToLocFormat == 0 && (oldNum + 1) * 2 > loca.size) return null

            fun locaAt(gid: Int): Int =
                if (indexToLocFormat == 1) u32(loca, gid * 4) else u16(loca, gid * 2) * 2

            val oldAdv = IntArray(oldNum)
            val oldLsb = IntArray(oldNum)
            var lastAdv = upm
            for (gid in 0 until oldNum) {
                if (gid < numberOfHMetrics) {
                    lastAdv = u16(hmtx, gid * 4)
                    oldAdv[gid] = lastAdv
                    oldLsb[gid] = s16(hmtx, gid * 4 + 2)
                } else {
                    oldAdv[gid] = lastAdv
                    oldLsb[gid] = s16(hmtx, numberOfHMetrics * 4 + (gid - numberOfHMetrics) * 2)
                }
            }

            val customCps = glyphs.keys.filter { it in 0..0x10FFFF && it !in 0xD800..0xDFFF }.sorted()
            if (customCps.isEmpty()) return base.copyOf()
            val newNum = oldNum + customCps.size

            val glyfOut = ByteArrayOutputStream(glyf.size + 4096)
            glyfOut.write(glyf)
            while (glyfOut.size() % 4 != 0) glyfOut.write(0)

            val offsets = ArrayList<Int>(newNum + 1)
            for (gid in 0 until oldNum) offsets.add(locaAt(gid))
            offsets.add(glyfOut.size())

            var bxMin = s16(head, 36)
            var byMin = s16(head, 38)
            var bxMax = s16(head, 40)
            var byMax = s16(head, 42)
            var maxPoints = u16(maxp, 6)
            var maxContours = u16(maxp, 8)

            val newAdv = IntArray(customCps.size)
            val newLsb = IntArray(customCps.size)
            val newGids = IntArray(customCps.size)
            for ((idx, cp) in customCps.withIndex()) {
                val contours = glyphs[cp] ?: emptyList()
                var nPts = 0
                for (ct in contours) nPts += ct.size
                if (nPts > maxPoints) maxPoints = nPts
                if (contours.size > maxContours) maxContours = contours.size
                val box = writeGlyph(glyfOut, contours, scale)
                if (box != null) {
                    if (box[0] < bxMin) bxMin = box[0]
                    if (box[1] < byMin) byMin = box[1]
                    if (box[2] > bxMax) bxMax = box[2]
                    if (box[3] > byMax) byMax = box[3]
                    newLsb[idx] = box[0]
                }
                newAdv[idx] = upm
                newGids[idx] = oldNum + idx
                while (glyfOut.size() % 4 != 0) glyfOut.write(0)
                offsets.add(glyfOut.size())
            }
            val glyfBytes = glyfOut.toByteArray()

            val locaBuf = Buf()
            for (v in offsets) locaBuf.u32(v)
            val locaBytes = locaBuf.toByteArray()

            val headBytes = head.copyOf()
            putU32(headBytes, 8, 0)
            putS16(headBytes, 36, bxMin)
            putS16(headBytes, 38, byMin)
            putS16(headBytes, 40, bxMax)
            putS16(headBytes, 42, byMax)
            putU16(headBytes, 50, 1)

            val hheaBytes = hhea.copyOf()
            putU16(hheaBytes, 34, newNum)
            val awm = maxOf(u16(hhea, 10), upm)
            putU16(hheaBytes, 10, awm)

            val maxpBytes = maxp.copyOf()
            putU16(maxpBytes, 4, newNum)
            putU16(maxpBytes, 6, maxPoints)
            putU16(maxpBytes, 8, maxContours)

            val hmtxBuf = Buf()
            for (gid in 0 until oldNum) {
                hmtxBuf.u16(oldAdv[gid])
                hmtxBuf.s16(oldLsb[gid])
            }
            for (i in customCps.indices) {
                hmtxBuf.u16(newAdv[i])
                hmtxBuf.s16(newLsb[i])
            }
            val hmtxBytes = hmtxBuf.toByteArray()

            val map = HashMap<Int, Int>()
            map.putAll(readCmap(cmap))
            for (i in customCps.indices) map[customCps[i]] = newGids[i]
            val cmapBytes = buildCmap(map)

            val oldPost = tables["post"]
            val postBuf = Buf()
            postBuf.u32(0x00030000)
            if (oldPost != null && oldPost.size >= 32) {
                postBuf.bytes(oldPost.copyOfRange(4, 32))
            } else {
                postBuf.u32(0)
                postBuf.s16(-100); postBuf.s16(50)
                postBuf.u32(0); postBuf.u32(0); postBuf.u32(0); postBuf.u32(0); postBuf.u32(0)
            }
            val postBytes = postBuf.toByteArray()

            val newTables = LinkedHashMap<String, ByteArray>()
            newTables.putAll(tables)
            newTables.remove("vhea")
            newTables.remove("vmtx")
            newTables.remove("VORG")
            newTables["head"] = headBytes
            newTables["hhea"] = hheaBytes
            newTables["maxp"] = maxpBytes
            newTables["hmtx"] = hmtxBytes
            newTables["cmap"] = cmapBytes
            newTables["loca"] = locaBytes
            newTables["glyf"] = glyfBytes
            newTables["post"] = postBytes
            val os2 = tables["OS/2"]
            if (os2 != null && os2.size >= 68) {
                val o = os2.copyOf()
                val minCp = map.keys.minOrNull() ?: 0
                val maxCp = map.keys.maxOrNull() ?: 0
                putU16(o, 64, minOf(minCp, 0xFFFF))
                putU16(o, 66, minOf(maxCp, 0xFFFF))
                newTables["OS/2"] = o
            }

            val tags = newTables.keys.sorted()
            val n = tags.size
            var searchRange = 1
            var entrySelector = 0
            while (searchRange * 2 <= n) {
                searchRange *= 2
                entrySelector++
            }
            searchRange *= 16
            val rangeShift = n * 16 - searchRange

            val out = Buf()
            out.u32(0x00010000)
            out.u16(n)
            out.u16(searchRange)
            out.u16(entrySelector)
            out.u16(rangeShift)
            var offset = 12 + n * 16
            val offsetsMap = LinkedHashMap<String, Int>()
            for (tag in tags) {
                offsetsMap[tag] = offset
                offset += pad4(newTables[tag]!!).size
            }
            for (tag in tags) {
                val data = newTables[tag]!!
                out.bytes(tag.toByteArray(Charsets.US_ASCII))
                out.u32(tableChecksum(pad4(data)))
                out.u32(offsetsMap[tag]!!)
                out.u32(data.size)
            }
            for (tag in tags) out.bytes(pad4(newTables[tag]!!))

            val font = out.toByteArray()
            val headOff = offsetsMap["head"] ?: return font
            val total = tableChecksum(font)
            val adj = 0xB1B0AFBA.toInt() - total
            putU32(font, headOff + 8, adj)
            return font
        } catch (t: Throwable) {
            return null
        }
    }

    // ------------------------------------------------------------ cmap

    private fun readCmap(cmap: ByteArray): Map<Int, Int> {
        var bestScore = -1
        var bestMap: Map<Int, Int>? = null
        val n = u16(cmap, 2)
        for (i in 0 until n) {
            val rec = 4 + i * 8
            if (rec + 8 > cmap.size) break
            val plat = u16(cmap, rec)
            val enc = u16(cmap, rec + 2)
            val off = u32(cmap, rec + 4)
            if (off < 0 || off + 4 > cmap.size) continue
            val fmt = u16(cmap, off)
            val map: Map<Int, Int>? = when (fmt) {
                4 -> readCmap4(cmap, off)
                12 -> readCmap12(cmap, off)
                6 -> readCmap6(cmap, off)
                else -> null
            }
            if (map == null || map.isEmpty()) continue
            val score = when {
                plat == 3 && enc == 10 -> 5
                plat == 3 && enc == 1 -> 4
                plat == 0 -> 3
                plat == 1 -> 1
                else -> 0
            }
            if (score > bestScore) {
                bestScore = score
                bestMap = map
            }
        }
        return bestMap ?: emptyMap()
    }

    private fun readCmap4(cmap: ByteArray, off: Int): HashMap<Int, Int> {
        val out = HashMap<Int, Int>()
        val segCount = u16(cmap, off + 6) / 2
        val endOff = off + 14
        val startOff = endOff + segCount * 2 + 2
        val deltaOff = startOff + segCount * 2
        val rangeOff = deltaOff + segCount * 2
        if (rangeOff + segCount * 2 > cmap.size) return out
        for (i in 0 until segCount) {
            val end = u16(cmap, endOff + i * 2)
            val start = u16(cmap, startOff + i * 2)
            if (start > end) continue
            val delta = s16(cmap, deltaOff + i * 2)
            val ro = u16(cmap, rangeOff + i * 2)
            for (cp in start..end) {
                if (cp == 0xFFFF) continue
                val gid: Int = if (ro == 0) {
                    (cp + delta) and 0xFFFF
                } else {
                    val addr = rangeOff + i * 2 + ro + (cp - start) * 2
                    if (addr + 2 > cmap.size) 0 else {
                        val g = u16(cmap, addr)
                        if (g == 0) 0 else (g + delta) and 0xFFFF
                    }
                }
                if (gid != 0) out[cp] = gid
            }
        }
        return out
    }

    private fun readCmap12(cmap: ByteArray, off: Int): HashMap<Int, Int> {
        val out = HashMap<Int, Int>()
        val nGroups = u32(cmap, off + 12)
        if (nGroups < 0 || nGroups > 200000) return out
        for (g in 0 until nGroups) {
            val p = off + 16 + g * 12
            if (p + 12 > cmap.size) break
            val st = u32(cmap, p)
            val en = u32(cmap, p + 4)
            val gidStart = u32(cmap, p + 8)
            if (st < 0 || en > 0x10FFFF || st > en) continue
            for (cp in st..en) {
                val gid = gidStart + (cp - st)
                if (gid > 0) out[cp] = gid
            }
        }
        return out
    }

    private fun readCmap6(cmap: ByteArray, off: Int): HashMap<Int, Int> {
        val out = HashMap<Int, Int>()
        val first = u16(cmap, off + 6)
        val count = u16(cmap, off + 8)
        for (i in 0 until count) {
            val gid = u16(cmap, off + 10 + i * 2)
            if (gid != 0) out[first + i] = gid
        }
        return out
    }

    private fun buildCmap(map: Map<Int, Int>): ByteArray {
        val f4 = buildCmap4(map)
        val f12 = buildCmap12(map)
        val recs = ArrayList<IntArray>() // [platform, enc, offset]
        val body = Buf()
        val headerLen = if (f4 != null) 4 + 2 * 8 else 4 + 8
        if (f4 != null) {
            recs.add(intArrayOf(3, 1, headerLen))
            body.bytes(f4)
        }
        recs.add(intArrayOf(3, 10, headerLen + (if (f4 != null) f4.size else 0)))
        body.bytes(f12)
        val b = Buf()
        b.u16(0)
        b.u16(recs.size)
        for (r in recs) {
            b.u16(r[0]); b.u16(r[1]); b.u32(r[2])
        }
        b.bytes(body.toByteArray())
        return b.toByteArray()
    }

    private fun buildCmap4(map: Map<Int, Int>): ByteArray? {
        val cps = map.keys.filter { it in 0..0xFFFE && (map[it] ?: 0) != 0 }.sorted()
        if (cps.isEmpty()) return null
        val segs = ArrayList<IntArray>()
        var st = cps[0]
        var en = cps[0]
        var delta = ((map[st]!! - st) and 0xFFFF)
        for (i in 1 until cps.size) {
            val cp = cps[i]
            val gid = map[cp]!!
            val d = (gid - cp) and 0xFFFF
            if (cp == en + 1 && d == delta) {
                en = cp
            } else {
                segs.add(intArrayOf(st, en, delta))
                st = cp; en = cp; delta = d
            }
        }
        segs.add(intArrayOf(st, en, delta))
        segs.add(intArrayOf(0xFFFF, 0xFFFF, 1))
        val segCount = segs.size
        val length = 16 + segCount * 8
        if (length > 65535) return null
        var sr = 1
        var es = 0
        while (sr * 2 <= segCount) { sr *= 2; es++ }
        val b = Buf()
        b.u16(4)
        b.u16(length)
        b.u16(0)
        b.u16(segCount * 2)
        b.u16(sr * 2)
        b.u16(es)
        b.u16(segCount * 2 - sr * 2)
        for (s in segs) b.u16(s[1])
        b.u16(0)
        for (s in segs) b.u16(s[0])
        for (s in segs) b.s16(s[2])
        for (i in 0 until segCount) b.u16(0)
        return b.toByteArray()
    }

    private fun buildCmap12(map: Map<Int, Int>): ByteArray {
        val cps = map.keys.filter { (map[it] ?: 0) != 0 }.sorted()
        val groups = ArrayList<IntArray>()
        if (cps.isNotEmpty()) {
            var st = cps[0]
            var en = cps[0]
            var g0 = map[st]!!
            for (i in 1 until cps.size) {
                val cp = cps[i]
                val gid = map[cp]!!
                if (cp == en + 1 && gid == (map[en] ?: 0) + 1) {
                    en = cp
                } else {
                    groups.add(intArrayOf(st, en, g0))
                    st = cp; en = cp; g0 = gid
                }
            }
            groups.add(intArrayOf(st, en, g0))
        }
        val len = 16 + groups.size * 12
        val b = Buf()
        b.u16(12)
        b.u16(0)
        b.u32(len)
        b.u32(0)
        b.u32(groups.size)
        for (g in groups) {
            b.u32(g[0]); b.u32(g[1]); b.u32(g[2])
        }
        return b.toByteArray()
    }
}
