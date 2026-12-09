package com.biliktv.data.api

import java.net.URLEncoder
import java.security.MessageDigest
import java.util.TreeMap

/**
 * Implements Bilibili's WBI request signing algorithm for `/x/player/wbi/playurl` and other WBI endpoints.
 */
object WbiSigner {

    private val MIXIN_KEY_ENC_TAB = intArrayOf(
        46, 47, 18, 2, 53, 8, 23, 32, 15, 50, 10, 31, 58, 3, 45, 35,
        27, 43, 5, 49, 33, 9, 42, 19, 29, 28, 14, 39, 12, 38, 41, 13,
        37, 48, 7, 16, 24, 55, 40, 61, 26, 17, 0, 1, 60, 51, 30, 4,
        22, 25, 54, 21, 56, 59, 6, 63, 57, 62, 11, 36, 20, 34, 44, 52
    )

    fun extractKeyFromUrl(url: String): String {
        val fileName = url.substringAfterLast('/')
        return fileName.substringBefore('.')
    }

    fun getMixinKey(imgKey: String, subKey: String): String {
        val orig = imgKey + subKey
        if (orig.length < 64) return orig
        val sb = StringBuilder(32)
        for (i in 0 until 32) {
            val idx = MIXIN_KEY_ENC_TAB[i]
            if (idx < orig.length) {
                sb.append(orig[idx])
            }
        }
        return sb.toString()
    }

    fun signParams(
        params: Map<String, String>,
        imgKey: String,
        subKey: String,
        timestampSec: Long = System.currentTimeMillis() / 1000L
    ): Map<String, String> {
        val mixinKey = getMixinKey(imgKey, subKey)
        val sorted = TreeMap<String, String>()
        for ((k, v) in params) {
            sorted[k] = v.filter { it !in "!'()*" }
        }
        sorted["wts"] = timestampSec.toString()

        val query = sorted.entries.joinToString("&") { (k, v) ->
            "${encodeUriComponent(k)}=${encodeUriComponent(v)}"
        }
        val wRid = md5(query + mixinKey)
        sorted["w_rid"] = wRid
        return sorted
    }

    private fun encodeUriComponent(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
            .replace("+", "%20")
            .replace("%7E", "~")
    }

    private fun md5(input: String): String {
        val digest = MessageDigest.getInstance("MD5").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
