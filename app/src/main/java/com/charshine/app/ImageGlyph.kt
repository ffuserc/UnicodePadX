package com.charshine.app

import android.graphics.Bitmap

/** 图片导入造字：图片 → 二值化（黑白两色）→ 轮廓 */
object ImageGlyph {

    data class Img(val w: Int, val h: Int, val ink: BooleanArray)

    /** 等比缩小到 maxSize 以内并二值化（黑 = 笔画） */
    fun binarize(src: Bitmap, maxSize: Int = 96): Img {
        val sw = src.width
        val sh = src.height
        if (sw <= 0 || sh <= 0) return Img(0, 0, BooleanArray(0))
        val scale = minOf(maxSize.toFloat() / sw, maxSize.toFloat() / sh, 1f)
        val w = maxOf(1, (sw * scale).toInt())
        val h = maxOf(1, (sh * scale).toInt())
        val scaled = if (w == sw && h == sh) src else Bitmap.createScaledBitmap(src, w, h, true)
        val px = IntArray(w * h)
        scaled.getPixels(px, 0, w, 0, 0, w, h)
        val ink = BooleanArray(w * h)
        for (i in px.indices) {
            val p = px[i]
            val a = (p ushr 24) and 0xFF
            val r = (p ushr 16) and 0xFF
            val g = (p ushr 8) and 0xFF
            val b = p and 0xFF
            val gray = (r * 299 + g * 587 + b * 114) / 1000
            ink[i] = a >= 128 && gray < 128
        }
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
