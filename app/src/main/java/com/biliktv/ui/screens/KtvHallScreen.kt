package com.biliktv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import com.biliktv.ui.theme.isTvDevice
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.biliktv.R
import com.biliktv.util.PlaylistShareCodec
import com.biliktv.util.QrCodeGenerator
import com.biliktv.data.model.KtvSongItem
import com.biliktv.data.model.QueueEntry
import com.biliktv.data.model.VideoPart
import com.biliktv.ui.HallSection
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.MultiPartDialogState
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.ui.theme.KtvImageStageBackdrop
import com.biliktv.ui.theme.WindowBreakpoint
import com.biliktv.ui.theme.rememberIsPhoneLandscape
import com.biliktv.ui.theme.rememberIsPhonePortrait
import com.biliktv.ui.theme.rememberWindowBreakpoint
import com.biliktv.util.SongTitleParser

@Composable
fun KtvHallScreen(
    uiState: KtvUiState,
    isPlaying: Boolean,
    onSelectSection: (HallSection) -> Unit,
    onSwitchFolder: () -> Unit,
    onReloadFolder: () -> Unit,
    onAppendPinyin: (Char) -> Unit,
    onBackspacePinyin: () -> Unit,
    onClearPinyin: () -> Unit,
    onSelectArtist: (String?) -> Unit,
    onSongClick: (KtvSongItem, Boolean) -> Unit,
    onAddToQueue: (KtvSongItem, VideoPart?) -> Unit,
    onInsertNext: (KtvSongItem, VideoPart?) -> Unit,
    onPlayNow: (KtvSongItem, VideoPart?) -> Unit,
    onQueueAllParts: (KtvSongItem, List<VideoPart>, Boolean) -> Unit,
    onDismissMultiPart: () -> Unit,
    onPlayAllFiltered: (List<KtvSongItem>) -> Unit,
    onRandomSong: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onMoveQueueNext: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onClearQueue: () -> Unit,
    onCycleLoopMode: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onReplay: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    var clickPlaysImmediately by remember { mutableStateOf(false) }
    var showShareDialog by remember { mutableStateOf(false) }
    var actionMenuSong by remember { mutableStateOf<KtvSongItem?>(null) }

    val isPhonePortrait = rememberIsPhonePortrait()
    val isPhoneLandscape = rememberIsPhoneLandscape()
    val breakpoint = rememberWindowBreakpoint()
    val isCompact = breakpoint == WindowBreakpoint.COMPACT
    val isMedium = breakpoint == WindowBreakpoint.MEDIUM
    val isTv = LocalContext.current.isTvDevice()
    // Leave a generous title-safe margin on televisions; overscan can otherwise clip controls.
    val outerHPad = if (isTv) 44.dp else if (isCompact) 12.dp else if (isMedium) 16.dp else 24.dp
    val outerVPad = if (isTv) 26.dp else if (isCompact) 10.dp else if (isMedium) 12.dp else 16.dp
    val allSongsColumns = if (isTv) 3 else if (isCompact) 2 else if (isMedium) 2 else 3
    val pinyinRailWidth = if (isTv) 316.dp else if (isCompact) 218.dp else if (isMedium) 240.dp else 300.dp

    val queuedBvidCounts = remember(uiState.queue) {
        uiState.queue.groupingBy { it.song.bvid }.eachCount()
    }

    val artistGroups = remember(uiState.songs) {
        uiState.songs
            .groupingBy { it.artist }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    val filteredSongs = remember(
        uiState.songs,
        uiState.hallSection,
        uiState.pinyinQuery,
        uiState.selectedArtist
    ) {
        when (uiState.hallSection) {
            HallSection.ALL_SONGS -> uiState.songs
            HallSection.PINYIN_SEARCH -> {
                val q = uiState.pinyinQuery.trim()
                if (q.isEmpty()) uiState.songs
                else {
                    val lower = q.lowercase()
                    uiState.songs.filter { song ->
                        song.pinyinInitials.contains(q, ignoreCase = true) ||
                            song.searchKey.contains(lower)
                    }
                }
            }
            HallSection.ARTIST_FILTER -> {
                val artist = uiState.selectedArtist
                if (artist.isNullOrBlank()) uiState.songs
                else uiState.songs.filter { it.artist == artist }
            }
            HallSection.QUEUE_LIST -> uiState.songs
        }
    }

    if (isPhonePortrait) {
        PhoneKtvHallContent(
            uiState = uiState,
            isPlaying = isPlaying,
            clickPlaysImmediately = clickPlaysImmediately,
            filteredSongs = filteredSongs,
            artistGroups = artistGroups,
            queuedBvidCounts = queuedBvidCounts,
            onToggleClickMode = { clickPlaysImmediately = !clickPlaysImmediately },
            onSelectSection = onSelectSection,
            onSwitchFolder = onSwitchFolder,
            onReloadFolder = onReloadFolder,
            onAppendPinyin = onAppendPinyin,
            onBackspacePinyin = onBackspacePinyin,
            onClearPinyin = onClearPinyin,
            onSelectArtist = onSelectArtist,
            onSongClick = { song ->
                if (clickPlaysImmediately && song.pageCount <= 1) {
                    onPlayNow(song, null)
                } else {
                    onSongClick(song, true)
                }
            },
            onSongMoreClick = { song -> actionMenuSong = song },
            onPlayAllFiltered = { onPlayAllFiltered(filteredSongs) },
            onRandomSong = onRandomSong,
            onPlayQueueIndex = onPlayQueueIndex,
            onMoveQueueNext = onMoveQueueNext,
            onRemoveFromQueue = onRemoveFromQueue,
            onClearQueue = onClearQueue,
            onCycleLoopMode = onCycleLoopMode,
            onTogglePlayPause = onTogglePlayPause,
            onNextSong = onNextSong,
            onOpenFullscreen = onOpenFullscreen,
            onOpenShare = { showShareDialog = true },
            onOpenUpdate = onOpenUpdate
        )
    } else if (isPhoneLandscape) {
        PhoneLandscapeKtvHallContent(
            uiState = uiState,
            isPlaying = isPlaying,
            clickPlaysImmediately = clickPlaysImmediately,
            filteredSongs = filteredSongs,
            artistGroups = artistGroups,
            queuedBvidCounts = queuedBvidCounts,
            onToggleClickMode = { clickPlaysImmediately = !clickPlaysImmediately },
            onSelectSection = onSelectSection,
            onSwitchFolder = onSwitchFolder,
            onReloadFolder = onReloadFolder,
            onAppendPinyin = onAppendPinyin,
            onBackspacePinyin = onBackspacePinyin,
            onClearPinyin = onClearPinyin,
            onSelectArtist = onSelectArtist,
            onSongClick = { song ->
                if (clickPlaysImmediately && song.pageCount <= 1) {
                    onPlayNow(song, null)
                } else {
                    onSongClick(song, true)
                }
            },
            onSongMoreClick = { song -> actionMenuSong = song },
            onPlayAllFiltered = { onPlayAllFiltered(filteredSongs) },
            onRandomSong = onRandomSong,
            onPlayQueueIndex = onPlayQueueIndex,
            onMoveQueueNext = onMoveQueueNext,
            onRemoveFromQueue = onRemoveFromQueue,
            onClearQueue = onClearQueue,
            onCycleLoopMode = onCycleLoopMode,
            onTogglePlayPause = onTogglePlayPause,
            onReplay = onReplay,
            onNextSong = onNextSong,
            onOpenFullscreen = onOpenFullscreen,
            onOpenShare = { showShareDialog = true },
            onOpenUpdate = onOpenUpdate
        )
    } else {
        KtvImageStageBackdrop(backgroundResId = R.drawable.bg_anime_ktv_stage) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenW = maxWidth
            val pinyinColumns = when {
                isCompact -> 1
                isMedium -> 2
                isTv -> if (screenW >= 1220.dp) 3 else 2
                else -> 2
            }
            val artistColumns = when {
                isCompact -> 1
                isMedium -> 2
                isTv -> if (screenW >= 1060.dp) 3 else 2
                else -> 2
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = outerHPad, vertical = outerVPad)
            ) {
                // 1. Classic KTV Top Status Bar
                HallTopBar(
                    uiState = uiState,
                    compact = isCompact,
                    clickPlaysImmediately = clickPlaysImmediately,
                    onToggleClickMode = { clickPlaysImmediately = !clickPlaysImmediately },
                    onSwitchFolder = onSwitchFolder,
                    onOpenQueue = { onSelectSection(HallSection.QUEUE_LIST) },
                    onOpenFullscreen = onOpenFullscreen,
                    onOpenUpdate = onOpenUpdate,
                    onSharePlaylist = { showShareDialog = true }
                )

                Spacer(Modifier.height(if (isTv) 18.dp else 14.dp))

                // 2. Main Area: Left KTV Navigation Rail + Right Song Stage
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    HallLeftRail(
                        uiState = uiState,
                        compact = isCompact,
                        onSelectSection = onSelectSection,
                        onRandomSong = onRandomSong,
                        onPlayAllFiltered = { onPlayAllFiltered(filteredSongs) },
                        onReloadFolder = onReloadFolder,
                        onSharePlaylist = { showShareDialog = true }
                    )

                    Spacer(Modifier.width(if (isCompact) 10.dp else 16.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(if (isTv) 20.dp else 14.dp))
                            .background(Color(0x5C080B12))
                            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(if (isTv) 20.dp else 14.dp))
                            .padding(if (isTv) 22.dp else 16.dp)
                    ) {
                        when {
                            uiState.songs.isEmpty() && uiState.isLoadingSongs -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = KtvColors.Gold)
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = "正在加载收藏夹曲库...",
                                        color = KtvColors.TextSecondary,
                                        fontSize = 16.sp
                                    )
                                }
                            }

                            uiState.songs.isEmpty() && !uiState.songsError.isNullOrBlank() -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(uiState.songsError, color = KtvColors.Danger, fontSize = 17.sp)
                                    Spacer(Modifier.height(14.dp))
                                    KtvFocusableSurface(
                                        onClick = onReloadFolder,
                                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                                    ) {
                                        Text("重新加载", color = KtvColors.Gold, fontSize = 15.sp)
                                    }
                                }
                            }

                            uiState.hallSection == HallSection.QUEUE_LIST -> {
                                QueueManagerView(
                                    uiState = uiState,
                                    onPlayQueueIndex = onPlayQueueIndex,
                                    onMoveQueueNext = onMoveQueueNext,
                                    onRemoveFromQueue = onRemoveFromQueue,
                                    onClearQueue = onClearQueue,
                                    onCycleLoopMode = onCycleLoopMode
                                )
                            }

                            uiState.hallSection == HallSection.PINYIN_SEARCH -> {
                                PinyinSearchView(
                                    query = uiState.pinyinQuery,
                                    songs = filteredSongs,
                                    railWidth = pinyinRailWidth,
                                    songColumns = pinyinColumns,
                                    queuedBvidCounts = queuedBvidCounts,
                                    clickPlaysImmediately = clickPlaysImmediately,
                                    onAppendChar = onAppendPinyin,
                                    onBackspace = onBackspacePinyin,
                                    onClear = onClearPinyin,
                                    onSongClick = { song ->
                                        if (clickPlaysImmediately && song.pageCount <= 1) {
                                            onPlayNow(song, null)
                                        } else {
                                            onSongClick(song, true)
                                        }
                                    },
                                    onSongLongClick = { song -> actionMenuSong = song }
                                )
                            }

                            uiState.hallSection == HallSection.ARTIST_FILTER -> {
                                ArtistFilterView(
                                    artists = artistGroups,
                                    selectedArtist = uiState.selectedArtist,
                                    songs = filteredSongs,
                                    songColumns = artistColumns,
                                    queuedBvidCounts = queuedBvidCounts,
                                    clickPlaysImmediately = clickPlaysImmediately,
                                    onSelectArtist = onSelectArtist,
                                    onSongClick = { song ->
                                        if (clickPlaysImmediately && song.pageCount <= 1) {
                                            onPlayNow(song, null)
                                        } else {
                                            onSongClick(song, true)
                                        }
                                    },
                                    onSongLongClick = { song -> actionMenuSong = song }
                                )
                            }

                            else -> {
                                SongGridView(
                                    headerTitle = if (isCompact) "" else "全部金曲 · ${filteredSongs.size} 首",
                                    headerHint = if (isCompact) "" else if (clickPlaysImmediately) "点击立即开唱 · 长按更多操作" else "点击加入歌单 · 长按更多操作",
                                    songs = filteredSongs,
                                    columns = allSongsColumns,
                                    queuedBvidCounts = queuedBvidCounts,
                                    onSongClick = { song ->
                                        if (clickPlaysImmediately && song.pageCount <= 1) {
                                            onPlayNow(song, null)
                                        } else {
                                            onSongClick(song, true)
                                        }
                                    },
                                    onSongLongClick = { song -> actionMenuSong = song }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // 3. Bottom Classic KTV Control Dock
                HallBottomControlDock(
                    uiState = uiState,
                    isPlaying = isPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onReplay = onReplay,
                    onNextSong = onNextSong,
                    onOpenFullscreen = onOpenFullscreen
                )
            }

            // KTV Toast Notification (bottom-center above dock so it never covers section headers)
            AnimatedVisibility(
                visible = !uiState.toastMessage.isNullOrBlank(),
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isCompact) 74.dp else 88.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xF2141822))
                        .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(KtvColors.Gold)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = uiState.toastMessage.orEmpty(),
                        color = KtvColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
    }

    // Multi-part video picker dialog
    val multiPart = uiState.multiPartDialog
    if (multiPart != null) {
        MultiPartPickerDialog(
            state = multiPart,
            onDismiss = onDismissMultiPart,
            onAddPart = { part -> onAddToQueue(multiPart.song, part) },
            onPlayPartNow = { part -> onPlayNow(multiPart.song, part) },
            onQueueAll = { startNow ->
                onQueueAllParts(multiPart.song, multiPart.parts, startNow)
            }
        )
    }

    if (showShareDialog) {
        SharePlaylistDialog(
            defaultTitle = uiState.currentFolder?.title ?: "BiliKTV 歌单",
            songs = uiState.songs,
            onDismiss = { showShareDialog = false }
        )
    }

    // Song quick action dialog (on long-press)
    val menuSong = actionMenuSong
    if (menuSong != null) {
        SongActionDialog(
            song = menuSong,
            onDismiss = { actionMenuSong = null },
            onAddToQueue = {
                actionMenuSong = null
                if (menuSong.pageCount > 1) onSongClick(menuSong, true)
                else onAddToQueue(menuSong, null)
            },
            onInsertNext = {
                actionMenuSong = null
                if (menuSong.pageCount > 1) onSongClick(menuSong, true)
                else onInsertNext(menuSong, null)
            },
            onPlayNow = {
                actionMenuSong = null
                if (menuSong.pageCount > 1) onSongClick(menuSong, true)
                else onPlayNow(menuSong, null)
            }
        )
    }
}

@Composable
private fun HallTopBar(
    uiState: KtvUiState,
    compact: Boolean,
    clickPlaysImmediately: Boolean,
    onToggleClickMode: () -> Unit,
    onSwitchFolder: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenUpdate: () -> Unit,
    onSharePlaylist: () -> Unit
) {
    if (compact) {
        // 手机竖屏：顶部栏拆成两行，避免横向溢出
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiliTvMascotIcon(size = 30.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "BiliKTV",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = KtvColors.GoldSoft
                    )
                    if (uiState.isLoadingSongs) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "载入 ${uiState.songs.size}/${uiState.totalExpectedSongs.coerceAtLeast(uiState.songs.size)}",
                            color = KtvColors.GoldSoft,
                            fontSize = 11.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val currentEntry = uiState.currentEntry
                    if (currentEntry != null) {
                        KtvFocusableSurface(
                            onClick = onOpenFullscreen,
                            shape = RoundedCornerShape(10.dp),
                            containerColor = KtvColors.GoldMuted,
                            unfocusedBorderColor = KtvColors.BorderHighlight,
                            focusBorderColor = KtvColors.Gold,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tv,
                                contentDescription = "回到MV",
                                tint = KtvColors.Gold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                    }

                    KtvFocusableSurface(
                        onClick = onSharePlaylist,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "分享歌单",
                                tint = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("分享", color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary, fontSize = 11.sp)
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    KtvFocusableSurface(
                        onClick = onOpenUpdate,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("更新", color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KtvFocusableSurface(
                    onClick = onSwitchFolder,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) { isFocused ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = uiState.currentFolder?.title ?: "切换收藏夹",
                            color = KtvColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                KtvFocusableSurface(
                    onClick = onToggleClickMode,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) { isFocused ->
                    Text(
                        text = if (clickPlaysImmediately) "点击即唱" else "加入歌单",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                KtvFocusableSurface(
                    onClick = onOpenQueue,
                    shape = RoundedCornerShape(10.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = KtvColors.GoldSoft,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "已点 ${uiState.queue.size}",
                            color = KtvColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BiliTvMascotIcon(size = 40.dp)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "BiliKTV",
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KtvColors.TextPrimary
            )

            Spacer(Modifier.width(14.dp))

            KtvFocusableSurface(
                onClick = onSwitchFolder,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) { isFocused ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = uiState.currentFolder?.title ?: "切换收藏夹",
                        color = KtvColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "切换",
                        color = KtvColors.Gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (uiState.isLoadingSongs) {
                Spacer(Modifier.width(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KtvColors.GoldMuted)
                        .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = KtvColors.Gold
                    )
                    Spacer(Modifier.width(6.dp))
                    val total = uiState.totalExpectedSongs.coerceAtLeast(uiState.songs.size)
                    Text(
                        text = "载入 ${uiState.songs.size}/$total",
                        color = KtvColors.GoldSoft,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            KtvFocusableSurface(
                onClick = onToggleClickMode,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) { isFocused ->
                Text(
                    text = if (clickPlaysImmediately) "点歌方式：点击即唱" else "点歌方式：加入歌单",
                    color = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            val currentEntry = uiState.currentEntry
            if (currentEntry != null) {
                Spacer(Modifier.width(10.dp))
                KtvFocusableSurface(
                    onClick = onOpenFullscreen,
                    shape = RoundedCornerShape(10.dp),
                    containerColor = Color(0xFF211C12),
                    focusedContainerColor = Color(0xFF2E2618),
                    unfocusedBorderColor = KtvColors.BorderHighlight,
                    focusBorderColor = KtvColors.Gold,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tv,
                            contentDescription = null,
                            tint = KtvColors.Gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "回到MV：${currentEntry.effectiveTitle}",
                            color = KtvColors.GoldSoft,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.width(168.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))

            KtvFocusableSurface(
                onClick = onOpenUpdate,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) { isFocused ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "检查更新",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HallLeftRail(
    uiState: KtvUiState,
    compact: Boolean,
    onSelectSection: (HallSection) -> Unit,
    onRandomSong: () -> Unit,
    onPlayAllFiltered: () -> Unit,
    onReloadFolder: () -> Unit,
    onSharePlaylist: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(if (compact) 58.dp else 204.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xBA090C14))
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(16.dp))
            .padding(if (compact) 6.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp),
        horizontalAlignment = if (compact) Alignment.CenterHorizontally else Alignment.Start
    ) {
        RailNavItem(
            icon = Icons.Rounded.LibraryMusic,
            label = "全部金曲",
            badge = "${uiState.songs.size}",
            compact = compact,
            selected = uiState.hallSection == HallSection.ALL_SONGS,
            onClick = { onSelectSection(HallSection.ALL_SONGS) }
        )
        RailNavItem(
            icon = Icons.Rounded.Dialpad,
            label = "拼音点歌",
            badge = if (uiState.pinyinQuery.isNotEmpty()) uiState.pinyinQuery else null,
            compact = compact,
            selected = uiState.hallSection == HallSection.PINYIN_SEARCH,
            onClick = { onSelectSection(HallSection.PINYIN_SEARCH) }
        )
        RailNavItem(
            icon = Icons.Rounded.PersonSearch,
            label = "歌星 / UP主",
            compact = compact,
            selected = uiState.hallSection == HallSection.ARTIST_FILTER,
            onClick = { onSelectSection(HallSection.ARTIST_FILTER) }
        )
        RailNavItem(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            label = "已点歌单",
            badge = "${uiState.queue.size}",
            compact = compact,
            selected = uiState.hallSection == HallSection.QUEUE_LIST,
            onClick = { onSelectSection(HallSection.QUEUE_LIST) }
        )

        Spacer(Modifier.height(4.dp))
        HorizontalDivider(color = KtvColors.Hairline)
        Spacer(Modifier.height(4.dp))

        RailNavItem(
            icon = Icons.Rounded.Shuffle,
            label = "随机点一首",
            compact = compact,
            selected = false,
            onClick = onRandomSong
        )
        RailNavItem(
            icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
            label = "当前全连播",
            compact = compact,
            selected = false,
            onClick = onPlayAllFiltered
        )
        RailNavItem(
            icon = Icons.Rounded.Refresh,
            label = "刷新曲库",
            compact = compact,
            selected = false,
            onClick = onReloadFolder
        )
        RailNavItem(
            icon = Icons.Rounded.Share,
            label = "分享歌单",
            compact = compact,
            selected = false,
            onClick = onSharePlaylist
        )
    }
}

@Composable
private fun RailNavItem(
    icon: ImageVector,
    label: String,
    badge: String? = null,
    compact: Boolean = false,
    selected: Boolean,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        selected = selected,
        shape = RoundedCornerShape(12.dp),
        containerColor = if (selected) KtvColors.SurfaceElevated else Color.Transparent,
        unfocusedBorderColor = if (selected) KtvColors.BorderHighlight else Color.Transparent,
        selectedBorderColor = KtvColors.BorderHighlight,
        contentPadding = PaddingValues(
            horizontal = if (compact) 8.dp else 12.dp,
            vertical = if (compact) 9.dp else 11.dp
        ),
        modifier = Modifier.fillMaxWidth()
    ) { isFocused ->
        if (compact) {
            // 紧凑模式：仅图标居中
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = when {
                        isFocused -> KtvColors.Gold
                        selected -> KtvColors.GoldSoft
                        else -> KtvColors.TextSecondary
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            return@KtvFocusableSurface
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(KtvColors.Gold)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = when {
                        isFocused -> KtvColors.Gold
                        selected -> KtvColors.GoldSoft
                        else -> KtvColors.TextSecondary
                    },
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = label,
                    color = when {
                        isFocused -> KtvColors.Gold
                        selected -> KtvColors.TextPrimary
                        else -> KtvColors.TextSecondary
                    },
                    fontSize = 14.sp,
                    fontWeight = if (selected || isFocused) FontWeight.Bold else FontWeight.Medium
                )
            }
            if (!badge.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (selected) KtvColors.GoldMuted
                            else KtvColors.SurfaceElevated
                        )
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        color = if (selected) KtvColors.Gold else KtvColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SongGridView(
    headerTitle: String,
    headerHint: String,
    songs: List<KtvSongItem>,
    columns: Int,
    queuedBvidCounts: Map<String, Int>,
    onSongClick: (KtvSongItem) -> Unit,
    onSongLongClick: (KtvSongItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        if (headerTitle.isNotBlank() || headerHint.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = headerTitle,
                    color = KtvColors.Gold,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = headerHint,
                    color = KtvColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "没有找到匹配的歌曲",
                    color = KtvColors.TextSecondary,
                    fontSize = 16.sp
                )
            }
        } else if (columns == 1) {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = songs,
                    key = { "${it.bvid}_${it.indexNumber}" }
                ) { song ->
                    KtvSongListRow(
                        song = song,
                        queuedCount = queuedBvidCounts[song.bvid] ?: 0,
                        onClick = { onSongClick(song) },
                        onLongClick = { onSongLongClick(song) }
                    )
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = KtvColors.Hairline
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(if (rememberWindowBreakpoint() == WindowBreakpoint.EXPANDED) 20.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (rememberWindowBreakpoint() == WindowBreakpoint.EXPANDED) 20.dp else 14.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = songs,
                    key = { "${it.bvid}_${it.indexNumber}" }
                ) { song ->
                    KtvSongCard(
                        song = song,
                        queuedCount = queuedBvidCounts[song.bvid] ?: 0,
                        onClick = { onSongClick(song) },
                        onLongClick = { onSongLongClick(song) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KtvSongListRow(
    song: KtvSongItem,
    queuedCount: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KtvColors.Surface)
        ) {
            AsyncImage(
                model = song.coverUrl,
                contentDescription = song.displayTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x26000000))
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.displayTitle,
                color = KtvColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = song.artist.ifBlank { song.upperName },
                    color = KtvColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                val tagText = if (song.pageCount > 1) "${song.pageCount}P" else "伴奏/原唱"
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(KtvColors.SurfaceElevated)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = tagText,
                        color = KtvColors.TextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        val isQueued = queuedCount > 0
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isQueued) KtvColors.GoldMuted else KtvColors.SurfaceElevated)
                .border(
                    width = 0.5.dp,
                    color = if (isQueued) KtvColors.Gold else KtvColors.Hairline,
                    shape = RoundedCornerShape(8.dp)
                )
                .combinedClickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isQueued) "已点 $queuedCount" else "点歌",
                color = if (isQueued) KtvColors.Gold else KtvColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KtvSongCard(
    song: KtvSongItem,
    queuedCount: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(if (isFocused) 1.035f else 1f, label = "song_scale")
    val borderColor by animateColorAsState(
        when {
            isFocused -> KtvColors.Gold
            queuedCount > 0 -> KtvColors.Success.copy(alpha = 0.55f)
            else -> KtvColors.Hairline
        },
        label = "song_border"
    )
    val bgColor by animateColorAsState(
        if (isFocused) KtvColors.SurfaceFocused else KtvColors.Surface,
        label = "song_bg"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (isFocused) 2.5.dp else if (queuedCount > 0) 1.dp else 0.5.dp,
            color = borderColor
        ),
        shadowElevation = if (isFocused) 12.dp else 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(KtvColors.BgDeep)
            ) {
                AsyncImage(
                    model = song.coverUrl,
                    contentDescription = song.displayTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Soft bottom feather blending artwork seamlessly into editorial card footer
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, bgColor)
                            )
                        )
                )

                // Top-left KTV index badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xBA07090E))
                        .border(0.5.dp, Color(0x28FFFFFF), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "%03d".format(song.indexNumber),
                        color = KtvColors.GoldSoft,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                // Top-right multi-P / queued badges
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (song.pageCount > 1) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xBA07090E))
                                .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${song.pageCount}P",
                                color = KtvColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (queuedCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xE80F2A1E))
                                .border(1.dp, KtvColors.Success.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (queuedCount > 1) "已点×$queuedCount" else "已点",
                                color = KtvColors.Success,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Editorial footer below artwork: crystal-clear reading on 75-inch TV
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 13.dp, vertical = 10.dp)
            ) {
                Text(
                    text = song.displayTitle,
                    color = if (isFocused) KtvColors.GoldSoft else KtvColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = song.artist.ifBlank { song.upperName },
                        color = KtvColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = SongTitleParser.formatDuration(song.durationSec),
                        color = KtvColors.TextMuted,
                        fontSize = 11.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }
}

@Composable
private fun PinyinSearchView(
    query: String,
    songs: List<KtvSongItem>,
    railWidth: Dp,
    songColumns: Int,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onAppendChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongLongClick: (KtvSongItem) -> Unit
) {
    val keys = remember {
        ('A'..'Z').toList() + ('0'..'9').toList()
    }

    Row(modifier = Modifier.fillMaxSize()) {
        // Left: Classic KTV Pinyin Keypad
        Column(
            modifier = Modifier
                .width(railWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xB80D111A))
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Text(
                text = "拼音首字母点歌",
                color = KtvColors.GoldSoft,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))

            // LED query display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KtvColors.BgDeep)
                    .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = if (query.isEmpty()) "输入如 ZJL / QT..." else query,
                    color = if (query.isEmpty()) KtvColors.TextMuted else KtvColors.Gold,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KtvFocusableSurface(
                    onClick = onBackspace,
                    shape = RoundedCornerShape(8.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = null,
                            tint = KtvColors.Gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("退格", color = KtvColors.TextPrimary, fontSize = 13.sp)
                    }
                }
                KtvFocusableSurface(
                    onClick = onClear,
                    shape = RoundedCornerShape(8.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("清空", color = KtvColors.Danger, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(keys) { ch ->
                    KtvFocusableSurface(
                        onClick = { onAppendChar(ch) },
                        shape = RoundedCornerShape(8.dp),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(vertical = 8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { isFocused ->
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = ch.toString(),
                                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Box(modifier = Modifier.weight(1f)) {
            SongGridView(
                headerTitle = if (query.isEmpty()) "全部歌曲 (${songs.size})" else "匹配 \"$query\" · 共 ${songs.size} 首",
                headerHint = if (clickPlaysImmediately) "点击立即开唱" else "点击点歌加入歌单",
                songs = songs,
                columns = songColumns,
                queuedBvidCounts = queuedBvidCounts,
                onSongClick = onSongClick,
                onSongLongClick = onSongLongClick
            )
        }
    }
}

@Composable
private fun ArtistFilterView(
    artists: List<Pair<String, Int>>,
    selectedArtist: String?,
    songs: List<KtvSongItem>,
    songColumns: Int,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onSelectArtist: (String?) -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongLongClick: (KtvSongItem) -> Unit
) {
    val artistRailWidth = if (songColumns == 1) 150.dp else 218.dp
    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(artistRailWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xB80D111A))
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(
                text = "歌手 / UP主 (${artists.size})",
                color = KtvColors.GoldSoft,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    KtvFocusableSurface(
                        onClick = { onSelectArtist(null) },
                        selected = selectedArtist == null,
                        selectedBorderColor = KtvColors.BorderHighlight,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { isFocused ->
                        Text(
                            text = "全部歌手",
                            color = if (isFocused) KtvColors.Gold else if (selectedArtist == null) KtvColors.GoldSoft else KtvColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                items(artists, key = { it.first }) { (artist, count) ->
                    val isSelected = selectedArtist == artist
                    KtvFocusableSurface(
                        onClick = { onSelectArtist(artist) },
                        selected = isSelected,
                        selectedBorderColor = KtvColors.BorderHighlight,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) { isFocused ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = artist,
                                color = if (isFocused) KtvColors.Gold else if (isSelected) KtvColors.GoldSoft else KtvColors.TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "$count",
                                color = if (isSelected || isFocused) KtvColors.GoldSoft else KtvColors.TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Box(modifier = Modifier.weight(1f)) {
            SongGridView(
                headerTitle = "${selectedArtist ?: "全部歌手"} · ${songs.size} 首",
                headerHint = if (clickPlaysImmediately) "点击立即开唱" else "点击点歌加入歌单",
                songs = songs,
                columns = songColumns,
                queuedBvidCounts = queuedBvidCounts,
                onSongClick = onSongClick,
                onSongLongClick = onSongLongClick
            )
        }
    }
}

@Composable
private fun QueueManagerView(
    uiState: KtvUiState,
    onPlayQueueIndex: (Int) -> Unit,
    onMoveQueueNext: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onClearQueue: () -> Unit,
    onCycleLoopMode: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "已点歌单 · 共 ${uiState.queue.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KtvFocusableSurface(
                    onClick = onCycleLoopMode,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "模式：${uiState.loopMode.label}",
                        color = KtvColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (uiState.queue.isNotEmpty()) {
                    KtvFocusableSurface(
                        onClick = onClearQueue,
                        shape = RoundedCornerShape(10.dp),
                        focusBorderColor = KtvColors.Danger,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "清空歌单",
                            color = KtvColors.Danger,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (uiState.queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = KtvColors.TextMuted,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "当前点歌单为空，快去挑选几首拿手好歌吧！",
                        color = KtvColors.TextSecondary,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = uiState.queue,
                    key = { _, item -> item.queueId }
                ) { index, entry ->
                    val isCurrent = index == uiState.currentQueueIndex
                    QueueEntryRow(
                        index = index,
                        entry = entry,
                        isCurrent = isCurrent,
                        onPlayNow = { onPlayQueueIndex(index) },
                        onMoveNext = { onMoveQueueNext(entry.queueId) },
                        onRemove = { onRemoveFromQueue(entry.queueId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun QueueEntryRow(
    index: Int,
    entry: QueueEntry,
    isCurrent: Boolean,
    onPlayNow: () -> Unit,
    onMoveNext: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCurrent) KtvColors.SurfaceElevated else KtvColors.Surface)
            .border(
                width = if (isCurrent) 1.5.dp else 0.5.dp,
                color = if (isCurrent) KtvColors.Gold else KtvColors.Hairline,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(56.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isCurrent) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(KtvColors.GoldMuted)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "演唱中",
                        color = KtvColors.Gold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                Text(
                    text = "%02d".format(index + 1),
                    color = KtvColors.TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        AsyncImage(
            model = entry.song.coverUrl,
            contentDescription = entry.effectiveTitle,
            modifier = Modifier
                .width(86.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.effectiveTitle,
                color = if (isCurrent) KtvColors.Gold else KtvColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${entry.song.artist}  ·  ${SongTitleParser.formatDuration(entry.effectiveDurationSec)}",
                color = KtvColors.TextSecondary,
                fontSize = 12.sp
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KtvFocusableSurface(
                onClick = onPlayNow,
                shape = RoundedCornerShape(8.dp),
                containerColor = KtvColors.SurfaceElevated,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = KtvColors.Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("立即唱", color = KtvColors.TextPrimary, fontSize = 12.sp)
                }
            }

            if (!isCurrent) {
                KtvFocusableSurface(
                    onClick = onMoveNext,
                    shape = RoundedCornerShape(8.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ArrowUpward, null, tint = KtvColors.GoldSoft, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("顶置", color = KtvColors.TextPrimary, fontSize = 12.sp)
                    }
                }
            }

            KtvFocusableSurface(
                onClick = onRemove,
                shape = RoundedCornerShape(8.dp),
                containerColor = KtvColors.SurfaceElevated,
                focusBorderColor = KtvColors.Danger,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Icon(Icons.Rounded.DeleteOutline, null, tint = KtvColors.Danger, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun HallBottomControlDock(
    uiState: KtvUiState,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    onReplay: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit
) {
    val current = uiState.currentEntry
    val hasCurrent = current != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xD90A0D14))
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(KtvColors.SurfaceElevated)
                    .border(
                        width = if (hasCurrent && isPlaying) 1.dp else 0.5.dp,
                        color = if (hasCurrent && isPlaying) KtvColors.Gold else KtvColors.Hairline,
                        shape = RoundedCornerShape(9.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (current != null) {
                    AsyncImage(
                        model = current.song.coverUrl,
                        contentDescription = current.effectiveTitle,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = KtvColors.TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (current != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (isPlaying) KtvColors.Success else KtvColors.Gold)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = current.effectiveTitle,
                            color = KtvColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${current.song.artist.ifBlank { current.song.upperName }}  ·  下一首：${uiState.nextEntry?.effectiveTitle ?: "无"}",
                        color = KtvColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "尚未点歌",
                        color = KtvColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "从上方曲库选择歌曲开始演唱",
                        color = KtvColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DockControlButton(
                icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                label = if (isPlaying) "暂停" else "播放",
                muted = !hasCurrent,
                onClick = onTogglePlayPause
            )
            DockControlButton(
                icon = Icons.Rounded.Replay,
                label = "重唱",
                muted = !hasCurrent,
                onClick = onReplay
            )
            DockControlButton(
                icon = Icons.Rounded.SkipNext,
                label = "切歌",
                muted = !hasCurrent,
                onClick = onNextSong
            )
            if (current != null) {
                DockControlButton(
                    icon = Icons.Rounded.Tv,
                    label = "全屏MV",
                    highlight = true,
                    onClick = onOpenFullscreen
                )
            }
        }
    }
}

@Composable
private fun DockControlButton(
    icon: ImageVector,
    label: String,
    highlight: Boolean = false,
    muted: Boolean = false,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        containerColor = when {
            highlight -> Color(0xFF211C12)
            muted -> Color(0xFF131720)
            else -> KtvColors.SurfaceElevated
        },
        focusedContainerColor = if (highlight) Color(0xFF2E2618) else KtvColors.SurfaceFocused,
        unfocusedBorderColor = if (highlight) KtvColors.BorderHighlight else KtvColors.Hairline,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)
    ) { isFocused ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    isFocused || highlight -> KtvColors.Gold
                    muted -> KtvColors.TextMuted
                    else -> KtvColors.TextPrimary
                },
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = when {
                    isFocused || highlight -> KtvColors.Gold
                    muted -> KtvColors.TextMuted
                    else -> KtvColors.TextPrimary
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiPartPickerDialog(
    state: MultiPartDialogState,
    onDismiss: () -> Unit,
    onAddPart: (VideoPart) -> Unit,
    onPlayPartNow: (VideoPart) -> Unit,
    onQueueAll: (Boolean) -> Unit
) {
    val isCompactDialog = rememberWindowBreakpoint() == WindowBreakpoint.COMPACT
    val isShortLandscape = rememberIsPhoneLandscape()

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFA0C0F17))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color(0x70E2BE53), Color(0x22FFFFFF), Color(0x14FFFFFF))
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .verticalScroll(rememberScrollState())
                .padding(if (isCompactDialog || isShortLandscape) 16.dp else 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = state.song.displayTitle,
                    color = KtvColors.TextPrimary,
                    fontSize = if (isCompactDialog) 16.sp else 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1F1B12))
                        .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "共 ${state.song.pageCount} P",
                        color = KtvColors.GoldSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = KtvColors.Gold)
                    }
                }
                !state.error.isNullOrBlank() -> {
                    Text(state.error, color = KtvColors.Danger, fontSize = 15.sp)
                }
                else -> {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KtvFocusableSurface(
                            onClick = { onQueueAll(false) },
                            shape = RoundedCornerShape(10.dp),
                            containerColor = KtvColors.SurfaceElevated,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) { isFocused ->
                            Text(
                                text = "全部分P加入歌单",
                                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        KtvFocusableSurface(
                            onClick = { onQueueAll(true) },
                            shape = RoundedCornerShape(10.dp),
                            containerColor = Color(0xFF211C12),
                            focusedContainerColor = Color(0xFF2E2618),
                            unfocusedBorderColor = KtvColors.BorderHighlight,
                            focusBorderColor = KtvColors.Gold,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = KtvColors.Gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "从P1开始全连播",
                                    color = KtvColors.GoldSoft,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = if (isShortLandscape) 140.dp else 280.dp)
                    ) {
                        items(state.parts, key = { it.cid }) { part ->
                            if (isCompactDialog) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(KtvColors.Surface)
                                        .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(KtvColors.SurfaceElevated)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "P${part.page}",
                                                color = KtvColors.GoldSoft,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = part.partTitle,
                                            color = KtvColors.TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = SongTitleParser.formatDuration(part.durationSec),
                                            color = KtvColors.TextMuted,
                                            fontSize = 11.sp,
                                            style = TextStyle(fontFeatureSettings = "tnum")
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        KtvFocusableSurface(
                                            onClick = { onAddPart(part) },
                                            shape = RoundedCornerShape(8.dp),
                                            containerColor = KtvColors.SurfaceElevated,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("点歌", color = KtvColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        KtvFocusableSurface(
                                            onClick = { onPlayPartNow(part) },
                                            shape = RoundedCornerShape(8.dp),
                                            containerColor = Color(0xFF211C12),
                                            unfocusedBorderColor = KtvColors.BorderHighlight,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text("立即唱", color = KtvColors.GoldSoft, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(KtvColors.Surface)
                                        .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(KtvColors.SurfaceElevated)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "P${part.page}",
                                            color = KtvColors.GoldSoft,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = part.partTitle,
                                        color = KtvColors.TextPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = SongTitleParser.formatDuration(part.durationSec),
                                        color = KtvColors.TextMuted,
                                        fontSize = 12.sp,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    KtvFocusableSurface(
                                        onClick = { onAddPart(part) },
                                        shape = RoundedCornerShape(8.dp),
                                        containerColor = KtvColors.SurfaceElevated,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                                    ) { isFocused ->
                                        Text(
                                            text = "点歌",
                                            color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    KtvFocusableSurface(
                                        onClick = { onPlayPartNow(part) },
                                        shape = RoundedCornerShape(8.dp),
                                        containerColor = Color(0xFF211C12),
                                        focusedContainerColor = Color(0xFF2E2618),
                                        unfocusedBorderColor = KtvColors.BorderHighlight,
                                        focusBorderColor = KtvColors.Gold,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Text(
                                            text = "立即唱",
                                            color = KtvColors.GoldSoft,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                KtvFocusableSurface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 9.dp)
                ) { isFocused ->
                    Text(
                        text = "关闭",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SongActionDialog(
    song: KtvSongItem,
    onDismiss: () -> Unit,
    onAddToQueue: () -> Unit,
    onInsertNext: () -> Unit,
    onPlayNow: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(KtvColors.BgStage)
                .border(1.5.dp, KtvColors.Gold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = song.displayTitle,
                color = KtvColors.Gold,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = song.artist,
                color = KtvColors.TextSecondary,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(4.dp))

            DialogActionRow("加入已点歌单", KtvColors.TextPrimary, onAddToQueue)
            DialogActionRow("优先插播（下一首唱）", KtvColors.GoldSoft, onInsertNext)
            DialogActionRow("立即切歌开唱", KtvColors.Gold, onPlayNow)
            DialogActionRow("取消", KtvColors.TextSecondary, onDismiss)
        }
    }
}

@Composable
private fun DialogActionRow(
    label: String,
    accent: Color,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        containerColor = KtvColors.Surface,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            color = accent,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SharePlaylistDialog(
    defaultTitle: String,
    songs: List<KtvSongItem>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedAids by remember(songs) {
        mutableStateOf(songs.take(10).map { it.aid }.toSet())
    }
    val shareUri = remember(defaultTitle, selectedAids) {
        if (selectedAids.isEmpty()) "" else PlaylistShareCodec.encode(defaultTitle, selectedAids.toList())
    }
    val qrBitmap = remember(shareUri) {
        if (shareUri.isBlank()) null else QrCodeGenerator.generateBitmap(shareUri, 420)
    }

    val isShortLandscape = rememberIsPhoneLandscape()

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(KtvColors.Surface)
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "分享歌单",
                    color = KtvColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "已选 ${selectedAids.size} 首",
                    color = KtvColors.Gold,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(10.dp))

            // Dynamic QR Code preview
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(if (isShortLandscape) 120.dp else 168.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "歌单分享二维码",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "请至少勾选 1 首歌曲",
                        color = KtvColors.BgDeep,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "勾选歌曲动态生成二维码",
                    color = KtvColors.TextMuted,
                    fontSize = 12.sp
                )
                Text(
                    text = if (selectedAids.size == songs.size) "取消全选" else "全选",
                    color = KtvColors.Gold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.combinedClickable(
                        onClick = {
                            selectedAids = if (selectedAids.size == songs.size) {
                                emptySet()
                            } else {
                                songs.map { it.aid }.toSet()
                            }
                        }
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isShortLandscape) 130.dp else 210.dp)
            ) {
                items(songs, key = { "${it.aid}_${it.indexNumber}" }) { song ->
                    val checked = selectedAids.contains(song.aid)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = {
                                    selectedAids = if (checked) {
                                        selectedAids - song.aid
                                    } else {
                                        selectedAids + song.aid
                                    }
                                }
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedAids = if (isChecked) {
                                    selectedAids + song.aid
                                } else {
                                    selectedAids - song.aid
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = KtvColors.Gold,
                                uncheckedColor = KtvColors.TextMuted,
                                checkmarkColor = KtvColors.BgDeep
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.displayTitle,
                                color = KtvColors.TextPrimary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = song.artist.ifBlank { song.upperName },
                                color = KtvColors.TextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = KtvColors.Hairline)
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KtvFocusableSurface(
                    onClick = {
                        if (shareUri.isNotBlank()) {
                            clipboard.setText(AnnotatedString(shareUri))
                            Toast.makeText(context, "已复制歌单分享链接", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    containerColor = KtvColors.GoldMuted,
                    unfocusedBorderColor = KtvColors.Gold,
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("复制链接", color = KtvColors.Gold, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                KtvFocusableSurface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(8.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(vertical = 10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("关闭", color = KtvColors.TextPrimary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
