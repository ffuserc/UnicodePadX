package com.charshine.app

/** Unicode 码位解析与信息（码位 ⇄ 字符） */
object UnicodeInfo {

    data class Info(
        val cp: Int,
        val text: String,
        val name: String,
        val kind: String,
        val utf8: String,
        val utf16: String,
        val note: String?,
    )

    fun isPua(cp: Int): Boolean =
        cp in 0xE000..0xF8FF || cp in 0xF0000..0xFFFFD || cp in 0x100000..0x10FFFD

    fun isSurrogate(cp: Int): Boolean = cp in 0xD800..0xDFFF

    fun formatCp(cp: Int): String = "U+" + cp.toString(16).uppercase().padStart(4, '0')

    fun textOf(cp: Int): String = String(Character.toChars(cp))

    /** 把输入解析成码位列表（支持 U+E411、E411、0xE411、\uE411、&#xE411;、十进制 58385、多个用空格分隔） */
    fun parseCodes(raw: String): List<Int>? {
        val s = raw.trim()
        if (s.isEmpty()) return null
        val tokens = s.split(Regex("[\\s,，;；]+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return null
        val out = ArrayList<Int>()
        for (t in tokens) {
            val cp = parseToken(t) ?: return null
            out.add(cp)
        }
        return out
    }

    private fun parseToken(t0: String): Int? {
        var t = t0.trim()
        if (t.isEmpty()) return null
        var hex = false
        when {
            t.startsWith("&#x", true) && t.endsWith(";") -> { t = t.substring(3, t.length - 1); hex = true }
            t.startsWith("&#") && t.endsWith(";") -> { t = t.substring(2, t.length - 1); hex = false }
            t.startsWith("U+", true) -> { t = t.substring(2); hex = true }
            t.startsWith("\\u", true) -> { t = t.substring(2); hex = true }
            t.startsWith("0x", true) -> { t = t.substring(2); hex = true }
        }
        if (t.isEmpty() || t.length > 8) return null
        val v: Int = when {
            hex -> t.toIntOrNull(16) ?: return null
            t.all { it in '0'..'9' } -> t.toIntOrNull() ?: return null
            t.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' } -> t.toIntOrNull(16) ?: return null
            else -> return null
        }
        return if (v in 0..0x10FFFF && !isSurrogate(v)) v else null
    }

    fun codesOf(text: String): List<Int> = text.codePoints().toArray().toList()

    fun info(cp: Int): Info = Info(
        cp = cp,
        text = textOf(cp),
        name = nameOf(cp),
        kind = kindOf(cp),
        utf8 = utf8Hex(cp),
        utf16 = utf16Hex(cp),
        note = noteOf(cp),
    )

    private fun nameOf(cp: Int): String {
        val n = try { Character.getName(cp) } catch (t: Throwable) { null }
        if (!n.isNullOrEmpty()) return n
        return if (isPua(cp)) "私用区字符（无标准名称）" else "（无名称）"
    }

    private fun kindOf(cp: Int): String {
        if (isPua(cp)) return "私用区（PUA）"
        if (cp in 0xAC00..0xD7A3) return "韩文音节"
        if (cp in 0x4E00..0x9FFF || cp in 0x3400..0x4DBF ||
            cp in 0x20000..0x2EBEF || cp in 0x30000..0x323AF
        ) return "CJK 统一表意文字"
        if (cp in 0x1100..0x11FF || cp in 0x3130..0x318F) return "韩文字母"
        return when (Character.getType(cp)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt() -> "组合标记"
            Character.CONTROL.toInt() -> "控制字符"
            Character.FORMAT.toInt() -> "格式字符"
            Character.SPACE_SEPARATOR.toInt(),
            Character.LINE_SEPARATOR.toInt(),
            Character.PARAGRAPH_SEPARATOR.toInt() -> "空白"
            Character.PRIVATE_USE.toInt() -> "私用区"
            Character.UNASSIGNED.toInt() -> "未分配"
            Character.OTHER_SYMBOL.toInt() -> "符号"
            Character.MATH_SYMBOL.toInt() -> "数学符号"
            Character.CURRENCY_SYMBOL.toInt() -> "货币符号"
            Character.MODIFIER_SYMBOL.toInt() -> "修饰符号"
            Character.UPPERCASE_LETTER.toInt(),
            Character.LOWERCASE_LETTER.toInt(),
            Character.TITLECASE_LETTER.toInt(),
            Character.OTHER_LETTER.toInt() -> "字母"
            Character.DECIMAL_DIGIT_NUMBER.toInt(),
            Character.OTHER_NUMBER.toInt() -> "数字"
            Character.OTHER_PUNCTUATION.toInt(),
            Character.CONNECTOR_PUNCTUATION.toInt(),
            Character.DASH_PUNCTUATION.toInt(),
            Character.START_PUNCTUATION.toInt(),
            Character.END_PUNCTUATION.toInt(),
            Character.INITIAL_QUOTE_PUNCTUATION.toInt(),
            Character.FINAL_QUOTE_PUNCTUATION.toInt() -> "标点"
            else -> "字符"
        }
    }

    private fun noteOf(cp: Int): String? {
        hangulDecompose(cp)?.let { return it }
        if (isPua(cp)) return "Unicode 不规定私用区字符的外形：字体里有这个码位就显示，没有就显示成方框。导入含该字形的字体即可显示。"
        val type = Character.getType(cp)
        if (type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt()
        ) return "组合标记：会叠加在前一个字符上（如 a + U+0336 → a̶）。"
        if (type == Character.FORMAT.toInt() || type == Character.CONTROL.toInt()) return "不可见字符：显示为空白。"
        if (type == Character.UNASSIGNED.toInt()) return "未分配的码位：字体里通常没有字形。"
        return null
    }

    private fun hangulDecompose(cp: Int): String? {
        if (cp !in 0xAC00..0xD7A3) return null
        val s = cp - 0xAC00
        val cho = s / 588
        val jung = (s % 588) / 28
        val jong = s % 28
        val choList = "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ".toList()
        val jungList = "ㅏㅐㅑㅒㅓㅔㅕㅖㅗㅘㅙㅚㅛㅜㅝㅞㅟㅠㅡㅢㅣ".toList()
        val jongList = listOf(
            "", "ㄱ", "ㄲ", "ㄳ", "ㄴ", "ㄵ", "ㄶ", "ㄷ", "ㄹ", "ㄺ", "ㄻ", "ㄼ", "ㄽ", "ㄾ",
            "ㄿ", "ㅀ", "ㅁ", "ㅂ", "ㅄ", "ㅅ", "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
        )
        var r = "韩文分解：${choList[cho]} + ${jungList[jung]}"
        if (jong > 0) r += " + ${jongList[jong]}"
        return r
    }

    private fun utf8Hex(cp: Int): String =
        textOf(cp).toByteArray(Charsets.UTF_8).joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }

    private fun utf16Hex(cp: Int): String {
        if (cp <= 0xFFFF) return cp.toString(16).uppercase().padStart(4, '0')
        val v = cp - 0x10000
        val hi = 0xD800 + (v shr 10)
        val lo = 0xDC00 + (v and 0x3FF)
        return "%04X %04X（代理对）".format(hi, lo)
    }
}
