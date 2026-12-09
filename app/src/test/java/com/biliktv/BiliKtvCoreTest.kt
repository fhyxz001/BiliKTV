package com.biliktv

import com.biliktv.data.api.WbiSigner
import com.biliktv.util.PinyinSearch
import com.biliktv.util.SongTitleParser
import org.junit.Assert.assertEquals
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
}
