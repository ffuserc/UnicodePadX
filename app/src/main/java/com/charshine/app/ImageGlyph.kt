package com.charshine.app

import android.graphics.Bitmap

/** 图片导入造字：图片 → 二值化（黑白两色）→ 轮廓 */
object ImageGlyph {

    data class Img(val w: Int, val h: Int, val ink: BooleanArray)

    /**
     * 等比缩小到 maxSize 以内并二值化（黑 = 笔画）。
     * - 透明底占多数（透明 PNG 图标）：用 alpha 当笔画
     * - 否则：Otsu 阈值（只统计不透明像素）+ 少数类当笔画（蓝/黑底白字会自动反相）
     * invert = true 时手动反色
     */
    fun binarize(src: Bitmap, maxSize: Int = 96, invert: Boolean = false): Img {
        val sw = src.width
        val sh = src.height
        if (sw <= 0 || sh <= 0) return Img(0, 0, BooleanArray(0))
        val scale = minOf(maxSize.toFloat() / sw, maxSize.toFloat() / sh, 1f)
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
            val r = (p ushr 16) and 0xFF
            val g = (p ushr 8) and 0xFF
            val b = p and 0xFF
            gray[i] = (r * 299 + g * 587 + b * 114) / 1000
            opaque[i] = a >= 128
            if (opaque[i]) opaqueCount++
        }

        val ink = BooleanArray(w * h)
        if (opaqueCount == 0) return Img(w, h, ink)

        if (opaqueCount * 2 < w * h) {
            // 透明底占多数：用 alpha 当笔画
            for (i in px.indices) ink[i] = opaque[i]
        } else {
            // Otsu 阈值（只统计不透明像素）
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
            // 少数类当笔画：白底黑字 → 暗的少；蓝/黑底白字 → 亮的少
            var dark = 0
            var bright = 0
            for (i in px.indices) if (opaque[i]) {
                if (gray[i] < threshold) dark++ else bright++
            }
            val brightIsInk = bright < dark
            for (i in px.indices) {
                if (!opaque[i]) continue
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

    /** 墨点 → 字形轮廓：每行连续黑段一个矩形（字体坐标 1000 upm / 800 高，保持比例居中） */
    fun toContours(img: Img): List<List<GlyphPoint>> {
        val out = ArrayList<List<GlyphPoint>>()
        if (img.w <= 0 || img.h <= 0) return out
        val cell = minOf(1000f / img.w, 800f / img.h)
        val ox = (1000f - img.w * cell) / 2f
        val oy = (800f - img.h * cell) / 2f
        for (y in 0 until img.h) {
            var x = 0
            while (x < img.w) {
                if (img.ink[y * img.w + x]) {
                    var xe = x
                    while (xe + 1 < img.w && img.ink[y * img.w + xe + 1]) xe++
                    val x0 = (ox + x * cell).toInt()
                    val x1 = (ox + (xe + 1) * cell).toInt()
                    val yb = (oy + (img.h - 1 - y) * cell).toInt()
                    val yt = (oy + (img.h - y) * cell).toInt()
                    out.add(
                        listOf(
                            GlyphPoint(x0, yb),
                            GlyphPoint(x1, yb),
                            GlyphPoint(x1, yt),
                            GlyphPoint(x0, yt),
                        )
                    )
                    x = xe + 1
                } else {
                    x++
                }
            }
        }
        return out
    }
}
