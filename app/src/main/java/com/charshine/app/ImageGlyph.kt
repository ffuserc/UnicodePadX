package com.charshine.app

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * 图片导入造字：高清灰度等值线（亚像素 Marching Squares）→ 平滑矢量轮廓 → TTF 字形。
 * 不做硬二值化后再描边：直接用灰度场的阈值等值线插值，彻底消除像素台阶。
 */
object ImageGlyph {

    data class Img(
        val w: Int,
        val h: Int,
        val ink: BooleanArray,   // 黑白预览用
        val field: FloatArray,   // 0..1 墨浓度（1 = 黑），用于亚像素等值线
    )

    /** 等比缩放到 maxSize 以内，计算黑白预览与 0..1 墨浓度场；invert 手动反色 */
    fun binarize(src: Bitmap, maxSize: Int = 1024, invert: Boolean = false): Img {
        val sw = src.width
        val sh = src.height
        if (sw <= 0 || sh <= 0) return Img(0, 0, BooleanArray(0), FloatArray(0))
        val scale = min(maxSize.toFloat() / sw, maxSize.toFloat() / sh).coerceAtMost(1f)
        val w = maxOf(1, (sw * scale).toInt())
        val h = maxOf(1, (sh * scale).toInt())
        val scaled = if (w == sw && h == sh) src else Bitmap.createScaledBitmap(src, w, h, true)
        val px = IntArray(w * h)
        scaled.getPixels(px, 0, w, 0, 0, w, h)

        val gray = IntArray(w * h)
        val opaque = BooleanArray(w * h)
        var opaqueCount = 0
        for (i in px.indices) {
            val p = px[i]
            val a = (p ushr 24) and 0xFF
            gray[i] = (((p ushr 16) and 0xFF) * 299 + ((p ushr 8) and 0xFF) * 587 + (p and 0xFF) * 114) / 1000
            opaque[i] = a >= 128
            if (opaque[i]) opaqueCount++
        }
        if (opaqueCount == 0) return Img(w, h, BooleanArray(w * h), FloatArray(w * h))

        // 阈值（Otsu，仅统计不透明像素）
        var threshold = 128
        if (opaqueCount * 2 >= w * h) {
            val hist = IntArray(256)
            for (i in px.indices) if (opaque[i]) hist[gray[i]]++
            var sum = 0L
            for (t in 0..255) sum += t.toLong() * hist[t]
            var sumB = 0L
            var wB = 0
            var best = -1.0
            for (t in 0..255) {
                wB += hist[t]
                if (wB == 0) continue
                val wF = opaqueCount - wB
                if (wF == 0) break
                sumB += t.toLong() * hist[t]
                val mB = sumB.toDouble() / wB
                val mF = (sum - sumB).toDouble() / wF
                val between = wB.toDouble() * wF * (mB - mF) * (mB - mF)
                if (between > best) { best = between; threshold = t }
            }
        }

        // 判断亮的是不是笔画（少数类当笔画；透明底多数用 alpha）
        val transparentMajority = opaqueCount * 2 < w * h
        val brightIsInk = if (transparentMajority) false else {
            var dark = 0
            var bright = 0
            for (i in px.indices) if (opaque[i]) {
                if (gray[i] < threshold) dark++ else bright++
            }
            bright < dark
        }

        // 墨浓度场：0 = 白/透明，1 = 黑；用阈值附近线性拉伸，保留抗锯齿灰度信息
        val field = FloatArray(w * h)
        val ink = BooleanArray(w * h)
        val half = max(8, threshold / 3)
        for (i in px.indices) {
            var v: Float = when {
                !opaque[i] -> 0f
                transparentMajority -> 1f
                brightIsInk -> ((gray[i] - (threshold - half)).toFloat() / (2f * half))
                else -> (((threshold + half) - gray[i]).toFloat() / (2f * half))
            }
            v = v.coerceIn(0f, 1f)
            if (invert) v = 1f - v
            field[i] = v
            ink[i] = v >= 0.5f
        }
        return Img(w, h, ink, field)
    }

    /** 黑白两色预览图 */
    fun previewBitmap(img: Img): Bitmap {
        val bmp = Bitmap.createBitmap(maxOf(1, img.w), maxOf(1, img.h), Bitmap.Config.ARGB_8888)
        if (img.w <= 0 || img.h <= 0) return bmp
        val px = IntArray(img.w * img.h)
        for (i in px.indices) px[i] = if (img.ink[i]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        bmp.setPixels(px, 0, img.w, 0, 0, img.w, img.h)
        return bmp
    }

    private data class Pt(val x: Float, val y: Float)

    /** 亚像素 Marching Squares（灰度场 0.5 等值线，padding 一圈 0 保证坐标全非负）+ 平滑 + 简化 */
    fun toContours(img: Img): List<List<GlyphPoint>> {
        val w = img.w
        val h = img.h
        if (w <= 0 || h <= 0) return emptyList()
        val field = img.field
        val level = 0.5f

        // 四周补一圈 0：避免负坐标/边界判断，所有网格坐标 >= 0
        val pw = w + 2
        val ph = h + 2
        val pf = FloatArray(pw * ph)
        for (y in 0 until h) {
            for (x in 0 until w) {
                pf[(y + 1) * pw + (x + 1)] = field[y * w + x]
            }
        }
        fun v(x: Int, y: Int): Float =
            if (x >= 0 && y >= 0 && x < pw && y < ph) pf[y * pw + x] else 0f

        val next = HashMap<Long, Long>()
        val edges = ArrayList<Long>()
        fun edgeId(x: Int, y: Int, horiz: Boolean): Long =
            (y.toLong() shl 22) or (x.toLong() shl 1) or if (horiz) 0L else 1L

        for (y in 0 until ph - 1) {
            for (x in 0 until pw - 1) {
                val tl = v(x, y)
                val tr = v(x + 1, y)
                val br = v(x + 1, y + 1)
                val bl = v(x, y + 1)
                val c = (if (tl >= level) 8 else 0) or (if (tr >= level) 4 else 0) or
                    (if (br >= level) 2 else 0) or (if (bl >= level) 1 else 0)
                if (c == 0 || c == 15) continue
                val top = edgeId(x, y, true)
                val right = edgeId(x + 1, y, false)
                val bottom = edgeId(x, y + 1, true)
                val left = edgeId(x, y, false)
                fun add(a: Long, b: Long) { edges.add(a); next[a] = b }
                when (c) {
                    1 -> add(left, bottom)
                    2 -> add(bottom, right)
                    3 -> add(left, right)
                    4 -> add(right, top)
                    5 -> { add(top, left); add(bottom, right) }
                    6 -> add(bottom, top)
                    7 -> add(left, top)
                    8 -> add(top, left)
                    9 -> add(top, bottom)
                    10 -> { add(left, bottom); add(right, top) }
                    11 -> add(top, right)
                    12 -> add(right, left)
                    13 -> add(right, bottom)
                    14 -> add(bottom, left)
                }
            }
        }
        if (edges.isEmpty()) {
            val binary = Img(w, h, img.ink, FloatArray(w * h) { if (img.ink[it]) 1f else 0f })
            val fb = marchingBinary(binary)
            if (fb.isNotEmpty()) return fb
            return toRunContours(img)
        }

        fun pointOf(id: Long): Pt {
            val horiz = (id and 1L) == 0L
            val x = ((id shr 1) and 0x1FFFFFL).toInt()
            val y = (id shr 22).toInt()
            return if (horiz) {
                val a = v(x, y)
                val b = v(x + 1, y)
                val d = b - a
                val t = if (abs(d) < 1e-6f) 0.5f else ((level - a) / d).coerceIn(0f, 1f)
                Pt(x + t - 1f, y.toFloat() - 1f)
            } else {
                val a = v(x, y)
                val b = v(x, y + 1)
                val d = b - a
                val t = if (abs(d) < 1e-6f) 0.5f else ((level - a) / d).coerceIn(0f, 1f)
                Pt(x.toFloat() - 1f, y + t - 1f)
            }
        }

        val visited = HashSet<Long>()
        val loops = ArrayList<List<Pt>>()
        for (start in edges) {
            if (start in visited) continue
            var cur = start
            val loop = ArrayList<Pt>()
            var guard = 0
            while (cur !in visited && guard < 500000) {
                visited.add(cur)
                loop.add(pointOf(cur))
                cur = next[cur] ?: break
                guard++
            }
            if (loop.size >= 3) loops.add(loop)
        }
        if (loops.isEmpty()) {
            val binary = Img(w, h, img.ink, FloatArray(w * h) { if (img.ink[it]) 1f else 0f })
            val fb = marchingBinary(binary)
            if (fb.isNotEmpty()) return fb
            return toRunContours(img)
        }

        val sorted = loops.map { l -> l to signedArea(l) }.sortedByDescending { abs(it.second) }
        val oriented = ArrayList<List<Pt>>()
        for ((l, a) in sorted) {
            val cx = l.sumOf { it.x.toDouble() } / l.size
            val cy = l.sumOf { it.y.toDouble() } / l.size
            val insideParent = oriented.any { parent -> pointInPoly(cx, cy, parent) }
            val positive = !insideParent
            oriented.add(if ((a >= 0f) == positive) l else l.reversed())
        }

        var minX = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (l in oriented) for (p in l) {
            if (p.x < minX) minX = p.x
            if (p.x > maxX) maxX = p.x
            if (p.y < minY) minY = p.y
            if (p.y > maxY) maxY = p.y
        }
        val cell = min(920f / (maxX - minX).coerceAtLeast(1f), 720f / (maxY - minY).coerceAtLeast(1f))
        val ox = (1000f - (maxX - minX) * cell) / 2f
        val oy = (800f - (maxY - minY) * cell) / 2f
        val scaled = oriented.map { l ->
            l.map { p -> Pt(ox + (p.x - minX) * cell, oy + (maxY - p.y) * cell) }
        }

        val out = ArrayList<List<GlyphPoint>>()
        for (l in scaled) {
            var pts = chaikin(l, 3)
            pts = simplifyClosed(pts, 0.5f)
            if (pts.size >= 3) out.add(pts.map { GlyphPoint(it.x.toInt(), it.y.toInt()) })
        }
        return out
    }

    /** 二值墨场重跑一次 Marching Squares（0/1 场，交点固定 0.5，避开浮点异常） */
    private fun marchingBinary(img: Img): List<List<GlyphPoint>> {
        val w = img.w
        val h = img.h
        if (w <= 0 || h <= 0) return emptyList()
        val pw = w + 2
        val ph = h + 2
        val pf = FloatArray(pw * ph)
        for (y in 0 until h) for (x in 0 until w) {
            if (img.ink[y * w + x]) pf[(y + 1) * pw + (x + 1)] = 1f
        }
        fun v(x: Int, y: Int): Float =
            if (x >= 0 && y >= 0 && x < pw && y < ph) pf[y * pw + x] else 0f
        val next = HashMap<Long, Long>()
        val edges = ArrayList<Long>()
        fun eid(x: Int, y: Int, hz: Boolean): Long =
            (y.toLong() shl 22) or (x.toLong() shl 1) or if (hz) 0L else 1L
        for (y in 0 until ph - 1) for (x in 0 until pw - 1) {
            val c = (if (v(x, y) >= 0.5f) 8 else 0) or (if (v(x + 1, y) >= 0.5f) 4 else 0) or
                (if (v(x + 1, y + 1) >= 0.5f) 2 else 0) or (if (v(x, y + 1) >= 0.5f) 1 else 0)
            if (c == 0 || c == 15) continue
            val T = eid(x, y, true); val R = eid(x + 1, y, false)
            val B = eid(x, y + 1, true); val L = eid(x, y, false)
            fun add(a: Long, b: Long) { edges.add(a); next[a] = b }
            when (c) {
                1 -> add(L, B); 2 -> add(B, R); 3 -> add(L, R); 4 -> add(R, T)
                5 -> { add(T, L); add(B, R) }
                6 -> add(B, T); 7 -> add(L, T); 8 -> add(T, L); 9 -> add(T, B)
                10 -> { add(L, B); add(R, T) }
                11 -> add(T, R); 12 -> add(R, L); 13 -> add(R, B); 14 -> add(B, L)
            }
        }
        if (edges.isEmpty()) return emptyList()
        fun pt(id: Long): Pt {
            val hz = (id and 1L) == 0L
            val x = ((id shr 1) and 0x1FFFFFL).toInt()
            val y = (id shr 22).toInt()
            return if (hz) Pt(x + 0.5f - 1f, y - 1f) else Pt(x - 1f, y + 0.5f - 1f)
        }
        val visited = HashSet<Long>()
        val loops = ArrayList<List<Pt>>()
        for (start in edges) {
            if (start in visited) continue
            var cur = start
            val lp = ArrayList<Pt>()
            var guard = 0
            while (cur !in visited && guard < 500000) {
                visited.add(cur); lp.add(pt(cur)); cur = next[cur] ?: break; guard++
            }
            if (lp.size >= 3) loops.add(lp)
        }
        if (loops.isEmpty()) return emptyList()
        var minX = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE
        var minY = Float.MAX_VALUE; var maxY = -Float.MAX_VALUE
        for (l in loops) for (p in l) {
            if (p.x < minX) minX = p.x; if (p.x > maxX) maxX = p.x
            if (p.y < minY) minY = p.y; if (p.y > maxY) maxY = p.y
        }
        val cell = min(920f / (maxX - minX).coerceAtLeast(1f), 720f / (maxY - minY).coerceAtLeast(1f))
        val ox = (1000f - (maxX - minX) * cell) / 2f
        val oy = (800f - (maxY - minY) * cell) / 2f
        val out = ArrayList<List<GlyphPoint>>()
        for (l in loops) {
            val mapped = l.map { Pt(ox + (it.x - minX) * cell, oy + (maxY - it.y) * cell) }
            var pts = chaikin(mapped, 2)
            pts = simplifyClosed(pts, 0.8f)
            if (pts.size >= 3) out.add(pts.map { GlyphPoint(it.x.toInt(), it.y.toInt()) })
        }
        return out
    }

    /** 保底：黑白像素逐行连续黑段矩形轮廓（简单但绝不会 0 条） */
    private fun toRunContours(img: Img): List<List<GlyphPoint>> {
        val w = img.w
        val h = img.h
        if (w <= 0 || h <= 0) return emptyList()
        val ink = img.ink
        val cell = min(920f / w, 720f / h)
        val ox = (1000f - w * cell) / 2f
        val oy = (800f - h * cell) / 2f
        val out = ArrayList<List<GlyphPoint>>()
        for (y in 0 until h) {
            var x = 0
            while (x < w) {
                if (ink[y * w + x]) {
                    var xe = x
                    while (xe + 1 < w && ink[y * w + xe + 1]) xe++
                    val x0 = (ox + x * cell).toInt()
                    val x1 = (ox + (xe + 1) * cell).toInt()
                    val yb = (oy + (h - 1 - y) * cell).toInt()
                    val yt = (oy + (h - y) * cell).toInt()
                    out.add(listOf(GlyphPoint(x0, yb), GlyphPoint(x1, yb), GlyphPoint(x1, yt), GlyphPoint(x0, yt)))
                    x = xe + 1
                } else x++
            }
        }
        return out
    }

    private fun pointInPoly(x: Double, y: Double, c: List<Pt>): Boolean {
        var inside = false
        var j = c.size - 1
        for (i in c.indices) {
            val xi = c[i].x.toDouble(); val yi = c[i].y.toDouble()
            val xj = c[j].x.toDouble(); val yj = c[j].y.toDouble()
            if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) inside = !inside
            j = i
        }
        return inside
    }

    private fun signedArea(c: List<Pt>): Float {
        var a = 0f
        for (i in c.indices) {
            val p = c[i]
            val q = c[(i + 1) % c.size]
            a += p.x * q.y - q.x * p.y
        }
        return a / 2f
    }

    private fun chaikin(c: List<Pt>, rounds: Int): List<Pt> {
        var cur = c
        repeat(rounds) {
            val n = cur.size
            val out = ArrayList<Pt>(n * 2)
            for (i in 0 until n) {
                val p = cur[i]
                val q = cur[(i + 1) % n]
                out.add(Pt(p.x * 0.75f + q.x * 0.25f, p.y * 0.75f + q.y * 0.25f))
                out.add(Pt(p.x * 0.25f + q.x * 0.75f, p.y * 0.25f + q.y * 0.75f))
            }
            cur = out
        }
        return cur
    }

    private fun simplifyClosed(c: List<Pt>, eps: Float): List<Pt> {
        if (c.size <= 4) return c
        var far = 0
        var best = -1f
        for (i in 1 until c.size) {
            val d = hypot(c[i].x - c[0].x, c[i].y - c[0].y)
            if (d > best) { best = d; far = i }
        }
        if (best < eps) return listOf(c[0])
        val a = dp(c.subList(0, far + 1), eps)
        val b = dp(c.subList(far, c.size) + c[0], eps)
        return a.dropLast(1) + b.dropLast(1)
    }

    private fun dp(c: List<Pt>, eps: Float): List<Pt> {
        if (c.size <= 2) return c
        var maxD = -1f
        var idx = 0
        val p = c.first()
        val q = c.last()
        val dx = q.x - p.x
        val dy = q.y - p.y
        val len = hypot(dx, dy)
        for (i in 1 until c.size - 1) {
            val d = if (len < 1e-6f) hypot(c[i].x - p.x, c[i].y - p.y)
            else abs(dy * c[i].x - dx * c[i].y + q.x * p.y - q.y * p.x) / len
            if (d > maxD) { maxD = d; idx = i }
        }
        return if (maxD > eps) {
            dp(c.subList(0, idx + 1), eps).dropLast(1) + dp(c.subList(idx, c.size), eps)
        } else {
            listOf(p, q)
        }
    }
}
