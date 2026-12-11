package com.biliktv

import com.biliktv.data.api.WbiSigner
import com.biliktv.data.model.VideoPart
import com.biliktv.ui.theme.shouldUsePhoneLandscapeLayout
import com.biliktv.ui.theme.shouldUsePhonePortraitLayout
import com.biliktv.util.PinyinSearch
import com.biliktv.util.SmartPartFilter
import com.biliktv.util.SongTitleParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BiliKtvCoreTest {

    @Test
    fun testSongTitleParser() {
        val p1 = SongTitleParser.parse("【KTV】周杰伦 - 晴天（纯享版/滚动歌词）", "UP主")
        assertEquals("晴天", p1.displayTitle)
        assertEquals("周杰伦", p1.artist)

        val p2 = SongTitleParser.parse("[4K60帧 KTV] 邓紫棋《泡沫》原版MV", "UP主")
        assertEquals("泡沫", p2.displayTitle)
        assertEquals("邓紫棋", p2.artist)

        val p3 = SongTitleParser.parse("十年 KTV版", "陈奕迅精选")
        assertEquals("十年", p3.displayTitle)
        assertEquals("陈奕迅精选", p3.artist)
    }

    @Test
    fun testPinyinInitials() {
        assertEquals("ZJLQT", PinyinSearch.getInitials("周杰伦晴天"))
        assertEquals("DZQPM", PinyinSearch.getInitials("邓紫棋泡沫"))
        assertEquals("DZQ", PinyinSearch.getInitials("鄧紫棋"))
        assertEquals("CYX10N", PinyinSearch.getInitials("陈奕迅10年"))
        assertEquals("KTVGS", PinyinSearch.getInitials("KTV歌声"))
    }

    @Test
    fun testWbiSignerProducesValidRidAndTimestamp() {
        val imgKey = "7cd084941338484aae1ad9425b84077c"
        val subKey = "4932caff0ff746eab6f01bf08b70ac45"
        val mixin = WbiSigner.getMixinKey(imgKey, subKey)
        assertEquals(32, mixin.length)

        val signed = WbiSigner.signParams(
            params = mapOf("bvid" to "BV1xx411c7mD", "cid" to "123456"),
            imgKey = imgKey,
            subKey = subKey,
            timestampSec = 1700000000L
        )
        assertEquals("1700000000", signed["wts"])
        assertTrue((signed["w_rid"] ?: "").length == 32)
    }

    @Test
    fun testSmartPartFilterKeepsOnlyOnVocalWhenOffVocalOrHarmonyExists() {
        val parts = listOf(
            VideoPart(cid = 1L, page = 1, partTitle = "晴天 (off vocal)", durationSec = 260),
            VideoPart(cid = 2L, page = 2, partTitle = "晴天 (On Vocal)", durationSec = 260),
            VideoPart(cid = 3L, page = 3, partTitle = "晴天 (和声伴奏)", durationSec = 260)
        )
        val filtered = SmartPartFilter.filter(parts)
        assertEquals(1, filtered.size)
        assertEquals(2L, filtered.first().cid)

        val medleyParts = listOf(
            VideoPart(cid = 10L, page = 1, partTitle = "歌曲A on-vocal", durationSec = 200),
            VideoPart(cid = 11L, page = 2, partTitle = "歌曲A off-vocal", durationSec = 200),
            VideoPart(cid = 12L, page = 3, partTitle = "歌曲B on_vocal", durationSec = 210),
            VideoPart(cid = 13L, page = 4, partTitle = "歌曲B 和声伴奏", durationSec = 210)
        )
        val filteredMedley = SmartPartFilter.filter(medleyParts)
        assertEquals(listOf(10L, 12L), filteredMedley.map { it.cid })

        // Normal multi-P video without vocal tags should remain intact
        val normalParts = listOf(
            VideoPart(cid = 20L, page = 1, partTitle = "周杰伦 - 晴天", durationSec = 260),
            VideoPart(cid = 21L, page = 2, partTitle = "周杰伦 - 七里香", durationSec = 290)
        )
        assertEquals(2, SmartPartFilter.filter(normalParts).size)

        // Only off vocal without any on vocal should not return empty
        val onlyOffVocal = listOf(
            VideoPart(cid = 30L, page = 1, partTitle = "off vocal", durationSec = 200),
            VideoPart(cid = 31L, page = 2, partTitle = "和声伴奏", durationSec = 200)
        )
        assertEquals(2, SmartPartFilter.filter(onlyOffVocal).size)
    }

    @Test
    fun testPhonePortraitDetection() {
        // Small portrait phone (< 600dp, non-TV) -> enabled
        assertTrue(
            shouldUsePhonePortraitLayout(
                isTv = false,
                isPortraitOrientation = true,
                isLandscapeOrientation = false,
                screenWidthDp = 393,
                screenHeightDp = 851
            )
        )
        // Phone rotated to landscape -> disabled
        assertFalse(
            shouldUsePhonePortraitLayout(
                isTv = false,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 851,
                screenHeightDp = 393
            )
        )
        // Portrait tablet (>= 600dp) -> disabled
        assertFalse(
            shouldUsePhonePortraitLayout(
                isTv = false,
                isPortraitOrientation = true,
                isLandscapeOrientation = false,
                screenWidthDp = 768,
                screenHeightDp = 1024
            )
        )
        // TV / TV box even with quirky small dp -> always disabled
        assertFalse(
            shouldUsePhonePortraitLayout(
                isTv = true,
                isPortraitOrientation = true,
                isLandscapeOrientation = false,
                screenWidthDp = 480,
                screenHeightDp = 720
            )
        )
    }

    @Test
    fun testPhoneLandscapeDetection() {
        // Narrow landscape phone (640x360dp, non-TV) -> enabled
        assertTrue(
            shouldUsePhoneLandscapeLayout(
                isTv = false,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 640,
                screenHeightDp = 360
            )
        )
        // Standard modern landscape phone (851x393dp, non-TV) -> enabled
        assertTrue(
            shouldUsePhoneLandscapeLayout(
                isTv = false,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 851,
                screenHeightDp = 393
            )
        )
        // Tall-aspect landscape phone (915x412dp, non-TV) -> enabled
        assertTrue(
            shouldUsePhoneLandscapeLayout(
                isTv = false,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 915,
                screenHeightDp = 412
            )
        )
        // Phone rotated back to portrait -> disabled
        assertFalse(
            shouldUsePhoneLandscapeLayout(
                isTv = false,
                isPortraitOrientation = true,
                isLandscapeOrientation = false,
                screenWidthDp = 393,
                screenHeightDp = 851
            )
        )
        // Landscape tablet (height >= 500dp) -> disabled
        assertFalse(
            shouldUsePhoneLandscapeLayout(
                isTv = false,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 1024,
                screenHeightDp = 768
            )
        )
        // TV / TV box even with compact landscape height -> always disabled
        assertFalse(
            shouldUsePhoneLandscapeLayout(
                isTv = true,
                isPortraitOrientation = false,
                isLandscapeOrientation = true,
                screenWidthDp = 960,
                screenHeightDp = 480
            )
        )
    }
}
