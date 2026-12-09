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
    val sourceType: FolderSourceType = FolderSourceType.FAVORITE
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

enum class AudioChannelMode(val label: String, val shortLabel: String) {
    STEREO("原唱/立体声", "立体声"),
    LEFT_ONLY("左声道 (伴奏/原唱切换)", "左声道"),
    RIGHT_ONLY("右声道 (伴奏/原唱切换)", "右声道");

    fun next(): AudioChannelMode = when (this) {
        STEREO -> LEFT_ONLY
        LEFT_ONLY -> RIGHT_ONLY
        RIGHT_ONLY -> STEREO
    }
}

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
