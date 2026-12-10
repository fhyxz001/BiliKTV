package com.biliktv.data.model

data class UserInfo(
    val mid: Long,
    val uname: String,
    val face: String,
    val isVip: Boolean,
    val imgKey: String = "",
    val subKey: String = ""
)

data class QrCodeSession(
    val url: String,
    val qrcodeKey: String
)

/**
 * 短信验证码下发结果。
 * [captchaKey] 由 B站返回，提交验证码登录时必须原样回传；
 * [needCaptcha] 为 true 表示 B站要求极验人机验证，当前会话无法继续短信路径。
 */
data class SmsSendTicket(
    val captchaKey: String = "",
    val needCaptcha: Boolean = false
)

sealed interface QrPollStatus {
    data object WaitingScan : QrPollStatus
    data object WaitingConfirm : QrPollStatus
    data object Expired : QrPollStatus
    data class Success(val cookies: Map<String, String>, val refreshToken: String) : QrPollStatus
    data class Error(val message: String) : QrPollStatus
}

enum class FolderSourceType(val code: Int) {
    FAVORITE(11),
    SEASON(21)
}

data class FavFolder(
    val id: Long,
    val fid: Long,
    val mid: Long,
    val title: String,
    val mediaCount: Int,
    val cover: String = "",
    val isCollected: Boolean = false,
    val sourceType: FolderSourceType = FolderSourceType.FAVORITE,
    val previewCovers: List<String> = emptyList()
)

data class VideoPart(
    val cid: Long,
    val page: Int,
    val partTitle: String,
    val durationSec: Int
)

data class KtvSongItem(
    val aid: Long,
    val bvid: String,
    val firstCid: Long,
    val indexNumber: Int,
    val rawTitle: String,
    val displayTitle: String,
    val artist: String,
    val upperName: String,
    val coverUrl: String,
    val durationSec: Int,
    val pageCount: Int,
    val isInvalid: Boolean,
    val pinyinInitials: String,
    val searchKey: String
)

data class QueueEntry(
    val queueId: String,
    val song: KtvSongItem,
    val cid: Long,
    val partTitle: String? = null,
    val partDurationSec: Int? = null
) {
    val effectiveDurationSec: Int
        get() = partDurationSec ?: song.durationSec

    val effectiveTitle: String
        get() = if (!partTitle.isNullOrBlank() && song.pageCount > 1) {
            "${song.displayTitle} · $partTitle"
        } else {
            song.displayTitle
        }
}

data class QualityOption(
    val qn: Int,
    val label: String
)

data class PlaybackMediaInfo(
    val bvid: String,
    val cid: Long,
    val selectedQn: Int,
    val availableQualities: List<QualityOption>,
    val videoUrls: List<String>,
    val audioUrls: List<String>,
    val progressiveUrls: List<String>
)

enum class LoopMode(val label: String) {
    QUEUE_ORDER("顺序连播"),
    QUEUE_LOOP("列表循环"),
    SINGLE_LOOP("单曲循环");

    fun next(): LoopMode = when (this) {
        QUEUE_ORDER -> QUEUE_LOOP
        QUEUE_LOOP -> SINGLE_LOOP
        SINGLE_LOOP -> QUEUE_ORDER
    }
}
