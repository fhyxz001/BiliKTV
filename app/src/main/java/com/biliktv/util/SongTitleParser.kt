package com.biliktv.util

/**
 * Extracts clean song title and singer/artist name from common Bilibili KTV video titles
 * (e.g. "【KTV】周杰伦 - 晴天（纯享版）", "[4K KTV] 邓紫棋《泡沫》滚动歌词").
 */
object SongTitleParser {

    data class ParsedSongTitle(
        val displayTitle: String,
        val artist: String
    )

    private val bracketPrefixRegex = Regex("""^(\s*[【\[（(][^】\]）)]*[】\]）)]\s*)+""")
    private val bracketSuffixRegex = Regex("""(\s*[【\[（(][^】\]）)]*(KTV|ktv|伴奏|歌词|纯享|原唱|消音|投屏|MV|mv|4K|1080|60帧|高音质|高清|双音轨|跟唱|字幕)[^】\]）)]*[】\]）)]\s*)+$""")
    private val trailingNoiseRegex = Regex("""\s+(KTV|ktv|KTV版|伴奏版|滚动歌词|纯享版|原版MV|投屏版|高清MV)$""")
    private val guillemetRegex = Regex("""^(.*?)《([^》]+)》""")

    fun parse(rawTitle: String, fallbackArtist: String): ParsedSongTitle {
        var cleaned = rawTitle.trim()
        if (cleaned.isEmpty()) {
            return ParsedSongTitle(rawTitle, fallbackArtist)
        }

        // Remove leading tags like 【KTV】 [4K60帧]
        cleaned = bracketPrefixRegex.replace(cleaned, "").trim()
        // Remove trailing KTV/MV tags
        cleaned = bracketSuffixRegex.replace(cleaned, "").trim()
        cleaned = trailingNoiseRegex.replace(cleaned, "").trim()

        if (cleaned.isEmpty()) {
            cleaned = rawTitle.trim()
        }

        // Pattern 1: "Artist《Song》..."
        val guillemetMatch = guillemetRegex.find(cleaned)
        if (guillemetMatch != null) {
            val maybeArtist = guillemetMatch.groupValues[1].trim().trimEnd('-', '—', ':', '：', '/')
            val songName = guillemetMatch.groupValues[2].trim()
            if (songName.isNotEmpty()) {
                return ParsedSongTitle(
                    displayTitle = songName,
                    artist = if (maybeArtist.isNotEmpty() && maybeArtist.length <= 24) maybeArtist else fallbackArtist
                )
            }
        }

        // Pattern 2: "Artist - Song" or "Artist — Song"
        val dashSeparators = listOf(" - ", " — ", " – ", "-", "—")
        for (sep in dashSeparators) {
            val idx = cleaned.indexOf(sep)
            if (idx > 0 && idx + sep.length < cleaned.length) {
                val left = cleaned.substring(0, idx).trim()
                val right = cleaned.substring(idx + sep.length).trim()
                if (left.length in 1..20 && right.isNotEmpty()) {
                    return ParsedSongTitle(
                        displayTitle = right.removeSurrounding("《", "》"),
                        artist = left
                    )
                }
            }
        }

        return ParsedSongTitle(
            displayTitle = cleaned.removeSurrounding("《", "》"),
            artist = fallbackArtist
        )
    }

    fun formatDuration(seconds: Int): String {
        if (seconds <= 0) return "00:00"
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) {
            "%d:%02d:%02d".format(h, m, s)
        } else {
            "%02d:%02d".format(m, s)
        }
    }
}
