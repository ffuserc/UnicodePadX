package com.charshine.app

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

/** 预览字体：系统默认 / 内置（assets/fonts）/ 用户导入（filesDir/fonts） */
class FontStore(private val context: Context) {

    data class FontEntry(
        val id: String,
        val label: String,
        val file: File? = null,
        val asset: String? = null,
    ) {
        val isSystem: Boolean get() = id == "system"
    }

    private val fontsDir: File
        get() = File(context.filesDir, "fonts").apply { mkdirs() }

    fun entries(): List<FontEntry> {
        val list = ArrayList<FontEntry>()
        list.add(FontEntry("system", "系统默认"))

        val builtin = try {
            context.assets.list("fonts")?.toList() ?: emptyList()
        } catch (t: Throwable) {
            emptyList()
        }
        for (f in builtin.sorted()) {
            if (f.endsWith(".ttf", true) || f.endsWith(".otf", true)) {
                list.add(FontEntry("asset:$f", f.substringBeforeLast('.'), asset = "fonts/$f"))
            }
        }

        val imported = fontsDir.listFiles()?.sortedBy { it.name } ?: emptyList()
        for (f in imported) {
            if (f.name == "自定义字体.ttf") continue
            val n = f.name.lowercase()
            if (n.endsWith(".ttf") || n.endsWith(".otf") || n.endsWith(".ttc")) {
                list.add(FontEntry("file:${f.absolutePath}", f.nameWithoutExtension, file = f))
            }
        }
        return list
    }

    fun typeface(e: FontEntry?): Typeface? {
        if (e == null || e.isSystem) return null
        return try {
            when {
                e.asset != null -> Typeface.createFromAsset(context.assets, e.asset)
                e.file != null -> Typeface.createFromFile(e.file)
                else -> null
            }
        } catch (t: Throwable) {
            null
        }
    }

    /** 该字体里有没有这个字符的字形 */
    fun hasGlyph(e: FontEntry?, text: String): Boolean {
        return try {
            val p = Paint()
            val tf = typeface(e)
            if (tf != null) p.typeface = tf
            p.hasGlyph(text)
        } catch (t: Throwable) {
            false
        }
    }

    /** 系统默认字体能不能显示（是否依赖字体回退） */
    fun systemHasGlyph(text: String): Boolean = try {
        Paint().hasGlyph(text)
    } catch (t: Throwable) {
        false
    }

    fun import(uri: Uri): FontEntry? {
        return try {
            val resolver = context.contentResolver
            var name = "font_${System.currentTimeMillis()}"
            try {
                resolver.query(uri, null, null, null, null)?.use { c ->
                    val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0 && c.moveToFirst()) {
                        c.getString(idx)?.let { if (it.isNotBlank()) name = it }
                    }
                }
            } catch (t: Throwable) {
            }
            val base = name.substringBeforeLast('.').ifBlank { "font" }
            val ext = if (name.endsWith(".otf", true)) ".otf" else ".ttf"
            var out = File(fontsDir, base + ext)
            var n = 1
            while (out.exists()) {
                out = File(fontsDir, "${base}_${n}$ext")
                n++
            }
            val input = resolver.openInputStream(uri) ?: return null
            input.use { inp -> out.outputStream().use { outp -> inp.copyTo(outp) } }
            if (out.length() <= 0L) {
                out.delete()
                return null
            }
            FontEntry("file:${out.absolutePath}", out.nameWithoutExtension, file = out)
        } catch (t: Throwable) {
            null
        }
    }

    fun delete(e: FontEntry) {
        try { e.file?.delete() } catch (t: Throwable) { }
    }
}
