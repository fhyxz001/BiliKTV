package com.biliktv.util

import android.graphics.Bitmap
import android.net.Uri
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.net.URLEncoder

data class SharedPlaylist(
    val title: String,
    val aids: List<Long>
)

object PlaylistShareCodec {
    private const val SCHEME = "biliktv"
    private const val HOST = "share"

    fun encode(title: String, aids: List<Long>): String {
        val safeTitle = URLEncoder.encode(title.trim().ifBlank { "BiliKTV 歌单" }, "UTF-8")
        val aidStr = aids.distinct().joinToString(",")
        return "$SCHEME://$HOST?t=$safeTitle&a=$aidStr"
    }

    fun decode(raw: String): SharedPlaylist? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("$SCHEME://$HOST")) return null
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
        val title = uri.getQueryParameter("t")?.takeIf { it.isNotBlank() } ?: "BiliKTV 分享歌单"
        val aids = uri.getQueryParameter("a")
            .orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .distinct()
        if (aids.isEmpty()) return null
        return SharedPlaylist(title = title, aids = aids)
    }

    fun decodeFromBitmap(bitmap: Bitmap): String? {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= 0 || height <= 0) return null
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val source = RGBLuminanceSource(width, height, pixels)
        val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
        return runCatching {
            MultiFormatReader().decode(binaryBitmap).text
        }.getOrNull()
    }
}
