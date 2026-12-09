package com.biliktv.data.api

import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.FolderSourceType
import com.biliktv.data.model.KtvSongItem
import com.biliktv.data.model.PlaybackMediaInfo
import com.biliktv.data.model.QrCodeSession
import com.biliktv.data.model.QrPollStatus
import com.biliktv.data.model.QualityOption
import com.biliktv.data.model.UserInfo
import com.biliktv.data.model.VideoPart
import com.biliktv.util.PinyinSearch
import com.biliktv.util.SongTitleParser
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLDecoder
import java.util.concurrent.TimeUnit

class BiliApiClient(
    private val sessionStore: BiliSessionStore
) {
    private val gson = Gson()

    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    @Volatile
    private var cachedImgKey: String = ""

    @Volatile
    private var cachedSubKey: String = ""

    private fun buildRequest(url: String, referer: String = DEFAULT_REFERER): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", DESKTOP_USER_AGENT)
            .header("Referer", referer)
            .header("Origin", "https://www.bilibili.com")
            .header("Accept", "application/json, text/plain, */*")

        val cookie = sessionStore.getCookieHeader()
        if (cookie.isNotBlank()) {
            builder.header("Cookie", cookie)
        }
        return builder.build()
    }

    private suspend fun ensureBuvidIfNeeded() {
        val cookies = sessionStore.getCookies()
        if (!cookies["buvid3"].isNullOrBlank()) return
        runCatching {
            val req = buildRequest("https://api.bilibili.com/x/frontend/finger/spi")
            okHttpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: return@use
                val root = gson.fromJson(body, JsonObject::class.java)
                val data = root?.getAsJsonObject("data") ?: return@use
                val b3 = data.str("b_3")
                val b4 = data.str("b_4")
                sessionStore.saveBuvid(b3, b4)
            }
        }
    }

    suspend fun generateQrCode(): Result<QrCodeSession> = withContext(Dispatchers.IO) {
        runCatching {
            ensureBuvidIfNeeded()
            val req = buildRequest("https://passport.bilibili.com/x/passport-login/web/qrcode/generate")
            okHttpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: error("Empty response")
                val root = gson.fromJson(body, JsonObject::class.java)
                val code = root.int("code", -1)
                if (code != 0) error(root.str("message").ifBlank { "生成二维码失败 ($code)" })
                val data = root.getAsJsonObject("data") ?: error("Missing QR data")
                QrCodeSession(
                    url = data.str("url"),
                    qrcodeKey = data.str("qrcode_key")
                )
            }
        }
    }

    suspend fun pollQrCode(qrcodeKey: String): QrPollStatus = withContext(Dispatchers.IO) {
        try {
            val url = "https://passport.bilibili.com/x/passport-login/web/qrcode/poll?qrcode_key=$qrcodeKey"
            val req = buildRequest(url)
            okHttpClient.newCall(req).execute().use { resp ->
                val setCookies = resp.headers("Set-Cookie")
                val body = resp.body?.string() ?: return@withContext QrPollStatus.Error("响应为空")
                val root = gson.fromJson(body, JsonObject::class.java)
                val topCode = root.int("code", -1)
                if (topCode != 0) {
                    return@withContext QrPollStatus.Error(root.str("message").ifBlank { "请求失败 ($topCode)" })
                }
                val data = root.getAsJsonObject("data") ?: return@withContext QrPollStatus.Error("缺少登录数据")
                when (val statusCode = data.int("code", -1)) {
                    86101 -> QrPollStatus.WaitingScan
                    86090 -> QrPollStatus.WaitingConfirm
                    86038 -> QrPollStatus.Expired
                    0 -> {
                        val cookies = LinkedHashMap<String, String>()
                        // Parse Set-Cookie headers
                        for (header in setCookies) {
                            val pair = header.substringBefore(';').trim()
                            val eq = pair.indexOf('=')
                            if (eq > 0) {
                                val k = pair.substring(0, eq).trim()
                                val v = pair.substring(eq + 1).trim()
                                if (k.isNotEmpty() && v.isNotEmpty()) {
                                    cookies[k] = v
                                }
                            }
                        }
                        // Also parse cross-domain callback URL query params as fallback
                        val callbackUrl = data.str("url")
                        val httpUrl = callbackUrl.toHttpUrlOrNull()
                        if (httpUrl != null) {
                            listOf("DedeUserID", "DedeUserID__ckMd5", "SESSDATA", "bili_jct", "sid").forEach { key ->
                                val value = httpUrl.queryParameter(key)
                                if (!value.isNullOrBlank()) {
                                    cookies[key] = URLDecoder.decode(value, "UTF-8")
                                }
                            }
                        }
                        val refreshToken = data.str("refresh_token")
                        if (cookies["SESSDATA"].isNullOrBlank()) {
                            QrPollStatus.Error("未获取到登录凭证 (SESSDATA)")
                        } else {
                            sessionStore.saveCookies(cookies, refreshToken)
                            ensureBuvidIfNeeded()
                            QrPollStatus.Success(cookies, refreshToken)
                        }
                    }
                    else -> QrPollStatus.Error(data.str("message").ifBlank { "未知状态 ($statusCode)" })
                }
            }
        } catch (t: Throwable) {
            QrPollStatus.Error(t.message ?: "网络异常")
        }
    }

    suspend fun getNavInfo(): Result<UserInfo> = withContext(Dispatchers.IO) {
        runCatching {
            ensureBuvidIfNeeded()
            val req = buildRequest("https://api.bilibili.com/x/web-interface/nav")
            okHttpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: error("Empty response")
                val root = gson.fromJson(body, JsonObject::class.java)
                val code = root.int("code", -1)
                val data = root.getAsJsonObject("data")
                val wbiImg = data?.getAsJsonObject("wbi_img")
                val imgKey = WbiSigner.extractKeyFromUrl(wbiImg?.str("img_url").orEmpty())
                val subKey = WbiSigner.extractKeyFromUrl(wbiImg?.str("sub_url").orEmpty())
                if (imgKey.isNotBlank() && subKey.isNotBlank()) {
                    cachedImgKey = imgKey
                    cachedSubKey = subKey
                }
                if (code != 0 || data == null || !data.bool("isLogin")) {
                    error("未登录或登录已过期")
                }
                UserInfo(
                    mid = data.long("mid"),
                    uname = data.str("uname"),
                    face = normalizeUrl(data.str("face")),
                    isVip = data.int("vipStatus", 0) == 1,
                    imgKey = imgKey,
                    subKey = subKey
                )
            }
        }
    }

    suspend fun getAllFolders(mid: Long): Result<List<FavFolder>> = withContext(Dispatchers.IO) {
        runCatching {
            val result = mutableListOf<FavFolder>()

            // 1. Created folders
            val createdUrl = "https://api.bilibili.com/x/v3/fav/folder/created/list-all?up_mid=$mid"
            okHttpClient.newCall(buildRequest(createdUrl)).execute().use { resp ->
                val body = resp.body?.string() ?: error("Empty folder response")
                val root = gson.fromJson(body, JsonObject::class.java)
                val code = root.int("code", -1)
                if (code != 0) error(root.str("message").ifBlank { "获取收藏夹失败 ($code)" })
                val list = root.getAsJsonObject("data")?.getAsJsonArray("list")
                list?.forEach { el ->
                    val obj = el.asJsonObject
                    result += FavFolder(
                        id = obj.long("id"),
                        fid = obj.long("fid"),
                        mid = obj.long("mid"),
                        title = obj.str("title"),
                        mediaCount = obj.int("media_count"),
                        cover = normalizeUrl(obj.str("cover")),
                        isCollected = false,
                        sourceType = FolderSourceType.FAVORITE
                    )
                }
            }

            // 2. Collected / Subscribed folders & seasons (up to 3 pages = 60 items)
            var pn = 1
            var hasMore = true
            while (hasMore && pn <= 3) {
                val collectedUrl =
                    "https://api.bilibili.com/x/v3/fav/folder/collected/list?up_mid=$mid&pn=$pn&ps=20&platform=web"
                val pageSuccess = runCatching {
                    okHttpClient.newCall(buildRequest(collectedUrl)).execute().use { resp ->
                        val body = resp.body?.string() ?: return@use false
                        val root = gson.fromJson(body, JsonObject::class.java)
                        if (root.int("code", -1) != 0) return@use false
                        val data = root.getAsJsonObject("data") ?: return@use false
                        val list = data.getAsJsonArray("list")
                        list?.forEach { el ->
                            val obj = el.asJsonObject
                            val type = obj.int("type", 11)
                            val sourceType = if (type == 21) {
                                FolderSourceType.SEASON
                            } else {
                                FolderSourceType.FAVORITE
                            }
                            result += FavFolder(
                                id = obj.long("id"),
                                fid = obj.long("fid"),
                                mid = obj.long("mid"),
                                title = obj.str("title"),
                                mediaCount = obj.int("media_count"),
                                cover = normalizeUrl(obj.str("cover")),
                                isCollected = true,
                                sourceType = sourceType
                            )
                        }
                        hasMore = data.bool("has_more")
                        true
                    }
                }.getOrDefault(false)
                if (!pageSuccess) break
                pn++
            }

            result
        }
    }

    data class FolderPageResult(
        val items: List<KtvSongItem>,
        val hasMore: Boolean,
        val totalCount: Int
    )

    suspend fun getFolderPage(
        folderId: Long,
        sourceType: FolderSourceType,
        page: Int,
        startIndexOffset: Int
    ): Result<FolderPageResult> = withContext(Dispatchers.IO) {
        runCatching {
            val url = when (sourceType) {
                FolderSourceType.FAVORITE ->
                    "https://api.bilibili.com/x/v3/fav/resource/list?media_id=$folderId&pn=$page&ps=20&keyword=&order=mtime&type=0&tid=0&platform=web"
                FolderSourceType.SEASON ->
                    "https://api.bilibili.com/x/space/fav/season/list?season_id=$folderId&pn=$page&ps=20"
            }

            okHttpClient.newCall(buildRequest(url)).execute().use { resp ->
                val body = resp.body?.string() ?: error("Empty response")
                val root = gson.fromJson(body, JsonObject::class.java)
                val code = root.int("code", -1)
                if (code != 0) error(root.str("message").ifBlank { "加载收藏夹内容失败 ($code)" })
                val data = root.getAsJsonObject("data") ?: error("Missing data")
                val info = data.getAsJsonObject("info")
                val totalCount = info?.int("media_count") ?: 0
                val hasMore = data.bool("has_more")
                val medias = data.getAsJsonArray("medias")

                val items = mutableListOf<KtvSongItem>()
                var idx = startIndexOffset
                medias?.forEach { el ->
                    val obj = el.asJsonObject
                    val attr = obj.int("attr", 0)
                    val rawTitle = obj.str("title")
                    val bvid = obj.str("bvid")
                    val isInvalid = attr == 9 || rawTitle == "已失效视频" || bvid.isBlank()
                    val upper = obj.getAsJsonObject("upper")
                    val upperName = upper?.str("name").orEmpty().ifBlank { "未知UP主" }
                    val ugc = obj.getAsJsonObject("ugc")
                    val firstCid = ugc?.long("first_cid") ?: 0L
                    val parsed = SongTitleParser.parse(rawTitle, upperName)
                    val searchText = "${parsed.displayTitle} ${parsed.artist} $rawTitle $upperName"
                    val pinyin = PinyinSearch.getInitials("${parsed.displayTitle}${parsed.artist}$rawTitle")

                    idx++
                    items += KtvSongItem(
                        aid = obj.long("id"),
                        bvid = bvid,
                        firstCid = firstCid,
                        indexNumber = idx,
                        rawTitle = rawTitle,
                        displayTitle = parsed.displayTitle,
                        artist = parsed.artist,
                        upperName = upperName,
                        coverUrl = normalizeUrl(obj.str("cover")),
                        durationSec = obj.int("duration"),
                        pageCount = obj.int("page", 1).coerceAtLeast(1),
                        isInvalid = isInvalid,
                        pinyinInitials = pinyin,
                        searchKey = searchText.lowercase()
                    )
                }

                FolderPageResult(
                    items = items,
                    hasMore = hasMore,
                    totalCount = totalCount
                )
            }
        }
    }

    suspend fun getVideoParts(bvid: String): Result<List<VideoPart>> = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://api.bilibili.com/x/player/pagelist?bvid=$bvid"
            okHttpClient.newCall(buildRequest(url, "https://www.bilibili.com/video/$bvid")).execute().use { resp ->
                val body = resp.body?.string() ?: error("Empty pagelist response")
                val root = gson.fromJson(body, JsonObject::class.java)
                val code = root.int("code", -1)
                if (code != 0) error(root.str("message").ifBlank { "获取视频分P失败 ($code)" })
                val data = root.getAsJsonArray("data") ?: error("Missing pagelist data")
                data.map { el ->
                    val obj = el.asJsonObject
                    VideoPart(
                        cid = obj.long("cid"),
                        page = obj.int("page", 1),
                        partTitle = obj.str("part").ifBlank { "P${obj.int("page", 1)}" },
                        durationSec = obj.int("duration", 0)
                    )
                }
            }
        }
    }

    suspend fun getPlayUrl(bvid: String, cid: Long, preferredQn: Int = 80): Result<PlaybackMediaInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (cachedImgKey.isBlank() || cachedSubKey.isBlank()) {
                    getNavInfo()
                }

                val dashResult = fetchPlayUrlInternal(bvid, cid, preferredQn, fnval = 16)
                val progressiveResult = if (dashResult.videoUrls.isEmpty() || dashResult.audioUrls.isEmpty()) {
                    fetchPlayUrlInternal(bvid, cid, preferredQn.coerceAtMost(80), fnval = 1)
                } else {
                    null
                }

                if (progressiveResult != null && progressiveResult.progressiveUrls.isNotEmpty()) {
                    progressiveResult
                } else {
                    dashResult
                }
            }
        }

    private fun fetchPlayUrlInternal(
        bvid: String,
        cid: Long,
        preferredQn: Int,
        fnval: Int
    ): PlaybackMediaInfo {
        val rawParams = mapOf(
            "bvid" to bvid,
            "cid" to cid.toString(),
            "qn" to preferredQn.toString(),
            "fnval" to fnval.toString(),
            "fnver" to "0",
            "fourk" to "1"
        )
        val url = if (cachedImgKey.isNotBlank() && cachedSubKey.isNotBlank()) {
            val signed = WbiSigner.signParams(rawParams, cachedImgKey, cachedSubKey)
            val qs = signed.entries.joinToString("&") { "${it.key}=${it.value}" }
            "https://api.bilibili.com/x/player/wbi/playurl?$qs"
        } else {
            val qs = rawParams.entries.joinToString("&") { "${it.key}=${it.value}" }
            "https://api.bilibili.com/x/player/playurl?$qs"
        }

        val req = buildRequest(url, "https://www.bilibili.com/video/$bvid")
        okHttpClient.newCall(req).execute().use { resp ->
            val body = resp.body?.string() ?: error("Empty playurl response")
            val root = gson.fromJson(body, JsonObject::class.java)
            val code = root.int("code", -1)
            if (code != 0) error(root.str("message").ifBlank { "获取播放地址失败 ($code)" })
            val data = root.getAsJsonObject("data") ?: error("Missing playurl data")

            val acceptQns = data.getAsJsonArray("accept_quality")?.map { it.asInt } ?: emptyList()
            val acceptDescs = data.getAsJsonArray("accept_description")?.map { it.asString } ?: emptyList()
            val qualities = acceptQns.zip(acceptDescs).map { (q, d) -> QualityOption(q, d) }

            val dash = data.getAsJsonObject("dash")
            val videoUrls = mutableListOf<String>()
            val audioUrls = mutableListOf<String>()
            var resolvedQn = data.int("quality", preferredQn)

            if (dash != null) {
                val videos = dash.getAsJsonArray("video")?.map { it.asJsonObject } ?: emptyList()
                if (videos.isNotEmpty()) {
                    // Pick exact qn or closest lower/equal qn, prioritizing H.264 (avc1) -> HEVC (hev1) -> AV1
                    val targetVideo = pickBestVideoStream(videos, preferredQn)
                    if (targetVideo != null) {
                        resolvedQn = targetVideo.int("id", resolvedQn)
                        extractStreamUrls(targetVideo, videoUrls)
                    }
                }
                val audios = dash.getAsJsonArray("audio")?.map { it.asJsonObject } ?: emptyList()
                if (audios.isNotEmpty()) {
                    val bestAudio = audios.maxByOrNull { it.long("bandwidth") }
                    if (bestAudio != null) {
                        extractStreamUrls(bestAudio, audioUrls)
                    }
                }
            }

            val progressiveUrls = mutableListOf<String>()
            val durl = data.getAsJsonArray("durl")
            if (durl != null && durl.size() > 0) {
                val first = durl[0].asJsonObject
                extractDurlUrls(first, progressiveUrls)
            }

            if (videoUrls.isEmpty() && progressiveUrls.isEmpty()) {
                error("未找到可播放的视频流")
            }

            return PlaybackMediaInfo(
                bvid = bvid,
                cid = cid,
                selectedQn = resolvedQn,
                availableQualities = qualities,
                videoUrls = videoUrls,
                audioUrls = audioUrls,
                progressiveUrls = progressiveUrls
            )
        }
    }

    private fun pickBestVideoStream(videos: List<JsonObject>, preferredQn: Int): JsonObject? {
        val exactOrLower = videos.filter { it.int("id") <= preferredQn }
        val pool = if (exactOrLower.isNotEmpty()) exactOrLower else videos
        val bestQn = pool.maxOfOrNull { it.int("id") } ?: return null
        val sameQn = pool.filter { it.int("id") == bestQn }
        return sameQn.minByOrNull { stream ->
            val codecs = stream.str("codecs").lowercase()
            when {
                codecs.startsWith("avc") -> 0
                codecs.startsWith("hev") || codecs.startsWith("hvc") -> 1
                else -> 2
            }
        }
    }

    private fun extractStreamUrls(stream: JsonObject, out: MutableList<String>) {
        val baseUrl = stream.str("baseUrl").ifBlank { stream.str("base_url") }
        if (baseUrl.isNotBlank()) out += normalizeUrl(baseUrl)
        val backups = stream.getAsJsonArray("backupUrl") ?: stream.getAsJsonArray("backup_url")
        backups?.forEach { el ->
            val u = el.asString
            if (u.isNotBlank()) out += normalizeUrl(u)
        }
    }

    private fun extractDurlUrls(durlObj: JsonObject, out: MutableList<String>) {
        val url = durlObj.str("url")
        if (url.isNotBlank()) out += normalizeUrl(url)
        val backups = durlObj.getAsJsonArray("backup_url")
        backups?.forEach { el ->
            val u = el.asString
            if (u.isNotBlank()) out += normalizeUrl(u)
        }
    }

    private fun normalizeUrl(url: String): String {
        return if (url.startsWith("http://")) {
            "https://${url.removePrefix("http://")}"
        } else {
            url
        }
    }

    private fun JsonObject.str(key: String): String =
        get(key)?.takeIf { !it.isJsonNull }?.asString ?: ""

    private fun JsonObject.int(key: String, default: Int = 0): Int =
        get(key)?.takeIf { !it.isJsonNull }?.asInt ?: default

    private fun JsonObject.long(key: String, default: Long = 0L): Long =
        get(key)?.takeIf { !it.isJsonNull }?.asLong ?: default

    private fun JsonObject.bool(key: String, default: Boolean = false): Boolean =
        get(key)?.takeIf { !it.isJsonNull }?.asBoolean ?: default

    companion object {
        const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        const val DEFAULT_REFERER = "https://www.bilibili.com/"
    }
}
