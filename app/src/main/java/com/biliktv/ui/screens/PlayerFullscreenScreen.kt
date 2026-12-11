package com.biliktv.ui.screens

import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.ui.theme.rememberIsPhoneLandscape
import com.biliktv.ui.theme.rememberIsPhonePortrait
import com.biliktv.util.SongTitleParser
import kotlinx.coroutines.delay

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerFullscreenScreen(
    exoPlayer: ExoPlayer,
    uiState: KtvUiState,
    isPlaying: Boolean,
    isBuffering: Boolean,
    positionMs: Long,
    durationMs: Long,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onReplay: () -> Unit,
    onNextSong: () -> Unit,
    onPreviousSong: () -> Unit,
    onCycleLoopMode: () -> Unit,
    onSwitchQuality: (Int) -> Unit,
    onBackToHall: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onMoveQueueNext: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onRetry: () -> Unit,
    onRandomSong: () -> Unit
) {
    if (rememberIsPhonePortrait()) {
        PhonePlayerContent(
            exoPlayer = exoPlayer,
            uiState = uiState,
            isPlaying = isPlaying,
            isBuffering = isBuffering,
            positionMs = positionMs,
            durationMs = durationMs,
            onTogglePlayPause = onTogglePlayPause,
            onSeekTo = onSeekTo,
            onSeekBy = onSeekBy,
            onReplay = onReplay,
            onNextSong = onNextSong,
            onPreviousSong = onPreviousSong,
            onCycleLoopMode = onCycleLoopMode,
            onSwitchQuality = onSwitchQuality,
            onBackToHall = onBackToHall,
            onPlayQueueIndex = onPlayQueueIndex,
            onMoveQueueNext = onMoveQueueNext,
            onRemoveFromQueue = onRemoveFromQueue,
            onRetry = onRetry,
            onRandomSong = onRandomSong
        )
        return
    }

    val isPhoneLandscape = rememberIsPhoneLandscape()
    var hudVisible by remember { mutableStateOf(true) }
    var showQueueDrawer by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var lastInteractionTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var seekFlashText by remember { mutableStateOf<String?>(null) }
    var backHandledOnDown by remember { mutableStateOf(false) }

    val rootFocusRequester = remember { FocusRequester() }
    val playPauseFocusRequester = remember { FocusRequester() }
    val errorRetryFocusRequester = remember { FocusRequester() }
    val queueFinishedBackFocusRequester = remember { FocusRequester() }
    val hasPlaybackError = !uiState.playbackError.isNullOrBlank()
    val hasCenterOverlay = hasPlaybackError || uiState.queueFinished

    fun touchHud() {
        lastInteractionTime = System.currentTimeMillis()
        hudVisible = true
    }

    // Auto-hide HUD after 5 seconds of inactivity
    LaunchedEffect(hudVisible, lastInteractionTime, showQueueDrawer, showQualityDialog, isPlaying) {
        if (hudVisible && !showQueueDrawer && !showQualityDialog && isPlaying) {
            delay(5000L)
            if (System.currentTimeMillis() - lastInteractionTime >= 4800L) {
                hudVisible = false
            }
        }
    }

    // Focus overlay / Play-Pause / root container according to active layer
    LaunchedEffect(
        hudVisible,
        showQueueDrawer,
        showQualityDialog,
        hasPlaybackError,
        uiState.queueFinished
    ) {
        withFrameNanos { }
        if (!showQueueDrawer && !showQualityDialog) {
            when {
                hasPlaybackError -> runCatching { errorRetryFocusRequester.requestFocus() }
                uiState.queueFinished -> runCatching { queueFinishedBackFocusRequester.requestFocus() }
                !hudVisible -> runCatching { rootFocusRequester.requestFocus() }
                else -> runCatching { playPauseFocusRequester.requestFocus() }
            }
        }
    }

    // Handle system back gesture (phones/tablets) consistently with remote KEYCODE_BACK
    BackHandler(enabled = showQualityDialog || showQueueDrawer || hudVisible) {
        when {
            showQualityDialog -> showQualityDialog = false
            showQueueDrawer -> showQueueDrawer = false
            hudVisible -> hudVisible = false
        }
    }

    // Auto-clear seek flash text
    LaunchedEffect(seekFlashText) {
        if (seekFlashText != null) {
            delay(1200L)
            seekFlashText = null
        }
    }

    val currentQualityLabel = remember(uiState.availableQualities, uiState.selectedQn) {
        uiState.availableQualities.firstOrNull { it.qn == uiState.selectedQn }?.label ?: "高清"
    }
    val rootCapturesFocus = !hudVisible && !showQueueDrawer && !showQualityDialog && !hasCenterOverlay

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            // Keep FocusTargetNode attached at root so canFocus=false only disables the root Box
            // instead of cascading down to HUD buttons, overlays, queue drawer, and quality dialog.
            .focusProperties { canFocus = rootCapturesFocus }
            .focusable()
            .pointerInput(Unit) {
                detectTapGestures {
                    if (showQueueDrawer) {
                        showQueueDrawer = false
                    } else if (showQualityDialog) {
                        showQualityDialog = false
                    } else if (hudVisible) {
                        hudVisible = false
                    } else {
                        touchHud()
                    }
                }
            }
            .onPreviewKeyEvent { keyEvent ->
                val native = keyEvent.nativeKeyEvent
                if (native.action == KeyEvent.ACTION_UP &&
                    (native.keyCode == KeyEvent.KEYCODE_BACK || native.keyCode == KeyEvent.KEYCODE_ESCAPE) &&
                    backHandledOnDown
                ) {
                    backHandledOnDown = false
                    return@onPreviewKeyEvent true
                }
                if (native.action != KeyEvent.ACTION_DOWN) return@onPreviewKeyEvent false

                when (native.keyCode) {
                    KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE -> {
                        backHandledOnDown = true
                        when {
                            showQualityDialog -> showQualityDialog = false
                            showQueueDrawer -> showQueueDrawer = false
                            hudVisible -> hudVisible = false
                            else -> onBackToHall()
                        }
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_SPACE -> {
                        onTogglePlayPause()
                        touchHud()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_NEXT -> {
                        onNextSong()
                        touchHud()
                        true
                    }

                    KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                        onPreviousSong()
                        touchHud()
                        true
                    }

                    KeyEvent.KEYCODE_MENU -> {
                        touchHud()
                        true
                    }

                    KeyEvent.KEYCODE_DPAD_LEFT -> {
                        if (rootCapturesFocus) {
                            onSeekBy(-10_000L)
                            seekFlashText = "快退 10 秒"
                            true
                        } else {
                            lastInteractionTime = System.currentTimeMillis()
                            false
                        }
                    }

                    KeyEvent.KEYCODE_DPAD_RIGHT -> {
                        if (rootCapturesFocus) {
                            onSeekBy(10_000L)
                            seekFlashText = "快进 10 秒"
                            true
                        } else {
                            lastInteractionTime = System.currentTimeMillis()
                            false
                        }
                    }

                    KeyEvent.KEYCODE_DPAD_UP,
                    KeyEvent.KEYCODE_DPAD_DOWN,
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER -> {
                        if (rootCapturesFocus) {
                            touchHud()
                            true
                        } else {
                            lastInteractionTime = System.currentTimeMillis()
                            false
                        }
                    }

                    else -> false
                }
            }
    ) {
        // 1. Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    keepScreenOn = true
                    isFocusable = false
                    isFocusableInTouchMode = false
                    descendantFocusability = ViewGroup.FOCUS_BLOCK_DESCENDANTS
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Classic Top KTV Marquee Bar (hidden while queue drawer or quality picker is open)
        val showTopBar = !showQueueDrawer &&
            !showQualityDialog &&
            (hudVisible || !uiState.bannerNotification.isNullOrBlank())
        AnimatedVisibility(
            visible = showTopBar,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xEB05070C),
                            0.55f to Color(0xA605070C),
                            1.0f to Color.Transparent
                        )
                    )
                    .then(
                        if (isPhoneLandscape) {
                            Modifier.windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(
                        start = if (isPhoneLandscape) 14.dp else 32.dp,
                        end = if (isPhoneLandscape) 14.dp else 32.dp,
                        top = if (isPhoneLandscape) 8.dp else 20.dp,
                        bottom = if (isPhoneLandscape) 14.dp else 36.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xC8080A10))
                        .border(0.5.dp, Color(0x28FFFFFF), RoundedCornerShape(50))
                        .padding(
                            start = 8.dp,
                            end = if (isPhoneLandscape) 12.dp else 16.dp,
                            top = if (isPhoneLandscape) 4.dp else 6.dp,
                            bottom = if (isPhoneLandscape) 4.dp else 6.dp
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(KtvColors.Gold)
                            .padding(
                                horizontal = if (isPhoneLandscape) 8.dp else 10.dp,
                                vertical = if (isPhoneLandscape) 2.dp else 4.dp
                            )
                    ) {
                        Text(
                            text = "正在演唱",
                            color = KtvColors.BgDeep,
                            fontSize = if (isPhoneLandscape) 10.sp else 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(if (isPhoneLandscape) 8.dp else 10.dp))
                    Text(
                        text = uiState.bannerNotification
                            ?: "《${uiState.currentEntry?.effectiveTitle.orEmpty()}》",
                        color = KtvColors.TextPrimary,
                        fontSize = if (isPhoneLandscape) 13.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(if (isPhoneLandscape) 10.dp else 20.dp))

                Row(
                    modifier = Modifier
                        .widthIn(max = if (isPhoneLandscape) 220.dp else 420.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xD9080A10))
                        .border(0.5.dp, Color(0x28FFFFFF), RoundedCornerShape(50))
                        .padding(
                            horizontal = if (isPhoneLandscape) 10.dp else 14.dp,
                            vertical = if (isPhoneLandscape) 5.dp else 8.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "下一首：",
                        color = KtvColors.GoldSoft,
                        fontSize = if (isPhoneLandscape) 11.sp else 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = uiState.nextEntry?.effectiveTitle ?: "已到最后一首，快去点歌台加歌",
                        color = KtvColors.TextPrimary,
                        fontSize = if (isPhoneLandscape) 11.sp else 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. Loading / Resolving / Seek Flash Center Feedback
        if (uiState.isResolvingPlayback || isBuffering) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xCC0E0E10))
                    .padding(horizontal = 28.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = KtvColors.Gold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (uiState.isResolvingPlayback) "正在解析 B站高清视频流..." else "缓冲中...",
                    color = KtvColors.TextPrimary,
                    fontSize = 15.sp
                )
            }
        }

        if (!seekFlashText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC0E0E10))
                    .border(1.dp, KtvColors.Gold, RoundedCornerShape(50))
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(
                    text = seekFlashText.orEmpty(),
                    color = KtvColors.Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 4. Playback Error Overlay
        if (!uiState.playbackError.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .then(
                        if (isPhoneLandscape) {
                            Modifier
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(14.dp)
                                .widthIn(max = 460.dp)
                        } else {
                            Modifier
                        }
                    )
                    .focusProperties { canFocus = !showQueueDrawer && !showQualityDialog }
                    .clip(RoundedCornerShape(20.dp))
                    .background(KtvColors.Surface)
                    .border(1.5.dp, KtvColors.Danger, RoundedCornerShape(20.dp))
                    .then(
                        if (isPhoneLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    )
                    .padding(if (isPhoneLandscape) 18.dp else 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "视频加载遇到问题",
                    color = KtvColors.Danger,
                    fontSize = if (isPhoneLandscape) 17.sp else 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    uiState.playbackError,
                    color = KtvColors.TextSecondary,
                    fontSize = if (isPhoneLandscape) 12.sp else 14.sp
                )
                Spacer(Modifier.height(if (isPhoneLandscape) 14.dp else 20.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        if (isPhoneLandscape) 8.dp else 12.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KtvFocusableSurface(
                        onClick = onRetry,
                        modifier = Modifier.focusRequester(errorRetryFocusRequester),
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 18.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 10.dp
                        )
                    ) {
                        Text("重试播放", color = KtvColors.Gold, fontWeight = FontWeight.Bold)
                    }
                    KtvFocusableSurface(
                        onClick = onNextSong,
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 18.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 10.dp
                        )
                    ) {
                        Text("切下一首", color = KtvColors.GoldSoft, fontWeight = FontWeight.Bold)
                    }
                    KtvFocusableSurface(
                        onClick = onBackToHall,
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 18.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 10.dp
                        )
                    ) {
                        Text("返回点歌台", color = KtvColors.TextPrimary)
                    }
                }
            }
        }

        // 5. Queue Finished Overlay
        if (uiState.queueFinished) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .then(
                        if (isPhoneLandscape) {
                            Modifier
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(14.dp)
                                .widthIn(max = 500.dp)
                        } else {
                            Modifier
                        }
                    )
                    .focusProperties { canFocus = !showQueueDrawer && !showQualityDialog }
                    .clip(RoundedCornerShape(20.dp))
                    .background(KtvColors.Surface)
                    .border(1.5.dp, KtvColors.Gold, RoundedCornerShape(20.dp))
                    .then(
                        if (isPhoneLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    )
                    .padding(if (isPhoneLandscape) 18.dp else 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "本轮点歌已全部唱完！",
                    color = KtvColors.Gold,
                    fontSize = if (isPhoneLandscape) 18.sp else 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "你可以返回点歌台继续选歌，或随机来一首",
                    color = KtvColors.TextSecondary,
                    fontSize = if (isPhoneLandscape) 12.sp else 14.sp
                )
                Spacer(Modifier.height(if (isPhoneLandscape) 14.dp else 20.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                        if (isPhoneLandscape) 8.dp else 12.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KtvFocusableSurface(
                        onClick = onBackToHall,
                        modifier = Modifier.focusRequester(queueFinishedBackFocusRequester),
                        containerColor = KtvColors.GoldMuted,
                        unfocusedBorderColor = KtvColors.BorderHighlight,
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 20.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 11.dp
                        )
                    ) {
                        Text("返回点歌台", color = KtvColors.Gold, fontWeight = FontWeight.Bold)
                    }
                    KtvFocusableSurface(
                        onClick = onRandomSong,
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 20.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 11.dp
                        )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shuffle, null, tint = KtvColors.GoldSoft, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("随机续唱一首", color = KtvColors.TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                    KtvFocusableSurface(
                        onClick = onReplay,
                        contentPadding = PaddingValues(
                            horizontal = if (isPhoneLandscape) 14.dp else 20.dp,
                            vertical = if (isPhoneLandscape) 8.dp else 11.dp
                        )
                    ) {
                        Text("重唱本首", color = KtvColors.TextPrimary)
                    }
                }
            }
        }

        // 6. Bottom KTV Player OSD
        AnimatedVisibility(
            visible = hudVisible && !showQueueDrawer && !showQualityDialog,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .focusProperties { canFocus = hudVisible && !showQueueDrawer && !showQualityDialog }
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.36f to Color(0xC205070C),
                            1.0f to Color(0xF505070C)
                        )
                    )
                    .then(
                        if (isPhoneLandscape) {
                            Modifier.windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(
                        start = if (isPhoneLandscape) 14.dp else 32.dp,
                        end = if (isPhoneLandscape) 14.dp else 32.dp,
                        top = if (isPhoneLandscape) 16.dp else 34.dp,
                        bottom = if (isPhoneLandscape) 10.dp else 22.dp
                    )
            ) {
                val safeDuration = durationMs.coerceAtLeast(1L)
                val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = SongTitleParser.formatDuration((positionMs / 1000L).toInt()),
                        color = KtvColors.Gold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Spacer(Modifier.width(12.dp))
                    Slider(
                        value = progress,
                        onValueChange = { frac ->
                            touchHud()
                            onSeekTo((frac * safeDuration).toLong())
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = KtvColors.Gold,
                            activeTrackColor = KtvColors.Gold,
                            inactiveTrackColor = Color(0x33FFFFFF)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = SongTitleParser.formatDuration((durationMs / 1000L).toInt()),
                        color = KtvColors.TextSecondary,
                        fontSize = 13.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Spacer(Modifier.height(6.dp))

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .then(
                                if (isPhoneLandscape) {
                                    Modifier.horizontalScroll(rememberScrollState())
                                } else {
                                    Modifier
                                }
                            )
                            .widthIn(min = maxWidth),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(if (isPhoneLandscape) 6.dp else 10.dp)) {
                            PlayerHudButton(
                                icon = Icons.Rounded.SkipPrevious,
                                label = "上一首",
                                compact = isPhoneLandscape,
                                onClick = { touchHud(); onPreviousSong() }
                            )
                            PlayerHudButton(
                                icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                label = if (isPlaying) "暂停" else "播放",
                                compact = isPhoneLandscape,
                                modifier = Modifier.focusRequester(playPauseFocusRequester),
                                onClick = { touchHud(); onTogglePlayPause() }
                            )
                            PlayerHudButton(
                                icon = Icons.Rounded.Replay,
                                label = "重唱",
                                compact = isPhoneLandscape,
                                onClick = { touchHud(); onReplay() }
                            )
                            PlayerHudButton(
                                icon = Icons.Rounded.SkipNext,
                                label = "切歌",
                                compact = isPhoneLandscape,
                                highlight = true,
                                onClick = { touchHud(); onNextSong() }
                            )
                        }

                        if (isPhoneLandscape) {
                            Spacer(Modifier.width(12.dp))
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(if (isPhoneLandscape) 6.dp else 10.dp)) {
                            PlayerHudButton(
                                icon = Icons.Rounded.Repeat,
                                label = uiState.loopMode.label,
                                compact = isPhoneLandscape,
                                onClick = { touchHud(); onCycleLoopMode() }
                            )
                            if (uiState.availableQualities.isNotEmpty()) {
                                PlayerHudButton(
                                    icon = Icons.Rounded.HighQuality,
                                    label = currentQualityLabel,
                                    compact = isPhoneLandscape,
                                    onClick = {
                                        touchHud()
                                        showQualityDialog = true
                                    }
                                )
                            }
                            PlayerHudButton(
                                icon = Icons.AutoMirrored.Rounded.QueueMusic,
                                label = "已点 (${uiState.queue.size})",
                                compact = isPhoneLandscape,
                                onClick = {
                                    touchHud()
                                    showQueueDrawer = true
                                }
                            )
                            PlayerHudButton(
                                icon = Icons.Rounded.LibraryMusic,
                                label = "点歌台",
                                compact = isPhoneLandscape,
                                highlight = true,
                                onClick = onBackToHall
                            )
                        }
                    }
                }
            }
        }

        // 7. In-Player Right Queue Drawer
        AnimatedVisibility(
            visible = showQueueDrawer,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .pointerInput(Unit) {
                        detectTapGestures { showQueueDrawer = false }
                    }
            )
        }

        AnimatedVisibility(
            visible = showQueueDrawer,
            enter = slideInHorizontally { it } + fadeIn(),
            exit = slideOutHorizontally { it } + fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            val listState = rememberLazyListState()
            val closeButtonFocusRequester = remember { FocusRequester() }
            val targetRowFocusRequester = remember { FocusRequester() }
            val initialTargetIndex = if (uiState.currentQueueIndex in uiState.queue.indices) {
                uiState.currentQueueIndex
            } else {
                0
            }
            var pendingFocusQueueId by remember {
                mutableStateOf(uiState.queue.getOrNull(initialTargetIndex)?.queueId)
            }

            LaunchedEffect(showQueueDrawer, pendingFocusQueueId, uiState.queue.size) {
                if (!showQueueDrawer) return@LaunchedEffect
                if (uiState.queue.isEmpty()) {
                    withFrameNanos { }
                    runCatching { closeButtonFocusRequester.requestFocus() }
                    pendingFocusQueueId = null
                } else if (pendingFocusQueueId != null) {
                    val targetIdx = uiState.queue.indexOfFirst { it.queueId == pendingFocusQueueId }
                    if (targetIdx >= 0) {
                        listState.scrollToItem(targetIdx)
                    }
                    withFrameNanos { }
                    val focused = runCatching { targetRowFocusRequester.requestFocus() }.isSuccess
                    if (!focused) {
                        runCatching { closeButtonFocusRequester.requestFocus() }
                    }
                    pendingFocusQueueId = null
                }
            }

            Column(
                modifier = Modifier
                    .width(if (isPhoneLandscape) 330.dp else 440.dp)
                    .fillMaxHeight()
                    .background(Color(0xF70A0D14))
                    .border(0.5.dp, Color(0x2EFFFFFF))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .then(
                        if (isPhoneLandscape) {
                            Modifier.windowInsetsPadding(
                                WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(if (isPhoneLandscape) 14.dp else 22.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "已点歌单 (${uiState.queue.size})",
                        color = KtvColors.GoldSoft,
                        fontSize = if (isPhoneLandscape) 17.sp else 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    KtvFocusableSurface(
                        onClick = { showQueueDrawer = false },
                        shape = CircleShape,
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(8.dp),
                        modifier = Modifier.focusRequester(closeButtonFocusRequester)
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = KtvColors.TextPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (uiState.queue.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "当前已点歌单为空",
                            color = KtvColors.TextMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        itemsIndexed(uiState.queue, key = { _, e -> e.queueId }) { idx, entry ->
                            val isCurrent = idx == uiState.currentQueueIndex
                            val isPendingFocus = entry.queueId == pendingFocusQueueId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCurrent) KtvColors.SurfaceElevated else KtvColors.Surface)
                                    .border(
                                        width = if (isCurrent) 1.dp else 0.5.dp,
                                        color = if (isCurrent) KtvColors.BorderHighlight else KtvColors.Hairline,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isCurrent) "▶ ${entry.effectiveTitle}" else "${idx + 1}. ${entry.effectiveTitle}",
                                        color = if (isCurrent) KtvColors.GoldSoft else KtvColors.TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = entry.song.artist,
                                        color = KtvColors.TextSecondary,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(6.dp))
                                KtvFocusableSurface(
                                    onClick = {
                                        onPlayQueueIndex(idx)
                                        showQueueDrawer = false
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(8.dp),
                                    modifier = if (isPendingFocus) {
                                        Modifier.focusRequester(targetRowFocusRequester)
                                    } else {
                                        Modifier
                                    }
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, null, tint = KtvColors.Gold, modifier = Modifier.size(16.dp))
                                }
                                if (!isCurrent) {
                                    Spacer(Modifier.width(4.dp))
                                    KtvFocusableSurface(
                                        onClick = { onMoveQueueNext(entry.queueId) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.ArrowUpward, null, tint = KtvColors.GoldSoft, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(Modifier.width(4.dp))
                                KtvFocusableSurface(
                                    onClick = {
                                        pendingFocusQueueId = uiState.queue.getOrNull(idx + 1)?.queueId
                                            ?: uiState.queue.getOrNull(idx - 1)?.queueId
                                        onRemoveFromQueue(entry.queueId)
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    focusBorderColor = KtvColors.Danger,
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, null, tint = KtvColors.Danger, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. Quality Picker Overlay
        if (showQualityDialog) {
            val selectedQualityFocusRequester = remember { FocusRequester() }
            val focusTargetQn = remember(uiState.availableQualities, uiState.selectedQn) {
                uiState.availableQualities.firstOrNull { it.qn == uiState.selectedQn }?.qn
                    ?: uiState.availableQualities.firstOrNull()?.qn
            }
            LaunchedEffect(Unit) {
                withFrameNanos { }
                runCatching { selectedQualityFocusRequester.requestFocus() }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .pointerInput(Unit) {
                        detectTapGestures { showQualityDialog = false }
                    }
                    .then(
                        if (isPhoneLandscape) {
                            Modifier
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(14.dp)
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 340.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(KtvColors.BgStage)
                        .border(1.5.dp, KtvColors.Gold, RoundedCornerShape(18.dp))
                        .pointerInput(Unit) { detectTapGestures { } }
                        .verticalScroll(rememberScrollState())
                        .padding(if (isPhoneLandscape) 14.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("选择清晰度", color = KtvColors.Gold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    uiState.availableQualities.forEach { q ->
                        val selected = q.qn == uiState.selectedQn
                        KtvFocusableSurface(
                            onClick = {
                                showQualityDialog = false
                                if (!selected) onSwitchQuality(q.qn)
                            },
                            selected = selected,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (q.qn == focusTargetQn) {
                                        Modifier.focusRequester(selectedQualityFocusRequester)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = q.label,
                                    color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (selected) {
                                    Text("当前", color = KtvColors.Gold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    KtvFocusableSurface(
                        onClick = { showQualityDialog = false },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("取消", color = KtvColors.TextSecondary, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHudButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        containerColor = if (highlight) Color(0xEB231E13) else Color(0xEB121620),
        focusedContainerColor = if (highlight) Color(0xF5302718) else Color(0xF5212736),
        unfocusedBorderColor = if (highlight) KtvColors.BorderHighlight else Color(0x38FFFFFF),
        contentPadding = if (compact) {
            PaddingValues(horizontal = 9.dp, vertical = 7.dp)
        } else {
            PaddingValues(horizontal = 12.dp, vertical = 9.dp)
        },
        modifier = modifier
    ) { isFocused ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isFocused || highlight) KtvColors.GoldSoft else KtvColors.TextPrimary,
                modifier = Modifier.size(if (compact) 15.dp else 18.dp)
            )
            Spacer(Modifier.width(if (compact) 4.dp else 6.dp))
            Text(
                text = label,
                color = if (isFocused || highlight) KtvColors.GoldSoft else KtvColors.TextPrimary,
                fontSize = if (compact) 11.sp else 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
