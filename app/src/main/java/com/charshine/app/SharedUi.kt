package com.charshine.app

import android.graphics.Typeface
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.widget.TextView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView

/** Material 3 Expressive 不定加载动画（七种形状轮转 + 波浪进度条） */
@Composable
fun M3eLoader(
    modifier: Modifier = Modifier,
    primary: Color = Color(0xFF6750A4),
    track: Color = Color(0xFFE8DEF8),
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx -> M3eLoaderView(ctx) },
        update = { v -> v.setColors(primary.toArgb(), track.toArgb()) },
    )
}

/** 用指定字体（null 表示系统默认）渲染字符的大字预览 */
@Composable
fun CharGlyphView(
    text: String,
    font: FontStore.FontEntry?,
    store: FontStore,
    modifier: Modifier = Modifier,
    textColor: Color = Color.Black,
    fontSizeSp: Float = 88f,
    autoSize: Boolean = true,
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TextView(ctx).apply {
                gravity = Gravity.CENTER
                setTextColor(textColor.toArgb())
                setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSizeSp)
                if (autoSize && Build.VERSION.SDK_INT >= 26) {
                    try {
                        setAutoSizeTextTypeUniformWithConfiguration(
                            28, 120, 4, TypedValue.COMPLEX_UNIT_SP
                        )
                    } catch (t: Throwable) {
                    }
                }
            }
        },
        update = { tv ->
            tv.text = text
            tv.setTextColor(textColor.toArgb())
            tv.setTypeface(store.typeface(font))
            if (!autoSize) tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSizeSp)
        },
    )
}
