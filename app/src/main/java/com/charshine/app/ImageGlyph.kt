package com.charshine.app

import android.graphics.Bitmap
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * 图片导入造字：图片 → 高清二值化（黑白两色）→ Marching Squares 矢量轮廓 → 平滑简化 → TTF 字形。
 * 不再用「每行黑段矩形」（像素块阶梯），而是提取连续矢量轮廓，放大后平滑清晰。
 */
object ImageGlyph {

    data class Img(val w: Int, val h: Int, val ink: BooleanArray)

    /** 等比缩放到 maxSize 以内并二值化（黑 = 笔画）；透明底多数用 alpha，否则 Otsu + 少数类 */
    fun binarize(src: Bitmap, maxSize: Int = 256, invert: Boolean = false): Img {
        val sw = src.width
        val sh = src.height
        if (sw <= 0 || sh <= 0) return Img(0, 0, BooleanArray(0))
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

        val ink = BooleanArray(w * h)
        if (opaqueCount == 0) return Img(w, h, ink)
        if (opaqueCount * 2 < w * h) {
            for (i in px.indices) ink[i] = opaque[i]
        } else {
            val hist = IntArray(256)
            for (i in px.indices) if (opaque[i]) hist[gray[i]]++
            var sum = 0L
            for (t in 0..255) sum += t.toLong() * hist[t]
            var sumB = 0L
            var wB = 0
            var best = -1.0
            var threshold = 128
            for (t in 0..255) {
                wB += hist[t]
                if (wB == 0) continue
                val wF = opaqueCount - wB
                if (wF == 0) break
                sumB += t.toLong() * hist[t]
                val mB = sumB.toDouble() / wB
                val mF = (sum - sumB).toDouble() / wF
                val between = wB.toDouble() * wF * (mB - mF) * (mB - mF)
                if (between > best) {
                    best = between
                    threshold = t
                }
            }
            var dark = 0
            var bright = 0
            for (i in px.indices) if (opaque[i]) {
                if (gray[i] < threshold) dark++ else bright++
            }
            val brightIsInk = bright < dark
            for (i in px.indices) if (opaque[i]) {
                ink[i] = if (brightIsInk) gray[i] >= threshold else gray[i] < threshold
            }
        }
        if (invert) for (i in ink.indices) ink[i] = !ink[i]
        return Img(w, h, ink)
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

    /** Marching Squares 提取连续闭合轮廓 → 平滑 → 简化 → 字体单位 */
    fun toContours(img: Img): List<List<GlyphPoint>> {
        val w = img.w
        val h = img.h
        if (w <= 0 || h <= 0) return emptyList()
        val ink = img.ink

        fun at(x: Int, y: Int): Boolean =
            x >= 0 && y >= 0 && x < w && y < h && ink[y * w + x]

        // 每条网格边一个编号：横边 hEdge(y,x)=(x,y)，纵边 vEdge(y,x)=(x,y)
        val next = HashMap<Long, Long>() // 起点边 id -> 终点边 id
        val edges = ArrayList<Pair<Long, Long>>()

        fun edgeId(x: Int, y: Int, horiz: Boolean): Long =
            (y.toLong() shl 21) or (x.toLong() shl 1) or if (horiz) 0L else 1L

        for (y in -1..h) {
            for (x in -1..w) {
                val tl = at(x, y)
                val tr = at(x + 1, y)
                val br = at(x + 1, y + 1)
                val bl = at(x, y + 1)
                val c = (if (tl) 8 else 0) or (if (tr) 4 else 0) or
                    (if (br) 2 else 0) or (if (bl) 1 else 0)
                if (c == 0 || c == 15) continue
                val top = edgeId(x, y, true)
                val right = edgeId(x + 1, y, false)
                val bottom = edgeId(x, y + 1, true)
                val left = edgeId(x, y, false)
                fun add(a: Long, b: Long) {
                    edges.add(a to b)
                    next[a] = b
                }
                // 统一方向：笔画内部始终在行进方向左侧（外轮廓逆时针、字腔顺时针）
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
        if (edges.isEmpty()) return emptyList()

        fun pointOf(id: Long): Pt {
            val horiz = (id and 1L) == 0L
            val x = ((id shr 1) and 0x3FFFFFL).toInt()
            val y = (id shr 21).toInt()
            return if (horiz) Pt(x + 0.5f, y.toFloat()) else Pt(x.toFloat(), y + 0.5f)
        }

        // 连接成闭合环
        val visited = HashSet<Long>()
        val loops = ArrayList<List<Pt>>()
        for ((start, _) in edges) {
            if (start in visited) continue
            var cur = start
            val loop = ArrayList<Pt>()
            var guard = 0
            while (cur !in visited && guard < 200000) {
                visited.add(cur)
                loop.add(pointOf(cur))
                cur = next[cur] ?: break
                guard++
            }
            if (loop.size >= 3) loops.add(loop)
        }
        if (loops.isEmpty()) return emptyList()

        // 保证外轮廓与孔方向相反（非零填充正确显示字腔）：按有符号面积绝对值排序，交替方向
        val oriented = ArrayList<List<Pt>>()
        val sorted = loops.map { l -> val a = signedArea(l); l to a }.sortedByDescending { abs(it.second) }
        sorted.forEachIndexed { idx, (l, a) ->
            val wantPositive = (idx % 2 == 0)
            oriented.add(if ((a >= 0f) == wantPositive) l else l.reversed())
        }

        // 坐标归一化到 1000 upm / 800 高，保持比例居中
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

        // 平滑 + 简化（保留细节、去掉像素台阶）
        val out = ArrayList<List<GlyphPoint>>()
        for (l in scaled) {
            var pts = chaikin(l, 1)
            pts = simplifyClosed(pts, 1.2f)
            if (pts.size >= 3) out.add(pts.map { GlyphPoint(it.x.toInt(), it.y.toInt()) })
        }
        return out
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

    /** Chaikin 切角平滑（闭合） */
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

    /** 闭合环 Douglas-Peucker 简化 */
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
