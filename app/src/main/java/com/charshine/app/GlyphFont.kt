package com.charshine.app

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** 手绘字形数据点（字体单位：1000 upm，字高 800） */
data class GlyphPoint(val x: Int, val y: Int)

/** 实现：把画板上的笔画转成 TrueType 轮廓，并生成/读取一个最小 TTF 字体 */
object GlyphFont {

    const val UNITS = 1000
    const val CAP = 800

    // ---------------------------------------------------------------- 画 → 轮廓

    /** 归一化笔画（0..1，左上原点）→ 字形轮廓（沿笔画铺圆点，同一方向，nonzero 填充即平滑圆头粗线） */
    fun strokesToContours(
        strokes: List<List<Pair<Float, Float>>>,
        width: Float = 48f,
    ): List<List<GlyphPoint>> {
        val out = ArrayList<List<GlyphPoint>>()
        val r = width / 2f
        val seg = 16
        for (s0 in strokes) {
            if (s0.isEmpty()) continue
            val pts = ArrayList<Pair<Float, Float>>()
            for ((nx, ny) in s0) {
                val x = nx * UNITS
                val y = (1f - ny) * CAP
                if (pts.isEmpty() || hypot(x - pts[pts.size - 1].first, y - pts[pts.size - 1].second) >= 6f) {
                    pts.add(x to y)
                }
            }
            if (pts.isEmpty()) continue
            for (p in pts) {
                val cx = p.first
                val cy = p.second
                val c = ArrayList<GlyphPoint>(seg)
                for (k in 0 until seg) {
                    val a = -k * 2.0 * Math.PI / seg
                    c.add(GlyphPoint((cx + r * Math.cos(a)).toInt(), (cy + r * Math.sin(a)).toInt()))
                }
                out.add(c)
            }
        }
        return out
    }

    // ---------------------------------------------------------------- 部件拼字

    /** 用 Paint.getTextPath 取一个字符的轮廓（多条闭合轮廓 → 点列），坐标已翻成 y 向上 */
    fun glyphContours(tf: android.graphics.Typeface?, text: String): List<List<Pair<Float, Float>>> {
        if (text.isEmpty()) return emptyList()
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        if (tf != null) paint.typeface = tf
        paint.textSize = 1000f
        val path = android.graphics.Path()
        paint.getTextPath(text, 0, text.length, 0f, 0f, path)
        val out = ArrayList<List<Pair<Float, Float>>>()
        val pm = android.graphics.PathMeasure(path, false)
        var guard = 0
        do {
            val len = pm.length
            if (len > 0.01f) {
                val n = (len / 6f).toInt().coerceIn(24, 2000)
                val pts = ArrayList<Pair<Float, Float>>(n)
                val pos = FloatArray(2)
                for (i in 0 until n) {
                    pm.getPosTan(len * i / n, pos, null)
                    pts.add(pos[0] to -pos[1])
                }
                out.add(pts)
            }
            guard++
        } while (guard < 64 && pm.nextContour())
        return out
    }

    /** 把一组轮廓等比缩放并居中到目标框 [x0,x1]×[y0,y1] */
    fun fitContours(
        src: List<List<Pair<Float, Float>>>,
        x0: Float, x1: Float, y0: Float, y1: Float,
    ): List<List<GlyphPoint>> {
        if (src.isEmpty()) return emptyList()
        var minX = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var has = false
        for (ct in src) for (p in ct) {
            if (!has) { minX = p.first; maxX = p.first; minY = p.second; maxY = p.second; has = true }
            else {
                if (p.first < minX) minX = p.first
                if (p.first > maxX) maxX = p.first
                if (p.second < minY) minY = p.second
                if (p.second > maxY) maxY = p.second
            }
        }
        if (!has) return emptyList()
        val w = x1 - x0
        val h = y1 - y0
        val sw = maxX - minX
        val sh = maxY - minY
        if (sw <= 0f || sh <= 0f) return emptyList()
        val k = minOf(w / sw, h / sh)
        val cx = (x0 + x1) / 2f
        val cy = (y0 + y1) / 2f
        val mx = (minX + maxX) / 2f
        val my = (minY + maxY) / 2f
        val out = ArrayList<List<GlyphPoint>>()
        for (ct in src) {
            val l = ArrayList<GlyphPoint>(ct.size)
            for (p in ct) {
                val x = cx + (p.first - mx) * k
                val y = cy + (p.second - my) * k
                l.add(GlyphPoint(x.toInt(), y.toInt()))
            }
            out.add(l)
        }
        return out
    }

    /** 左右结构拼字：左部件占左半，右部件占右半（比如 女 + 力 → 左边女字旁，右边力字旁） */
    fun composeLeftRight(
        tf: android.graphics.Typeface?,
        left: String,
        right: String,
    ): List<List<GlyphPoint>> {
        val out = ArrayList<List<GlyphPoint>>()
        out.addAll(fitContours(glyphContours(tf, left), 30f, 480f, 40f, 760f))
        out.addAll(fitContours(glyphContours(tf, right), 520f, 970f, 40f, 760f))
        return out
    }

    /** 上下结构拼字：上部件占上半，下部件占下半 */
    fun composeUpDown(
        tf: android.graphics.Typeface?,
        top: String,
        bottom: String,
    ): List<List<GlyphPoint>> {
        val out = ArrayList<List<GlyphPoint>>()
        out.addAll(fitContours(glyphContours(tf, top), 60f, 940f, 420f, 770f))
        out.addAll(fitContours(glyphContours(tf, bottom), 60f, 940f, 30f, 380f))
        return out
    }

    private fun signedArea(c: List<Pair<Float, Float>>): Float {
        var a = 0f
        for (i in c.indices) {
            val p = c[i]
            val q = c[(i + 1) % c.size]
            a += p.first * q.second - q.first * p.second
        }
        return a / 2f
    }

    /**
     * zi.tools 的 svg 路径（只有 M/L/Z，| 分隔轮廓）→ 字形轮廓，归一化到 1000 upm 字框。
     * unionOrientation = true：把所有轮廓统一成同一绕向（nonzero 下相当于并集），
     * 用于 zi.tools 的 KAGE 合成字形（原始轮廓绕向不统一，会出现“白洞/破损”）。
     */
    fun parseZiSvg(svg: String, unionOrientation: Boolean = false): List<List<GlyphPoint>> {
        val out = ArrayList<List<Pair<Float, Float>>>()
        val parts = svg.split(Regex("[Mm]"))
        for (part in parts) {
            if (part.isBlank()) continue
            val nums = Regex("-?\\d+(?:\\.\\d+)?").findAll(part).map { it.value.toFloat() }.toList()
            if (nums.size < 6) continue
            val pts = ArrayList<Pair<Float, Float>>()
            var i = 0
            while (i + 1 < nums.size) {
                pts.add(nums[i] to -nums[i + 1]) // y 翻转
                i += 2
            }
            if (pts.size >= 3) out.add(pts)
        }
        if (out.isEmpty()) return emptyList()
        if (unionOrientation) {
            for (i in out.indices) {
                if (signedArea(out[i]) < 0f) out[i] = out[i].reversed()
            }
        }
        return fitContours(out, 40f, 960f, 40f, 760f)
    }

    // ---------------------------------------------------------------- 生成 TTF

    private class Buf {
        val out = ByteArrayOutputStream()
        fun u8(v: Int) { out.write(v and 0xFF) }
        fun u16(v: Int) { u8(v ushr 8); u8(v) }
        fun s16(v: Int) { u16(v and 0xFFFF) }
        fun u32(v: Int) { u16(v ushr 16); u16(v) }
        fun bytes(b: ByteArray) { out.write(b) }
        fun toByteArray(): ByteArray = out.toByteArray()
    }

    private fun writeGlyph(out: ByteArrayOutputStream, contours: List<List<GlyphPoint>>) {
        val pts = ArrayList<GlyphPoint>()
        for (ct in contours) pts.addAll(ct)
        if (pts.isEmpty()) return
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
        b.s16(contours.size)
        b.s16(xMin)
        b.s16(yMin)
        b.s16(xMax)
        b.s16(yMax)
        var e = 0
        for (ct in contours) {
            e += ct.size
            b.u16(e - 1)
        }
        b.u16(0) // instructionLength
        for (i in pts.indices) b.u8(0x01) // on-curve，坐标用 16 位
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

    fun buildFont(glyphs: Map<Int, List<List<GlyphPoint>>>): ByteArray {
        val cps = glyphs.keys.filter { it in 0..0xFFFFF && !isSurrogate(it) }.sorted()
        val numGlyphs = cps.size + 1

        // glyf + loca
        val glyfOut = ByteArrayOutputStream()
        val loca = ArrayList<Int>()
        loca.add(0) // glyph 0（.notdef）起始
        loca.add(0) // glyph 0 为空 → glyph 1 起始，也是 0
        var gxMin = 0
        var gyMin = 0
        var gxMax = 0
        var gyMax = 0
        var hasBox = false
        var maxPoints = 0
        var maxContours = 0
        for (cp in cps) {
            val contours = glyphs[cp] ?: emptyList()
            var nPts = 0
            for (ct in contours) nPts += ct.size
            if (nPts > maxPoints) maxPoints = nPts
            if (contours.size > maxContours) maxContours = contours.size
            for (ct in contours) for (p in ct) {
                if (!hasBox) {
                    gxMin = p.x; gxMax = p.x; gyMin = p.y; gyMax = p.y; hasBox = true
                } else {
                    if (p.x < gxMin) gxMin = p.x
                    if (p.x > gxMax) gxMax = p.x
                    if (p.y < gyMin) gyMin = p.y
                    if (p.y > gyMax) gyMax = p.y
                }
            }
            writeGlyph(glyfOut, contours)
            if (glyfOut.size() and 1 == 1) glyfOut.write(0)
            loca.add(glyfOut.size())
        }
        val glyfBytes = glyfOut.toByteArray()

        val locaBuf = Buf()
        for (v in loca) locaBuf.u32(v)
        val locaBytes = locaBuf.toByteArray()

        // head
        val head = Buf()
        head.u32(0x00010000)
        head.u32(0x00010000)
        head.u32(0) // checkSumAdjustment（稍后回填）
        head.u32(0x5F0F3CF5)
        head.u16(0x0003)
        head.u16(UNITS)
        head.u32(0); head.u32(0) // created
        head.u32(0); head.u32(0) // modified
        head.s16(gxMin); head.s16(gyMin); head.s16(gxMax); head.s16(gyMax)
        head.u16(0)
        head.u16(8)
        head.s16(2)
        head.s16(1) // indexToLocFormat = long
        head.s16(0)
        val headBytes = head.toByteArray()

        // hhea
        val hhea = Buf()
        hhea.u32(0x00010000)
        hhea.s16(880); hhea.s16(-120); hhea.s16(0)
        hhea.u16(UNITS)
        hhea.s16(gxMin); hhea.s16(0); hhea.s16(gxMax)
        hhea.s16(1); hhea.s16(0); hhea.s16(0)
        hhea.s16(0); hhea.s16(0); hhea.s16(0); hhea.s16(0)
        hhea.s16(0)
        hhea.u16(numGlyphs)
        val hheaBytes = hhea.toByteArray()

        // maxp 1.0（TrueType 轮廓必须有完整的 32 字节 maxp，0.5 只用于 CFF）
        val maxp = Buf()
        maxp.u32(0x00010000)
        maxp.u16(numGlyphs)
        maxp.u16(maxPoints)
        maxp.u16(maxContours)
        maxp.u16(0) // maxCompositePoints
        maxp.u16(0) // maxCompositeContours
        maxp.u16(2) // maxZones
        maxp.u16(0) // maxTwilightPoints
        maxp.u16(0) // maxStorage
        maxp.u16(0) // maxFunctionDefs
        maxp.u16(0) // maxInstructionDefs
        maxp.u16(0) // maxStackElements
        maxp.u16(0) // maxSizeOfInstructions
        maxp.u16(0) // maxComponentElements
        maxp.u16(0) // maxComponentDepth
        val maxpBytes = maxp.toByteArray()

        // hmtx
        val hmtx = Buf()
        for (i in 0 until numGlyphs) {
            hmtx.u16(UNITS)
            hmtx.s16(0)
        }
        val hmtxBytes = hmtx.toByteArray()

        // cmap（format 4）
        val cmapBytes = buildCmap(cps, numGlyphs)

        // name
        val nameBytes = buildName()

        // post 3.0
        val post = Buf()
        post.u32(0x00030000)
        post.u32(0)
        post.s16(-100); post.s16(50)
        post.u32(0); post.u32(0); post.u32(0); post.u32(0); post.u32(0)
        val postBytes = post.toByteArray()

        // OS/2 v4（96 字节）
        val os2 = Buf()
        os2.u16(4)
        os2.s16(500); os2.u16(400); os2.u16(5); os2.u16(0)
        os2.s16(650); os2.s16(600); os2.s16(0); os2.s16(75)
        os2.s16(650); os2.s16(600); os2.s16(0); os2.s16(350)
        os2.s16(50); os2.s16(250); os2.s16(0)
        repeat(10) { os2.u8(0) } // panose
        os2.u32(0); os2.u32(0); os2.u32(0); os2.u32(0)
        os2.bytes("UPX ".toByteArray(Charsets.US_ASCII))
        os2.u16(0x40)
        val first = if (cps.isEmpty()) 0 else min(cps.first(), 0xFFFF)
        val last = if (cps.isEmpty()) 0 else min(cps.last(), 0xFFFF)
        os2.u16(first); os2.u16(last)
        os2.s16(880); os2.s16(-120); os2.s16(0)
        os2.u16(880); os2.u16(120)
        os2.u32(0); os2.u32(0)
        os2.s16(500); os2.s16(700)
        os2.u16(0); os2.u16(32); os2.u16(0)
        val os2Bytes = os2.toByteArray()

        val tables = sortedMapOf(
            "OS/2" to os2Bytes,
            "cmap" to cmapBytes,
            "glyf" to glyfBytes,
            "head" to headBytes,
            "hhea" to hheaBytes,
            "hmtx" to hmtxBytes,
            "loca" to locaBytes,
            "maxp" to maxpBytes,
            "name" to nameBytes,
            "post" to postBytes,
        )

        val n = tables.size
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
        val offsets = LinkedHashMap<String, Int>()
        for ((tag, data) in tables) {
            offsets[tag] = offset
            offset += pad4(data).size
        }
        for ((tag, data) in tables) {
            out.bytes(tag.toByteArray(Charsets.US_ASCII))
            out.u32(tableChecksum(pad4(data)))
            out.u32(offsets[tag]!!)
            out.u32(data.size)
        }
        for ((_, data) in tables) out.bytes(pad4(data))

        val font = out.toByteArray()
        // 回填 checkSumAdjustment
        val headOff = offsets["head"] ?: return font
        val total = tableChecksum(font)
        val adj = 0xB1B0AFBA.toInt() - total
        font[headOff + 8] = (adj ushr 24).toByte()
        font[headOff + 9] = (adj ushr 16).toByte()
        font[headOff + 10] = (adj ushr 8).toByte()
        font[headOff + 11] = adj.toByte()
        return font
    }

    private fun isSurrogate(cp: Int): Boolean = cp in 0xD800..0xDFFF

    private fun buildCmap(cps: List<Int>, numGlyphs: Int): ByteArray {
        // 两个子表：format 4（BMP，兼容旧设备）+ format 12（全码位 U+0000–U+FFFFF）
        val bmp = cps.filter { it <= 0xFFFF }
        val f4 = buildCmapFormat4(cps.filter { it <= 0xFFFF })
        val f12 = buildCmapFormat12(cps)
        val b = Buf()
        b.u16(0) // version
        b.u16(2) // numTables
        // cmap 头 = 4 字节（version+numTables），再加 2 条 8 字节编码记录 = 20
        val sub4 = 20
        b.u16(3); b.u16(1); b.u32(sub4)               // format 4, platform 3/1
        b.u16(3); b.u16(10); b.u32(sub4 + f4.size)     // format 12, platform 3/10
        b.bytes(f4)
        b.bytes(f12)
        return b.toByteArray()
    }

    private fun buildCmapFormat4(cps: List<Int>): ByteArray {
        val segs = cps.size + 1
        val segCountX2 = segs * 2
        val length = 16 + segs * 8
        val b = Buf()
        b.u16(4)
        b.u16(length)
        b.u16(0)
        b.u16(segCountX2)
        var sr = 1
        var es = 0
        while (sr * 2 <= segs) { sr *= 2; es++ }
        b.u16(sr * 2)
        b.u16(es)
        b.u16(segCountX2 - sr * 2)
        for (cp in cps) b.u16(cp)
        b.u16(0xFFFF)
        b.u16(0)
        for (cp in cps) b.u16(cp)
        b.u16(0xFFFF)
        for (i in cps.indices) b.s16(((i + 1) - cps[i]) and 0xFFFF)
        b.s16(1)
        for (i in 0 until segs) b.u16(0)
        return b.toByteArray()
    }

    private fun buildCmapFormat12(cps: List<Int>): ByteArray {
        // 合并连续 (cp, gid) 段为 group
        val groups = ArrayList<Triple<Int, Int, Int>>()
        var i = 0
        while (i < cps.size) {
            val st = cps[i]
            val gid = i + 1
            var en = st
            var j = i + 1
            while (j < cps.size && cps[j] == cps[j - 1] + 1) {
                en = cps[j]
                j++
            }
            groups.add(Triple(st, en, gid))
            i = j
        }
        val length = 16 + groups.size * 12
        val b = Buf()
        b.u16(12)
        b.u16(0)
        b.u32(length)
        b.u32(0)
        b.u32(groups.size)
        for ((st, en, gid) in groups) {
            b.u32(st); b.u32(en); b.u32(gid)
        }
        return b.toByteArray()
    }

    private fun buildName(): ByteArray {
        val family = "UnicodePadX Custom"
        val full = family
        val strs = listOf(family, full)
        val recs = listOf(1 to strs[0], 4 to strs[1])
        val strBytes = ArrayList<ByteArray>()
        val b = Buf()
        b.u16(0)
        b.u16(recs.size)
        b.u16(6 + 12 * recs.size)
        var off = 0
        for ((id, s) in recs) {
            val enc = s.toByteArray(Charsets.UTF_16BE)
            strBytes.add(enc)
            b.u16(3) // platform
            b.u16(1) // encoding
            b.u16(0x0409) // language
            b.u16(id)
            b.u16(enc.size)
            b.u16(off)
            off += enc.size
        }
        for (sb in strBytes) b.bytes(sb)
        return b.toByteArray()
    }

    // ---------------------------------------------------------------- 读回自己生成的字体

    /** 按 gid 读取本程序自己生成的 custom.ttf 的所有字形（绕过 cmap，避免 cmap 解析问题） */
    fun readGlyfByGid(data: ByteArray): Map<Int, List<List<GlyphPoint>>> {
        val out = LinkedHashMap<Int, List<List<GlyphPoint>>>()
        try {
            val b = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN)
            val numTables = b.getShort(4).toInt() and 0xFFFF
            var locaOff = -1
            var glyfOff = -1
            var glyfLen = 0
            var headOff = -1
            var maxpOff = -1
            for (i in 0 until numTables) {
                val p = 12 + i * 16
                val tag = String(data, p, 4, Charsets.US_ASCII)
                val off = b.getInt(p + 8)
                val len = b.getInt(p + 12)
                when (tag) {
                    "loca" -> locaOff = off
                    "glyf" -> { glyfOff = off; glyfLen = len }
                    "head" -> headOff = off
                    "maxp" -> maxpOff = off
                }
            }
            if (locaOff < 0 || glyfOff < 0 || glyfLen <= 0) return out
            val numGlyphs = if (maxpOff >= 0) b.getShort(maxpOff + 4).toInt() and 0xFFFF else 0
            if (numGlyphs <= 1) return out
            val long = if (headOff >= 0) b.getShort(headOff + 50).toInt() == 1 else true
            for (gid in 1 until numGlyphs) {
                val o0: Int
                val o1: Int
                if (long) {
                    o0 = b.getInt(locaOff + gid * 4)
                    o1 = b.getInt(locaOff + (gid + 1) * 4)
                } else {
                    o0 = (b.getShort(locaOff + gid * 2).toInt() and 0xFFFF) * 2
                    o1 = (b.getShort(locaOff + (gid + 1) * 2).toInt() and 0xFFFF) * 2
                }
                if (o0 < 0 || o1 <= o0 || o1 > glyfLen) continue
                val g = glyfOff + o0
                if (g + 10 > data.size) continue
                val nContours = b.getShort(g).toInt()
                if (nContours <= 0) continue
                val endPts = IntArray(nContours)
                for (k in 0 until nContours) endPts[k] = b.getShort(g + 10 + k * 2).toInt() and 0xFFFF
                val nPts = endPts[nContours - 1] + 1
                if (nPts <= 0) continue
                var p = g + 10 + nContours * 2
                if (p + 2 > data.size) continue
                val instrLen = b.getShort(p).toInt() and 0xFFFF
                p += 2 + instrLen
                if (p + nPts > data.size) continue
                val flags = ByteArray(nPts)
                for (k in 0 until nPts) flags[k] = data[p + k]
                p += nPts
                val xs = IntArray(nPts)
                var x = 0
                for (k in 0 until nPts) {
                    val f = flags[k].toInt() and 0xFF
                    if (f and 0x02 != 0) {
                        if (p >= data.size) break
                        val dv = data[p].toInt() and 0xFF; p++
                        x += if (f and 0x10 != 0) dv else -dv
                    } else if (f and 0x10 == 0) {
                        if (p + 2 > data.size) break
                        x += b.getShort(p); p += 2
                    }
                    xs[k] = x
                }
                val ys = IntArray(nPts)
                var y = 0
                for (k in 0 until nPts) {
                    val f = flags[k].toInt() and 0xFF
                    if (f and 0x04 != 0) {
                        if (p >= data.size) break
                        val dv = data[p].toInt() and 0xFF; p++
                        y += if (f and 0x20 != 0) dv else -dv
                    } else if (f and 0x20 == 0) {
                        if (p + 2 > data.size) break
                        y += b.getShort(p); p += 2
                    }
                    ys[k] = y
                }
                val cs = ArrayList<List<GlyphPoint>>()
                var st = 0
                for (e in endPts) {
                    val l = ArrayList<GlyphPoint>(e - st + 1)
                    for (k in st..e) l.add(GlyphPoint(xs[k], ys[k]))
                    cs.add(l)
                    st = e + 1
                }
                out[gid] = cs
            }
        } catch (t: Throwable) {
        }
        return out
    }

    fun readOwnFont(data: ByteArray): Map<Int, List<List<GlyphPoint>>> {
        val out = LinkedHashMap<Int, List<List<GlyphPoint>>>()
        try {
            val b = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN)
            out.putAll(readGlyfByGid(data))
            val numTables = b.getShort(4).toInt() and 0xFFFF
            var cmapOff = -1
            var locaOff = -1
            var glyfOff = -1
            var glyfLen = 0
            var headOff = -1
            for (i in 0 until numTables) {
                val p = 12 + i * 16
                val tag = String(data, p, 4, Charsets.US_ASCII)
                val off = b.getInt(p + 8)
                val len = b.getInt(p + 12)
                when (tag) {
                    "cmap" -> cmapOff = off
                    "loca" -> locaOff = off
                    "glyf" -> { glyfOff = off; glyfLen = len }
                    "head" -> headOff = off
                }
            }
            if (cmapOff < 0 || locaOff < 0 || glyfOff < 0) return out
            val indexToLocFormat = if (headOff >= 0) b.getShort(headOff + 50).toInt() else 1
            val numSub = b.getShort(cmapOff + 2).toInt() and 0xFFFF
            val cpToGid = HashMap<Int, Int>()
            for (i in 0 until numSub) {
                val rec = cmapOff + 4 + i * 8
                val sub = cmapOff + b.getInt(rec + 4)
                val fmt = b.getShort(sub).toInt() and 0xFFFF
                if (fmt == 12) {
                    val nGroups = b.getInt(sub + 12)
                    if (nGroups in 0..200000) {
                        for (g in 0 until nGroups) {
                            val gp = sub + 16 + g * 12
                            val st = b.getInt(gp)
                            val en = b.getInt(gp + 4)
                            val gidStart = b.getInt(gp + 8)
                            if (st < 0 || en > 0x10FFFF || st > en) continue
                            for (cp in st..en) {
                                val gid = gidStart + (cp - st)
                                if (gid > 0 && gid < 0xFFFF) cpToGid[cp] = gid
                            }
                        }
                    }
                    break
                }
                if (fmt != 4) continue
                val segCount = (b.getShort(sub + 6).toInt() and 0xFFFF) / 2
                val endOff = sub + 14
                val startOff = endOff + segCount * 2 + 2
                val deltaOff = startOff + segCount * 2
                val rangeOff = deltaOff + segCount * 2
                for (s in 0 until segCount) {
                    val end = b.getShort(endOff + s * 2).toInt() and 0xFFFF
                    val start = b.getShort(startOff + s * 2).toInt() and 0xFFFF
                    val delta = b.getShort(deltaOff + s * 2).toInt()
                    val ro = b.getShort(rangeOff + s * 2).toInt() and 0xFFFF
                    if (start == 0xFFFF) continue
                    for (cp in start..end) {
                        if (ro == 0) {
                            val gid = (cp + delta) and 0xFFFF
                            if (gid != 0 && gid < 0xFFFF) cpToGid[cp] = gid
                        }
                    }
                }
                break
            }
            for ((cp, gid) in cpToGid) {
                val o0: Int
                val o1: Int
                if (indexToLocFormat == 1) {
                    o0 = b.getInt(locaOff + gid * 4)
                    o1 = b.getInt(locaOff + (gid + 1) * 4)
                } else {
                    o0 = (b.getShort(locaOff + gid * 2).toInt() and 0xFFFF) * 2
                    o1 = (b.getShort(locaOff + (gid + 1) * 2).toInt() and 0xFFFF) * 2
                }
                if (o0 < 0 || o1 <= o0 || glyfLen <= 0 || o1 > glyfLen) continue
                val g = glyfOff + o0
                val nContours = b.getShort(g).toInt()
                if (nContours <= 0) continue
                val endPts = IntArray(nContours)
                for (i in 0 until nContours) endPts[i] = b.getShort(g + 10 + i * 2).toInt() and 0xFFFF
                val nPts = endPts[nContours - 1] + 1
                var p = g + 10 + nContours * 2
                val instrLen = b.getShort(p).toInt() and 0xFFFF
                p += 2 + instrLen
                val flags = ByteArray(nPts)
                for (i in 0 until nPts) flags[i] = data[p + i]
                p += nPts
                val xs = IntArray(nPts)
                var x = 0
                for (i in 0 until nPts) {
                    val f = flags[i].toInt() and 0xFF
                    if (f and 0x02 != 0) {
                        val dv = data[p].toInt() and 0xFF
                        p += 1
                        x += if (f and 0x10 != 0) dv else -dv
                    } else if (f and 0x10 == 0) {
                        x += b.getShort(p)
                        p += 2
                    }
                    xs[i] = x
                }
                val ys = IntArray(nPts)
                var y = 0
                for (i in 0 until nPts) {
                    val f = flags[i].toInt() and 0xFF
                    if (f and 0x04 != 0) {
                        val dv = data[p].toInt() and 0xFF
                        p += 1
                        y += if (f and 0x20 != 0) dv else -dv
                    } else if (f and 0x20 == 0) {
                        y += b.getShort(p)
                        p += 2
                    }
                    ys[i] = y
                }
                var startIdx = 0
                val cs = ArrayList<List<GlyphPoint>>()
                for (e in endPts) {
                    val l = ArrayList<GlyphPoint>(e - startIdx + 1)
                    for (i in startIdx..e) l.add(GlyphPoint(xs[i], ys[i]))
                    cs.add(l)
                    startIdx = e + 1
                }
                out[cp] = cs
            }
        } catch (t: Throwable) {
        }
        return out
    }
}
