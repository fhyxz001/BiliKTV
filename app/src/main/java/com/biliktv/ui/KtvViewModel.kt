package com.biliktv.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.biliktv.data.api.BiliApiClient
import com.biliktv.data.api.BiliSessionStore
import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.FolderSourceType
import com.biliktv.data.model.KtvSongItem
import com.biliktv.data.model.LoopMode
import com.biliktv.data.model.QrPollStatus
import com.biliktv.data.model.QualityOption
import com.biliktv.data.model.QueueEntry
import com.biliktv.data.model.UserInfo
import com.biliktv.data.model.VideoPart
import com.biliktv.data.update.AppUpdater
import com.biliktv.data.update.ReleaseUpdateInfo
import com.biliktv.player.KtvPlayerController
import com.biliktv.util.QrCodeGenerator
import com.biliktv.util.SmartPartFilter
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    SPLASH_CHECKING,
    QR_LOGIN,
    FOLDER_SELECTION,
    KTV_HALL,
    PLAYER_FULLSCREEN
}

enum class HallSection(val label: String) {
    ALL_SONGS("全部金曲"),
    PINYIN_SEARCH("拼音点歌"),
    ARTIST_FILTER("歌星/UP主"),
    QUEUE_LIST("已点歌单")
}

data class MultiPartDialogState(
    val song: KtvSongItem,
    val isLoading: Boolean = true,
    val parts: List<VideoPart> = emptyList(),
    val error: String? = null
)

data class UpdateDialogState(
    val visible: Boolean = false,
    val currentVersion: String = "1.0.1",
    val proxyEnabled: Boolean = true,
    val proxyAddress: String = BiliSessionStore.DEFAULT_UPDATE_PROXY,
    val isChecking: Boolean = false,
    val latestInfo: ReleaseUpdateInfo? = null,
    val isDownloading: Boolean = false,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val downloadedApkPath: String? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class KtvUiState(
    val screen: AppScreen = AppScreen.SPLASH_CHECKING,
    val userInfo: UserInfo? = null,

    // QR Login
    val qrBitmap: Bitmap? = null,
    val qrStatusText: String = "正在生成登录二维码...",
    val isQrExpired: Boolean = false,
    val qrError: String? = null,

    // Folder Selection
    val folders: List<FavFolder> = emptyList(),
    val isLoadingFolders: Boolean = false,
    val folderError: String? = null,
    val currentFolder: FavFolder? = null,

    // Song Library
    val songs: List<KtvSongItem> = emptyList(),
    val invalidCount: Int = 0,
    val totalExpectedSongs: Int = 0,
    val isLoadingSongs: Boolean = false,
    val songsError: String? = null,

    // Hall Filtering & Navigation
    val hallSection: HallSection = HallSection.ALL_SONGS,
    val pinyinQuery: String = "",
    val selectedArtist: String? = null,

    // Multi-part picker dialog
    val multiPartDialog: MultiPartDialogState? = null,

    // In-app GitHub updater dialog
    val updateDialog: UpdateDialogState = UpdateDialogState(),

    // KTV Queue & Playback
    val queue: List<QueueEntry> = emptyList(),
    val currentQueueIndex: Int = -1,
    val isResolvingPlayback: Boolean = false,
    val playbackError: String? = null,
    val availableQualities: List<QualityOption> = emptyList(),
    val selectedQn: Int = 80,
    val loopMode: LoopMode = LoopMode.QUEUE_ORDER,
    val queueFinished: Boolean = false,
    val bannerNotification: String? = null,

    // Toast
    val toastMessage: String? = null
) {
    val currentEntry: QueueEntry?
        get() = queue.getOrNull(currentQueueIndex)

    val nextEntry: QueueEntry?
        get() = when {
            queue.isEmpty() || currentQueueIndex < 0 -> null
            loopMode == LoopMode.SINGLE_LOOP -> currentEntry
            currentQueueIndex + 1 < queue.size -> queue[currentQueueIndex + 1]
            loopMode == LoopMode.QUEUE_LOOP -> queue.firstOrNull()
            else -> null
        }
}

class KtvViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionStore = BiliSessionStore(application)
    private val apiClient = BiliApiClient(sessionStore)
    private val appUpdater = AppUpdater(application)

    val playerController = KtvPlayerController(
        context = application,
        okHttpClient = apiClient.okHttpClient,
        onSongEnded = { handleSongEnded() },
        onPlaybackError = { err ->
            _uiState.update { it.copy(isResolvingPlayback = false, playbackError = err) }
        }
    )

    private val _uiState = MutableStateFlow(KtvUiState())
    val uiState: StateFlow<KtvUiState> = _uiState.asStateFlow()

    private var qrPollJob: Job? = null
    private var folderLoadJob: Job? = null
    private var playResolveJob: Job? = null
    private var updateJob: Job? = null
    private var toastJob: Job? = null
    private var bannerJob: Job? = null

    init {
        startProgressTicker()
        checkExistingSession()
    }

    private fun startProgressTicker() {
        viewModelScope.launch {
            while (isActive) {
                playerController.updateProgress()
                delay(500L)
            }
        }
    }

    private fun checkExistingSession() {
        viewModelScope.launch {
            if (!sessionStore.hasSessData()) {
                enterQrLogin()
                return@launch
            }
            val navResult = apiClient.getNavInfo()
            navResult.onSuccess { user ->
                _uiState.update { it.copy(userInfo = user) }
                val lastFolder = sessionStore.getLastFolder()
                if (lastFolder != null) {
                    val folder = FavFolder(
                        id = lastFolder.first,
                        fid = lastFolder.first,
                        mid = user.mid,
                        title = lastFolder.second,
                        mediaCount = 0,
                        sourceType = lastFolder.third
                    )
                    openFolder(folder)
                } else {
                    enterFolderSelection()
                }
            }.onFailure {
                sessionStore.clearSession()
                enterQrLogin()
            }
        }
    }

    fun enterQrLogin() {
        qrPollJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.QR_LOGIN,
                qrBitmap = null,
                qrStatusText = "正在获取哔哩哔哩登录二维码...",
                isQrExpired = false,
                qrError = null
            )
        }
        refreshQrCode()
    }

    fun refreshQrCode() {
        qrPollJob?.cancel()
        qrPollJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    qrStatusText = "正在生成二维码...",
                    isQrExpired = false,
                    qrError = null
                )
            }
            val qrResult = apiClient.generateQrCode()
            qrResult.onFailure { err ->
                _uiState.update {
                    it.copy(
                        qrStatusText = "二维码生成失败",
                        qrError = err.message ?: "请检查网络连接",
                        isQrExpired = true
                    )
                }
                return@launch
            }
            val session = qrResult.getOrThrow()
            val bitmap = QrCodeGenerator.generateBitmap(session.url, 560)
            _uiState.update {
                it.copy(
                    qrBitmap = bitmap,
                    qrStatusText = "请打开手机【哔哩哔哩】App 扫码登录",
                    isQrExpired = false,
                    qrError = null
                )
            }

            while (isActive) {
                delay(2000L)
                when (val status = apiClient.pollQrCode(session.qrcodeKey)) {
                    QrPollStatus.WaitingScan -> {
                        _uiState.update {
                            it.copy(qrStatusText = "请打开手机【哔哩哔哩】App 扫码登录")
                        }
                    }
                    QrPollStatus.WaitingConfirm -> {
                        _uiState.update {
                            it.copy(qrStatusText = "已扫码！请在手机上点击【确认登录】")
                        }
                    }
                    QrPollStatus.Expired -> {
                        _uiState.update {
                            it.copy(
                                qrStatusText = "二维码已过期，请按确定键刷新",
                                isQrExpired = true
                            )
                        }
                        break
                    }
                    is QrPollStatus.Success -> {
                        _uiState.update {
                            it.copy(qrStatusText = "登录成功，正在读取账号与收藏夹...")
                        }
                        val nav = apiClient.getNavInfo()
                        nav.onSuccess { user ->
                            _uiState.update { it.copy(userInfo = user) }
                            enterFolderSelection()
                        }.onFailure { e ->
                            _uiState.update {
                                it.copy(
                                    qrStatusText = "获取用户信息失败: ${e.message}",
                                    isQrExpired = true
                                )
                            }
                        }
                        break
                    }
                    is QrPollStatus.Error -> {
                        _uiState.update {
                            it.copy(qrStatusText = "扫码状态检查中 (${status.message})")
                        }
                    }
                }
            }
        }
    }

    fun enterFolderSelection() {
        qrPollJob?.cancel()
        val user = _uiState.value.userInfo
        if (user == null) {
            enterQrLogin()
            return
        }
        _uiState.update {
            it.copy(
                screen = AppScreen.FOLDER_SELECTION,
                isLoadingFolders = true,
                folderError = null
            )
        }
        viewModelScope.launch {
            apiClient.getAllFolders(user.mid)
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            folders = list,
                            isLoadingFolders = false,
                            folderError = if (list.isEmpty()) "该账号暂无收藏夹" else null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingFolders = false,
                            folderError = err.message ?: "加载收藏夹失败"
                        )
                    }
                }
        }
    }

    fun openFolder(folder: FavFolder) {
        sessionStore.saveLastFolder(folder.id, folder.title, folder.sourceType)
        folderLoadJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.KTV_HALL,
                currentFolder = folder,
                songs = emptyList(),
                invalidCount = 0,
                totalExpectedSongs = folder.mediaCount,
                isLoadingSongs = true,
                songsError = null,
                hallSection = HallSection.ALL_SONGS,
                pinyinQuery = "",
                selectedArtist = null
            )
        }

        folderLoadJob = viewModelScope.launch {
            var page = 1
            var hasMore = true
            val accumulated = mutableListOf<KtvSongItem>()
            var invalidCounter = 0
            var rawIndexOffset = 0

            while (hasMore && isActive) {
                val res = apiClient.getFolderPage(
                    folderId = folder.id,
                    sourceType = folder.sourceType,
                    page = page,
                    startIndexOffset = rawIndexOffset
                )
                if (res.isFailure) {
                    val errMsg = res.exceptionOrNull()?.message ?: "加载歌曲失败"
                    if (accumulated.isEmpty()) {
                        _uiState.update { it.copy(isLoadingSongs = false, songsError = errMsg) }
                    } else {
                        _uiState.update { it.copy(isLoadingSongs = false) }
                        showToast("部分曲库加载中断：$errMsg")
                    }
                    return@launch
                }

                val pageData = res.getOrThrow()
                rawIndexOffset += pageData.items.size
                val validItems = pageData.items.filter { !it.isInvalid }
                invalidCounter += (pageData.items.size - validItems.size)
                accumulated.addAll(validItems)

                // Re-number valid songs cleanly 1..N
                val renumbered = accumulated.mapIndexed { i, item ->
                    item.copy(indexNumber = i + 1)
                }

                val updatedFolder = if (pageData.totalCount > 0) {
                    folder.copy(mediaCount = pageData.totalCount)
                } else {
                    folder
                }

                _uiState.update {
                    it.copy(
                        currentFolder = updatedFolder,
                        songs = renumbered,
                        invalidCount = invalidCounter,
                        totalExpectedSongs = pageData.totalCount.coerceAtLeast(renumbered.size),
                        isLoadingSongs = pageData.hasMore
                    )
                }

                hasMore = pageData.hasMore && pageData.items.isNotEmpty()
                page++
                if (hasMore) {
                    delay(140L)
                }
            }

            _uiState.update { it.copy(isLoadingSongs = false) }
        }
    }

    fun reloadCurrentFolder() {
        _uiState.value.currentFolder?.let { openFolder(it) }
    }

    fun logout() {
        qrPollJob?.cancel()
        folderLoadJob?.cancel()
        playResolveJob?.cancel()
        playerController.stop()
        sessionStore.clearSession()
        _uiState.value = KtvUiState()
        enterQrLogin()
    }

    fun setHallSection(section: HallSection) {
        _uiState.update {
            it.copy(
                hallSection = section,
                selectedArtist = if (section == HallSection.ARTIST_FILTER) it.selectedArtist else null
            )
        }
    }

    fun appendPinyinChar(ch: Char) {
        _uiState.update {
            if (it.pinyinQuery.length >= 16) it
            else it.copy(pinyinQuery = it.pinyinQuery + ch.uppercaseChar())
        }
    }

    fun backspacePinyin() {
        _uiState.update {
            if (it.pinyinQuery.isEmpty()) it
            else it.copy(pinyinQuery = it.pinyinQuery.dropLast(1))
        }
    }

    fun clearPinyin() {
        _uiState.update { it.copy(pinyinQuery = "") }
    }

    fun selectArtist(artist: String?) {
        _uiState.update { it.copy(selectedArtist = artist) }
    }

    fun onSongClicked(song: KtvSongItem, playImmediatelyIfIdle: Boolean = true) {
        if (song.pageCount > 1) {
            openMultiPartPicker(song, autoPickIfSingleFiltered = true, playImmediatelyIfIdle = playImmediatelyIfIdle)
            return
        }
        val state = _uiState.value
        val shouldPlayNow = playImmediatelyIfIdle && (state.queue.isEmpty() || state.currentQueueIndex < 0)
        if (shouldPlayNow) {
            playSongImmediately(song)
        } else {
            addSongToQueue(song)
        }
    }

    fun openMultiPartPicker(
        song: KtvSongItem,
        autoPickIfSingleFiltered: Boolean = false,
        playImmediatelyIfIdle: Boolean = true
    ) {
        _uiState.update {
            it.copy(multiPartDialog = MultiPartDialogState(song = song, isLoading = true))
        }
        viewModelScope.launch {
            apiClient.getVideoParts(song.bvid)
                .onSuccess { rawParts ->
                    val filteredParts = SmartPartFilter.filter(rawParts)
                    val currentDialog = _uiState.value.multiPartDialog
                    if (currentDialog?.song?.bvid != song.bvid) return@onSuccess

                    if (autoPickIfSingleFiltered && filteredParts.size == 1) {
                        val singlePart = filteredParts.first()
                        _uiState.update { it.copy(multiPartDialog = null) }
                        val state = _uiState.value
                        val shouldPlayNow = playImmediatelyIfIdle &&
                            (state.queue.isEmpty() || state.currentQueueIndex < 0)
                        if (shouldPlayNow) {
                            playSongImmediately(song, singlePart)
                        } else {
                            addSongToQueue(song, singlePart)
                        }
                    } else {
                        _uiState.update { state ->
                            val dialog = state.multiPartDialog
                            if (dialog?.song?.bvid == song.bvid) {
                                state.copy(
                                    multiPartDialog = dialog.copy(isLoading = false, parts = filteredParts)
                                )
                            } else state
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update { state ->
                        val dialog = state.multiPartDialog
                        if (dialog?.song?.bvid == song.bvid) {
                            state.copy(
                                multiPartDialog = dialog.copy(
                                    isLoading = false,
                                    error = err.message ?: "获取分P列表失败"
                                )
                            )
                        } else state
                    }
                }
        }
    }

    fun dismissMultiPartPicker() {
        _uiState.update { it.copy(multiPartDialog = null) }
    }

    fun queueAllParts(song: KtvSongItem, parts: List<VideoPart>, startPlayingFirst: Boolean) {
        if (parts.isEmpty()) return
        val entries = parts.map { part ->
            QueueEntry(
                queueId = UUID.randomUUID().toString(),
                song = song,
                cid = part.cid,
                partTitle = part.partTitle,
                partDurationSec = part.durationSec
            )
        }
        val currentQueue = _uiState.value.queue
        val wasEmpty = currentQueue.isEmpty() || _uiState.value.currentQueueIndex < 0
        val newQueue = currentQueue + entries
        _uiState.update { it.copy(queue = newQueue, multiPartDialog = null) }

        if (wasEmpty || startPlayingFirst) {
            val targetIdx = currentQueue.size
            playQueueIndex(targetIdx, enterFullscreen = true)
        } else {
            showToast("已将 ${parts.size} 个分P加入点歌单")
        }
    }

    fun addSongToQueue(song: KtvSongItem, part: VideoPart? = null) {
        val entry = QueueEntry(
            queueId = UUID.randomUUID().toString(),
            song = song,
            cid = part?.cid ?: song.firstCid,
            partTitle = part?.partTitle,
            partDurationSec = part?.durationSec
        )
        val state = _uiState.value
        if (state.queue.isEmpty() || state.currentQueueIndex < 0) {
            _uiState.update { it.copy(queue = listOf(entry), multiPartDialog = null) }
            playQueueIndex(0, enterFullscreen = true)
        } else {
            val newQueue = state.queue + entry
            _uiState.update { it.copy(queue = newQueue, multiPartDialog = null) }
            showToast("已点歌：《${entry.effectiveTitle}》 · 排在第 ${newQueue.size} 位")
        }
    }

    fun insertSongNext(song: KtvSongItem, part: VideoPart? = null) {
        val entry = QueueEntry(
            queueId = UUID.randomUUID().toString(),
            song = song,
            cid = part?.cid ?: song.firstCid,
            partTitle = part?.partTitle,
            partDurationSec = part?.durationSec
        )
        val state = _uiState.value
        if (state.queue.isEmpty() || state.currentQueueIndex < 0) {
            _uiState.update { it.copy(queue = listOf(entry), multiPartDialog = null) }
            playQueueIndex(0, enterFullscreen = true)
            return
        }
        val insertPos = (state.currentQueueIndex + 1).coerceAtMost(state.queue.size)
        val mutable = state.queue.toMutableList()
        mutable.add(insertPos, entry)
        _uiState.update { it.copy(queue = mutable, multiPartDialog = null) }
        showToast("已优先插播：《${entry.effectiveTitle}》")
    }

    fun playSongImmediately(song: KtvSongItem, part: VideoPart? = null) {
        val entry = QueueEntry(
            queueId = UUID.randomUUID().toString(),
            song = song,
            cid = part?.cid ?: song.firstCid,
            partTitle = part?.partTitle,
            partDurationSec = part?.durationSec
        )
        val state = _uiState.value
        val insertPos = if (state.currentQueueIndex >= 0) {
            (state.currentQueueIndex + 1).coerceAtMost(state.queue.size)
        } else {
            0
        }
        val mutable = state.queue.toMutableList()
        mutable.add(insertPos, entry)
        _uiState.update { it.copy(queue = mutable, multiPartDialog = null) }
        playQueueIndex(insertPos, enterFullscreen = true)
    }

    fun playAllFiltered(songsToPlay: List<KtvSongItem>) {
        if (songsToPlay.isEmpty()) {
            showToast("当前列表没有可播放的歌曲")
            return
        }
        val entries = songsToPlay.map { song ->
            QueueEntry(
                queueId = UUID.randomUUID().toString(),
                song = song,
                cid = song.firstCid
            )
        }
        _uiState.update { it.copy(queue = entries) }
        playQueueIndex(0, enterFullscreen = true)
        showToast("已开启连播模式，共 ${entries.size} 首歌曲")
    }

    fun playRandomSong() {
        val songs = _uiState.value.songs
        if (songs.isEmpty()) {
            showToast("曲库正在加载或为空")
            return
        }
        val pick = songs.random()
        onSongClicked(pick, playImmediatelyIfIdle = true)
    }

    fun moveQueueItemToNext(queueId: String) {
        val state = _uiState.value
        val fromIdx = state.queue.indexOfFirst { it.queueId == queueId }
        if (fromIdx < 0 || fromIdx == state.currentQueueIndex) return
        val mutable = state.queue.toMutableList()
        val item = mutable.removeAt(fromIdx)
        val newCurrentIdx = if (fromIdx < state.currentQueueIndex) {
            state.currentQueueIndex - 1
        } else {
            state.currentQueueIndex
        }
        val targetIdx = (newCurrentIdx + 1).coerceIn(0, mutable.size)
        mutable.add(targetIdx, item)
        _uiState.update { it.copy(queue = mutable, currentQueueIndex = newCurrentIdx) }
        showToast("已顶置：《${item.effectiveTitle}》")
    }

    fun removeFromQueue(queueId: String) {
        val state = _uiState.value
        val removeIdx = state.queue.indexOfFirst { it.queueId == queueId }
        if (removeIdx < 0) return
        val mutable = state.queue.toMutableList()
        mutable.removeAt(removeIdx)

        if (mutable.isEmpty()) {
            playerController.stop()
            _uiState.update {
                it.copy(
                    queue = emptyList(),
                    currentQueueIndex = -1,
                    queueFinished = false
                )
            }
            return
        }

        if (removeIdx == state.currentQueueIndex) {
            val nextIdx = removeIdx.coerceAtMost(mutable.size - 1)
            _uiState.update { it.copy(queue = mutable) }
            playQueueIndex(nextIdx, enterFullscreen = state.screen == AppScreen.PLAYER_FULLSCREEN)
        } else {
            val adjustedIdx = if (removeIdx < state.currentQueueIndex) {
                state.currentQueueIndex - 1
            } else {
                state.currentQueueIndex
            }
            _uiState.update { it.copy(queue = mutable, currentQueueIndex = adjustedIdx) }
        }
    }

    fun clearQueue() {
        playerController.stop()
        _uiState.update {
            it.copy(
                queue = emptyList(),
                currentQueueIndex = -1,
                queueFinished = false,
                screen = if (it.screen == AppScreen.PLAYER_FULLSCREEN) AppScreen.KTV_HALL else it.screen
            )
        }
        showToast("已清空点歌单")
    }

    fun playQueueIndex(index: Int, enterFullscreen: Boolean = true) {
        val queue = _uiState.value.queue
        if (index !in queue.indices) return
        val entry = queue[index]

        playResolveJob?.cancel()
        _uiState.update {
            it.copy(
                currentQueueIndex = index,
                screen = if (enterFullscreen) AppScreen.PLAYER_FULLSCREEN else it.screen,
                isResolvingPlayback = true,
                playbackError = null,
                queueFinished = false
            )
        }

        showBanner("正在播放：《${entry.effectiveTitle}》")

        playResolveJob = viewModelScope.launch {
            var resolvedCid = entry.cid
            if (resolvedCid <= 0L || (entry.partTitle == null && entry.song.pageCount > 1)) {
                val partsRes = apiClient.getVideoParts(entry.song.bvid)
                val rawParts = partsRes.getOrNull().orEmpty()
                val preferredPart = SmartPartFilter.filter(rawParts).firstOrNull()
                if (preferredPart != null) {
                    resolvedCid = preferredPart.cid
                    _uiState.update { state ->
                        val updated = state.queue.toMutableList()
                        if (index in updated.indices && updated[index].queueId == entry.queueId) {
                            updated[index] = updated[index].copy(
                                cid = resolvedCid,
                                partTitle = preferredPart.partTitle,
                                partDurationSec = preferredPart.durationSec
                            )
                        }
                        state.copy(queue = updated)
                    }
                }
            }

            if (resolvedCid <= 0L) {
                _uiState.update {
                    it.copy(isResolvingPlayback = false, playbackError = "无法获取视频分P信息 (CID)")
                }
                return@launch
            }

            val preferredQn = _uiState.value.selectedQn
            apiClient.getPlayUrl(entry.song.bvid, resolvedCid, preferredQn)
                .onSuccess { mediaInfo ->
                    _uiState.update {
                        it.copy(
                            isResolvingPlayback = false,
                            availableQualities = mediaInfo.availableQualities,
                            selectedQn = mediaInfo.selectedQn,
                            playbackError = null
                        )
                    }
                    playerController.playMedia(mediaInfo)
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isResolvingPlayback = false,
                            playbackError = err.message ?: "获取视频播放流失败"
                        )
                    }
                }
        }
    }

    fun switchQuality(qn: Int) {
        val state = _uiState.value
        val entry = state.currentEntry ?: return
        val currentPos = playerController.positionMs.value
        _uiState.update { it.copy(selectedQn = qn, isResolvingPlayback = true, playbackError = null) }
        playResolveJob?.cancel()
        playResolveJob = viewModelScope.launch {
            val cid = entry.cid.takeIf { it > 0L }
                ?: apiClient.getVideoParts(entry.song.bvid).getOrNull()?.firstOrNull()?.cid
                ?: 0L
            if (cid <= 0L) {
                _uiState.update { it.copy(isResolvingPlayback = false, playbackError = "切换画质失败") }
                return@launch
            }
            apiClient.getPlayUrl(entry.song.bvid, cid, qn)
                .onSuccess { mediaInfo ->
                    _uiState.update {
                        it.copy(
                            isResolvingPlayback = false,
                            selectedQn = mediaInfo.selectedQn,
                            availableQualities = mediaInfo.availableQualities
                        )
                    }
                    playerController.playMedia(mediaInfo, startPositionMs = currentPos)
                    val label = mediaInfo.availableQualities.firstOrNull { it.qn == mediaInfo.selectedQn }?.label ?: "新画质"
                    showBanner("已切换至 $label")
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isResolvingPlayback = false, playbackError = err.message ?: "切换画质失败")
                    }
                }
        }
    }

    fun playNextSong(fromUserSkip: Boolean = true) {
        val state = _uiState.value
        if (state.queue.isEmpty()) return

        if (!fromUserSkip && state.loopMode == LoopMode.SINGLE_LOOP) {
            playerController.replay()
            return
        }

        val nextIdx = state.currentQueueIndex + 1
        if (nextIdx < state.queue.size) {
            playQueueIndex(nextIdx, enterFullscreen = state.screen == AppScreen.PLAYER_FULLSCREEN)
        } else if (state.loopMode == LoopMode.QUEUE_LOOP || fromUserSkip) {
            if (state.queue.size == 1 && fromUserSkip) {
                playerController.replay()
                showBanner("当前仅有一首歌曲，已重新开始播放")
            } else {
                playQueueIndex(0, enterFullscreen = state.screen == AppScreen.PLAYER_FULLSCREEN)
            }
        } else {
            _uiState.update { it.copy(queueFinished = true) }
        }
    }

    fun playPreviousSong() {
        val state = _uiState.value
        if (state.queue.isEmpty()) return
        val prevIdx = if (state.currentQueueIndex - 1 >= 0) {
            state.currentQueueIndex - 1
        } else {
            state.queue.size - 1
        }
        playQueueIndex(prevIdx, enterFullscreen = state.screen == AppScreen.PLAYER_FULLSCREEN)
    }

    fun replayCurrentSong() {
        val state = _uiState.value
        if (state.currentEntry == null) return
        _uiState.update { it.copy(queueFinished = false) }
        playerController.replay()
        showBanner("重唱：《${state.currentEntry?.effectiveTitle}》")
    }

    fun cycleLoopMode() {
        val nextMode = _uiState.value.loopMode.next()
        _uiState.update { it.copy(loopMode = nextMode) }
        showBanner("播放模式：${nextMode.label}")
    }

    fun openFullscreenPlayer() {
        if (_uiState.value.currentEntry != null) {
            _uiState.update { it.copy(screen = AppScreen.PLAYER_FULLSCREEN) }
        }
    }

    fun backToKtvHall() {
        _uiState.update { it.copy(screen = AppScreen.KTV_HALL) }
    }

    fun retryCurrentPlayback() {
        val idx = _uiState.value.currentQueueIndex
        if (idx >= 0) {
            playQueueIndex(idx, enterFullscreen = true)
        }
    }

    private fun handleSongEnded() {
        playNextSong(fromUserSkip = false)
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(bannerNotification = message) }
        bannerJob = viewModelScope.launch {
            delay(4500L)
            _uiState.update { it.copy(bannerNotification = null) }
        }
    }

    fun openUpdateDialog() {
        _uiState.update {
            it.copy(
                updateDialog = it.updateDialog.copy(
                    visible = true,
                    currentVersion = appUpdater.getCurrentVersionName(),
                    proxyEnabled = sessionStore.isUpdateProxyEnabled(),
                    proxyAddress = sessionStore.getUpdateProxyAddress(),
                    errorMessage = null
                )
            )
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update {
            it.copy(updateDialog = it.updateDialog.copy(visible = false))
        }
    }

    fun setUpdateProxyEnabled(enabled: Boolean) {
        sessionStore.setUpdateProxyEnabled(enabled)
        _uiState.update {
            it.copy(
                updateDialog = it.updateDialog.copy(
                    proxyEnabled = enabled,
                    errorMessage = null
                )
            )
        }
    }

    fun setUpdateProxyAddress(address: String) {
        sessionStore.setUpdateProxyAddress(address)
        _uiState.update {
            it.copy(
                updateDialog = it.updateDialog.copy(
                    proxyAddress = address,
                    errorMessage = null
                )
            )
        }
    }

    fun resetDefaultUpdateProxy() {
        setUpdateProxyAddress(BiliSessionStore.DEFAULT_UPDATE_PROXY)
    }

    fun checkLatestUpdate() {
        val currentDialog = _uiState.value.updateDialog
        if (currentDialog.isChecking || currentDialog.isDownloading) return

        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updateDialog = it.updateDialog.copy(
                        isChecking = true,
                        latestInfo = null,
                        downloadedApkPath = null,
                        statusMessage = "正在连接 GitHub 下载页面检查最新版本...",
                        errorMessage = null
                    )
                )
            }
            val dialog = _uiState.value.updateDialog
            appUpdater.checkLatestRelease(dialog.proxyEnabled, dialog.proxyAddress)
                .onSuccess { info ->
                    val statusMsg = if (info.hasNewVersion) {
                        "发现新版本 v${info.displayVersion}，可直接下载更新"
                    } else {
                        "当前已是最新版本 (v${info.displayVersion})"
                    }
                    _uiState.update {
                        it.copy(
                            updateDialog = it.updateDialog.copy(
                                isChecking = false,
                                latestInfo = info,
                                statusMessage = statusMsg,
                                errorMessage = null
                            )
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            updateDialog = it.updateDialog.copy(
                                isChecking = false,
                                statusMessage = null,
                                errorMessage = err.message ?: "检查更新失败"
                            )
                        )
                    }
                }
        }
    }

    fun downloadAndInstallLatest() {
        val dialog = _uiState.value.updateDialog
        val info = dialog.latestInfo ?: return
        if (dialog.isDownloading) return

        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    updateDialog = it.updateDialog.copy(
                        isDownloading = true,
                        downloadedBytes = 0L,
                        totalBytes = 0L,
                        downloadedApkPath = null,
                        statusMessage = "正在从 GitHub 下载 ${info.apkFileName}...",
                        errorMessage = null
                    )
                )
            }

            appUpdater.downloadApk(
                downloadUrl = info.downloadUrl,
                proxyEnabled = dialog.proxyEnabled,
                proxyAddress = dialog.proxyAddress
            ) { downloaded, total ->
                _uiState.update {
                    it.copy(
                        updateDialog = it.updateDialog.copy(
                            downloadedBytes = downloaded,
                            totalBytes = total
                        )
                    )
                }
            }.onSuccess { file ->
                _uiState.update {
                    it.copy(
                        updateDialog = it.updateDialog.copy(
                            isDownloading = false,
                            downloadedApkPath = file.absolutePath,
                            statusMessage = "下载完成，正在调起系统安装器...",
                            errorMessage = null
                        )
                    )
                }
                appUpdater.installApk(file).onFailure { installErr ->
                    _uiState.update {
                        it.copy(
                            updateDialog = it.updateDialog.copy(
                                errorMessage = "调起安装器失败: ${installErr.message}"
                            )
                        )
                    }
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        updateDialog = it.updateDialog.copy(
                            isDownloading = false,
                            statusMessage = null,
                            errorMessage = err.message ?: "下载更新失败"
                        )
                    )
                }
            }
        }
    }

    fun installDownloadedApk() {
        val path = _uiState.value.updateDialog.downloadedApkPath ?: return
        val file = File(path)
        if (!file.exists()) {
            _uiState.update {
                it.copy(
                    updateDialog = it.updateDialog.copy(
                        downloadedApkPath = null,
                        errorMessage = "安装包缓存已失效，请重新下载"
                    )
                )
            }
            return
        }
        appUpdater.installApk(file).onFailure { err ->
            _uiState.update {
                it.copy(
                    updateDialog = it.updateDialog.copy(
                        errorMessage = "调起安装器失败: ${err.message}"
                    )
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
