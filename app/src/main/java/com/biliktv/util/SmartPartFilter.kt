package com.biliktv.util

import com.biliktv.data.model.VideoPart

/**
 * Smart multi-P filter for Bilibili KTV videos:
 * When parts contain `on vocal` alongside `off vocal` or `和声伴奏`,
 * only the `on vocal` part(s) are retained.
 */
object SmartPartFilter {

    private val onVocalRegex = Regex("""(?i)(?<![a-z])on[\s_-]*vocal(?![a-z])""")
    private val offVocalRegex = Regex("""(?i)(?<![a-z])off[\s_-]*vocal(?![a-z])""")

    fun isOnVocal(partTitle: String): Boolean = onVocalRegex.containsMatchIn(partTitle)

    fun isOffVocalOrHarmony(partTitle: String): Boolean {
        return offVocalRegex.containsMatchIn(partTitle) || partTitle.contains("和声伴奏")
    }

    fun filter(parts: List<VideoPart>): List<VideoPart> {
        if (parts.size <= 1) return parts
        val onVocalParts = parts.filter { isOnVocal(it.partTitle) }
        val hasOffOrHarmony = parts.any { isOffVocalOrHarmony(it.partTitle) }
        return if (onVocalParts.isNotEmpty() && hasOffOrHarmony) {
            onVocalParts
        } else {
            parts
        }
    }
}
