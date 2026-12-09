package com.biliktv.util

import net.sourceforge.pinyin4j.PinyinHelper
import net.sourceforge.pinyin4j.format.HanyuPinyinCaseType
import net.sourceforge.pinyin4j.format.HanyuPinyinOutputFormat
import net.sourceforge.pinyin4j.format.HanyuPinyinToneType

/**
 * Extracts uppercase Pinyin initial letters for classic KTV initial-letter song search (e.g. "ZJL", "CYX", "QT").
 * Powered by pinyin4j so both Simplified and Traditional Chinese characters are covered accurately.
 */
object PinyinSearch {

    private val outputFormat = HanyuPinyinOutputFormat().apply {
        caseType = HanyuPinyinCaseType.UPPERCASE
        toneType = HanyuPinyinToneType.WITHOUT_TONE
    }

    fun getInitials(text: String): String {
        if (text.isBlank()) return ""
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch in 'a'..'z' -> sb.append(ch.uppercaseChar())
                ch in 'A'..'Z' -> sb.append(ch)
                ch in '0'..'9' -> sb.append(ch)
                ch.code > 127 -> {
                    val pinyins = runCatching {
                        PinyinHelper.toHanyuPinyinStringArray(ch, outputFormat)
                    }.getOrNull()
                    val first = pinyins?.firstOrNull()?.firstOrNull()
                    if (first != null && first in 'A'..'Z') {
                        sb.append(first)
                    }
                }
            }
        }
        return sb.toString()
    }
}
