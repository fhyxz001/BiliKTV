package com.biliktv.ui.screens

import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.biliktv.R
import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.FolderSourceType
import com.biliktv.data.model.KtvSongItem
import com.biliktv.data.model.QueueEntry
import com.biliktv.ui.HallSection
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvImageStageBackdrop
import com.biliktv.ui.theme.TheaterBackdrop
import com.biliktv.util.SongTitleParser
import kotlinx.coroutines.delay

@Composable
internal fun PhoneFolderSelectionContent(
    uiState: KtvUiState,
    onSelectFolder: (FavFolder) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onOpenImport: () -> Unit,
    onRequestLogout: () -> Unit
) {
    TheaterBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Mobile top bar with brand & user identity
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiliTvMascotIcon(size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "BiliKTV",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = KtvColors.TextPrimary
                        )
                        Text(
                            text = "手机点歌台",
                            fontSize = 11.sp,
                            color = KtvColors.TextMuted
                        )
                    }
                }

                val user = uiState.userInfo
                if (user != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(KtvColors.Surface)
                            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
                            .padding(start = 5.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = user.face,
                            contentDescription = user.uname,
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = user.uname,
                            color = KtvColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 120.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Horizontal action pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhoneActionChip(
                    icon = Icons.Rounded.Refresh,
                    label = "刷新",
                    tint = KtvColors.GoldSoft,
                    onClick = onRefreshFolders
                )
                PhoneActionChip(
                    icon = Icons.Rounded.LibraryMusic,
                    label = "导入歌单",
                    tint = KtvColors.TextPrimary,
                    onClick = onOpenImport
                )
                PhoneActionChip(
                    icon = Icons.Rounded.SystemUpdate,
                    label = "检查更新",
                    tint = KtvColors.TextPrimary,
                    onClick = onOpenUpdate
                )
                PhoneActionChip(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    label = "切换账号",
                    tint = KtvColors.TextSecondary,
                    onClick = onRequestLogout
                )
            }

            Spacer(Modifier.height(16.dp))

            if (!uiState.isLoadingFolders && uiState.folders.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(15.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(KtvColors.Gold)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "选择点歌曲库",
                            color = KtvColors.TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "共 ${uiState.folders.size} 个曲库",
                        color = KtvColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoadingFolders -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = KtvColors.Gold)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "正在读取 B站收藏夹列表...",
                                color = KtvColors.TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    !uiState.folderError.isNullOrBlank() && uiState.folders.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(uiState.folderError, color = KtvColors.Danger, fontSize = 15.sp)
                            Spacer(Modifier.height(14.dp))
                            PhoneActionChip(
                                icon = Icons.Rounded.Refresh,
                                label = "重新加载",
                                tint = KtvColors.GoldSoft,
                                onClick = onRefreshFolders
                            )
                        }
                    }

                    else -> {
                        val sortedFolders = remember(uiState.folders) {
                            uiState.folders.sortedByDescending {
                                it.title.equals("KTV", ignoreCase = true)
                            }
                        }
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                items = sortedFolders,
                                key = { "${it.sourceType.code}_${it.id}" }
                            ) { folder ->
                                PhoneFolderCard(
                                    folder = folder,
                                    isLastSelected = uiState.currentFolder?.id == folder.id,
                                    onClick = { onSelectFolder(folder) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PhoneFolderCard(
    folder: FavFolder,
    isLastSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isLastSelected) KtvColors.SurfaceElevated else KtvColors.Surface)
            .border(
                width = if (isLastSelected) 1.dp else 0.5.dp,
                color = if (isLastSelected) KtvColors.BorderHighlight else KtvColors.Hairline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(KtvColors.BgDeep)
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            val covers = folder.previewCovers
            if (covers.size >= 2) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        AsyncImage(
                            model = covers[0],
                            contentDescription = folder.title,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentScale = ContentScale.Crop
                        )
                        AsyncImage(
                            model = covers[1],
                            contentDescription = folder.title,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    if (covers.size >= 3) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                        ) {
                            AsyncImage(
                                model = covers[2],
                                contentDescription = folder.title,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                contentScale = ContentScale.Crop
                            )
                            if (covers.size >= 4) {
                                AsyncImage(
                                    model = covers[3],
                                    contentDescription = folder.title,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(KtvColors.SurfaceElevated)
                                )
                            }
                        }
                    }
                }
            } else if (folder.cover.isNotBlank()) {
                AsyncImage(
                    model = folder.cover,
                    contentDescription = folder.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = null,
                    tint = KtvColors.GoldSoft,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = folder.title,
                color = KtvColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val sourceLabel = when {
                    folder.sourceType == FolderSourceType.SEASON -> "订阅合集"
                    folder.isCollected -> "收藏合集"
                    else -> "我的收藏"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(KtvColors.SurfaceElevated)
                        .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = sourceLabel,
                        color = KtvColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
                if (isLastSelected) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(KtvColors.GoldMuted)
                            .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "上次使用",
                            color = KtvColors.GoldSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${folder.mediaCount} 首曲目",
                color = KtvColors.GoldSoft,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = KtvColors.TextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun PhoneKtvHallContent(
    uiState: KtvUiState,
    isPlaying: Boolean,
    clickPlaysImmediately: Boolean,
    filteredSongs: List<KtvSongItem>,
    artistGroups: List<Pair<String, Int>>,
    queuedBvidCounts: Map<String, Int>,
    onToggleClickMode: () -> Unit,
    onSelectSection: (HallSection) -> Unit,
    onSwitchFolder: () -> Unit,
    onReloadFolder: () -> Unit,
    onAppendPinyin: (Char) -> Unit,
    onBackspacePinyin: () -> Unit,
    onClearPinyin: () -> Unit,
    onSelectArtist: (String?) -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit,
    onPlayAllFiltered: () -> Unit,
    onRandomSong: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit,
    onMoveQueueNext: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onClearQueue: () -> Unit,
    onCycleLoopMode: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    var pinyinKeypadExpanded by remember { mutableStateOf(true) }
    var showArtistSheet by remember { mutableStateOf(false) }

    KtvImageStageBackdrop(backgroundResId = R.drawable.bg_anime_ktv_stage) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // 1. Portrait Mobile Top Bar
                PhoneHallTopBar(
                    uiState = uiState,
                    clickPlaysImmediately = clickPlaysImmediately,
                    onSwitchFolder = onSwitchFolder,
                    onToggleClickMode = onToggleClickMode,
                    onOpenShare = onOpenShare,
                    onOpenUpdate = onOpenUpdate
                )

                // 2. Main Full-Width Content Stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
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
                                    fontSize = 14.sp
                                )
                            }
                        }

                        uiState.songs.isEmpty() && !uiState.songsError.isNullOrBlank() -> {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = uiState.songsError,
                                    color = KtvColors.Danger,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(14.dp))
                                PhoneActionChip(
                                    icon = Icons.Rounded.Refresh,
                                    label = "重新加载",
                                    tint = KtvColors.GoldSoft,
                                    onClick = onReloadFolder
                                )
                            }
                        }

                        uiState.hallSection == HallSection.QUEUE_LIST -> {
                            PhoneQueueTabContent(
                                uiState = uiState,
                                onPlayQueueIndex = onPlayQueueIndex,
                                onMoveQueueNext = onMoveQueueNext,
                                onRemoveFromQueue = onRemoveFromQueue,
                                onClearQueue = onClearQueue,
                                onCycleLoopMode = onCycleLoopMode
                            )
                        }

                        uiState.hallSection == HallSection.PINYIN_SEARCH -> {
                            PhonePinyinTabContent(
                                query = uiState.pinyinQuery,
                                songs = filteredSongs,
                                queuedBvidCounts = queuedBvidCounts,
                                clickPlaysImmediately = clickPlaysImmediately,
                                keypadExpanded = pinyinKeypadExpanded,
                                onToggleKeypad = { pinyinKeypadExpanded = !pinyinKeypadExpanded },
                                onAppendChar = onAppendPinyin,
                                onBackspace = onBackspacePinyin,
                                onClear = onClearPinyin,
                                onSongClick = onSongClick,
                                onSongMoreClick = onSongMoreClick
                            )
                        }

                        uiState.hallSection == HallSection.ARTIST_FILTER -> {
                            PhoneArtistTabContent(
                                artists = artistGroups,
                                selectedArtist = uiState.selectedArtist,
                                songs = filteredSongs,
                                queuedBvidCounts = queuedBvidCounts,
                                clickPlaysImmediately = clickPlaysImmediately,
                                onSelectArtist = onSelectArtist,
                                onOpenAllArtists = { showArtistSheet = true },
                                onPlayAllFiltered = onPlayAllFiltered,
                                onSongClick = onSongClick,
                                onSongMoreClick = onSongMoreClick
                            )
                        }

                        else -> {
                            PhoneAllSongsTabContent(
                                songs = filteredSongs,
                                queuedBvidCounts = queuedBvidCounts,
                                clickPlaysImmediately = clickPlaysImmediately,
                                onRandomSong = onRandomSong,
                                onPlayAllFiltered = onPlayAllFiltered,
                                onReloadFolder = onReloadFolder,
                                onSongClick = onSongClick,
                                onSongMoreClick = onSongMoreClick
                            )
                        }
                    }
                }

                // 3. Sleek Mini-Player Dock above Bottom Navigation
                PhoneMiniPlayerDock(
                    uiState = uiState,
                    isPlaying = isPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onNextSong = onNextSong,
                    onOpenFullscreen = onOpenFullscreen
                )

                // 4. Portrait Mobile 4-Tab Bottom Navigation Bar
                PhoneBottomNavBar(
                    currentSection = uiState.hallSection,
                    queueCount = uiState.queue.size,
                    onSelectSection = onSelectSection
                )
            }

            // Toast Notification cleanly floating above mini-player
            AnimatedVisibility(
                visible = !uiState.toastMessage.isNullOrBlank(),
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 128.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xF5141822))
                        .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(KtvColors.Gold)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = uiState.toastMessage.orEmpty(),
                        color = KtvColors.TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showArtistSheet) {
        PhoneArtistPickerDialog(
            artists = artistGroups,
            selectedArtist = uiState.selectedArtist,
            onSelectArtist = {
                onSelectArtist(it)
                showArtistSheet = false
            },
            onDismiss = { showArtistSheet = false }
        )
    }
}

@Composable
private fun PhoneHallTopBar(
    uiState: KtvUiState,
    clickPlaysImmediately: Boolean,
    onSwitchFolder: () -> Unit,
    onToggleClickMode: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xD9080A10))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(KtvColors.Surface)
                    .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
                    .clickable(onClick = onSwitchFolder)
                    .padding(start = 10.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    tint = KtvColors.GoldSoft,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = uiState.currentFolder?.title ?: "选择曲库",
                    color = KtvColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 140.dp)
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "切换曲库",
                    tint = KtvColors.TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }

            if (uiState.isLoadingSongs) {
                Spacer(Modifier.width(8.dp))
                val total = uiState.totalExpectedSongs.coerceAtLeast(uiState.songs.size)
                Text(
                    text = "${uiState.songs.size}/$total",
                    color = KtvColors.GoldSoft,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Spacer(Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (clickPlaysImmediately) Color(0xFF211C12) else KtvColors.Surface)
                    .border(
                        width = 0.5.dp,
                        color = if (clickPlaysImmediately) KtvColors.BorderHighlight else KtvColors.Hairline,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable(onClick = onToggleClickMode)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (clickPlaysImmediately) "即唱" else "点歌",
                    color = if (clickPlaysImmediately) KtvColors.GoldSoft else KtvColors.TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            PhoneIconPill(
                icon = Icons.Rounded.Share,
                contentDescription = "分享歌单",
                onClick = onOpenShare
            )
            PhoneIconPill(
                icon = Icons.Rounded.SystemUpdate,
                contentDescription = "检查更新",
                onClick = onOpenUpdate
            )
        }
    }
}

@Composable
private fun PhoneAllSongsTabContent(
    songs: List<KtvSongItem>,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onRandomSong: () -> Unit,
    onPlayAllFiltered: () -> Unit,
    onReloadFolder: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "全部金曲 · ${songs.size} 首",
                    color = KtvColors.GoldSoft,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (clickPlaysImmediately) "点击直接播放 · 右侧更多操作" else "点击加入歌单 · 右侧更多操作",
                    color = KtvColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PhoneActionChip(
                icon = Icons.Rounded.Shuffle,
                label = "随机点一首",
                tint = KtvColors.GoldSoft,
                onClick = onRandomSong
            )
            PhoneActionChip(
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                label = "当前全连播",
                tint = KtvColors.TextPrimary,
                onClick = onPlayAllFiltered
            )
            PhoneActionChip(
                icon = Icons.Rounded.Refresh,
                label = "刷新曲库",
                tint = KtvColors.TextSecondary,
                onClick = onReloadFolder
            )
        }

        Spacer(Modifier.height(10.dp))

        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("当前曲库暂无歌曲", color = KtvColors.TextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(
                    items = songs,
                    key = { "${it.bvid}_${it.indexNumber}" }
                ) { song ->
                    PhoneSongRow(
                        song = song,
                        queuedCount = queuedBvidCounts[song.bvid] ?: 0,
                        clickPlaysImmediately = clickPlaysImmediately,
                        onClick = { onSongClick(song) },
                        onMoreClick = { onSongMoreClick(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhonePinyinTabContent(
    query: String,
    songs: List<KtvSongItem>,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    keypadExpanded: Boolean,
    onToggleKeypad: () -> Unit,
    onAppendChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    val keys = remember { ('A'..'Z').toList() + ('0'..'9').toList() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Display Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xDC0E121B))
                .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = KtvColors.Gold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (query.isEmpty()) "拼音首字母如 ZJL / QT" else query,
                color = if (query.isEmpty()) KtvColors.TextMuted else KtvColors.GoldSoft,
                fontSize = if (query.isEmpty()) 13.sp else 17.sp,
                fontWeight = if (query.isEmpty()) FontWeight.Normal else FontWeight.ExtraBold,
                letterSpacing = if (query.isEmpty()) 0.sp else 2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onBackspace)
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "退格",
                        tint = KtvColors.GoldSoft,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onClear)
                        .padding(horizontal = 6.dp, vertical = 5.dp)
                ) {
                    Text("清空", color = KtvColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.width(4.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(KtvColors.SurfaceElevated)
                    .clickable(onClick = onToggleKeypad)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (keypadExpanded) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                    contentDescription = null,
                    tint = KtvColors.TextSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = if (keypadExpanded) "收起" else "键盘",
                    color = KtvColors.TextPrimary,
                    fontSize = 11.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (query.isEmpty()) "全部歌曲 (${songs.size})" else "匹配 \"$query\" · 共 ${songs.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (songs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("没有找到匹配的歌曲", color = KtvColors.TextSecondary, fontSize = 14.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(songs, key = { "${it.bvid}_${it.indexNumber}" }) { song ->
                        PhoneSongRow(
                            song = song,
                            queuedCount = queuedBvidCounts[song.bvid] ?: 0,
                            clickPlaysImmediately = clickPlaysImmediately,
                            onClick = { onSongClick(song) },
                            onMoreClick = { onSongMoreClick(song) }
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = keypadExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xEE0B0E16))
                    .border(0.5.dp, KtvColors.Hairline)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(228.dp)
                ) {
                    items(keys) { ch ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(33.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(KtvColors.SurfaceElevated)
                                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(8.dp))
                                .clickable { onAppendChar(ch) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch.toString(),
                                color = KtvColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneArtistTabContent(
    artists: List<Pair<String, Int>>,
    selectedArtist: String?,
    songs: List<KtvSongItem>,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onSelectArtist: (String?) -> Unit,
    onOpenAllArtists: () -> Unit,
    onPlayAllFiltered: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    PhoneFilterChip(
                        label = "全部歌手",
                        selected = selectedArtist == null,
                        onClick = { onSelectArtist(null) }
                    )
                }
                items(artists.take(24), key = { it.first }) { (artist, count) ->
                    PhoneFilterChip(
                        label = "$artist ($count)",
                        selected = selectedArtist == artist,
                        onClick = { onSelectArtist(artist) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(end = 14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF1F1B12))
                    .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                    .clickable(onClick = onOpenAllArtists)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "全部 (${artists.size})",
                    color = KtvColors.GoldSoft,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${selectedArtist ?: "全部歌手"} · ${songs.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            PhoneActionChip(
                icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                label = "全连播",
                tint = KtvColors.TextPrimary,
                onClick = onPlayAllFiltered
            )
        }

        Spacer(Modifier.height(8.dp))

        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("该歌手暂无歌曲", color = KtvColors.TextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(songs, key = { "${it.bvid}_${it.indexNumber}" }) { song ->
                    PhoneSongRow(
                        song = song,
                        queuedCount = queuedBvidCounts[song.bvid] ?: 0,
                        clickPlaysImmediately = clickPlaysImmediately,
                        onClick = { onSongClick(song) },
                        onMoreClick = { onSongMoreClick(song) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneQueueTabContent(
    uiState: KtvUiState,
    onPlayQueueIndex: (Int) -> Unit,
    onMoveQueueNext: (String) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onClearQueue: () -> Unit,
    onCycleLoopMode: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "已点歌单 · ${uiState.queue.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhoneActionChip(
                    icon = Icons.Rounded.Repeat,
                    label = uiState.loopMode.label,
                    tint = KtvColors.TextPrimary,
                    onClick = onCycleLoopMode
                )
                if (uiState.queue.isNotEmpty()) {
                    PhoneActionChip(
                        icon = Icons.Rounded.DeleteOutline,
                        label = "清空",
                        tint = KtvColors.Danger,
                        onClick = onClearQueue
                    )
                }
            }
        }

        if (uiState.queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = KtvColors.TextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "当前点歌单为空，快去选几首好歌吧",
                        color = KtvColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = uiState.queue,
                    key = { _, entry -> entry.queueId }
                ) { index, entry ->
                    PhoneQueueRow(
                        index = index,
                        entry = entry,
                        isCurrent = index == uiState.currentQueueIndex,
                        onPlayNow = { onPlayQueueIndex(index) },
                        onMoveNext = { onMoveQueueNext(entry.queueId) },
                        onRemove = { onRemoveFromQueue(entry.queueId) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun PhoneSongRow(
    song: KtvSongItem,
    queuedCount: Int,
    clickPlaysImmediately: Boolean,
    onClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val isQueued = queuedCount > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xD6121620))
            .border(
                width = if (isQueued) 1.dp else 0.5.dp,
                color = if (isQueued) KtvColors.Success.copy(alpha = 0.5f) else KtvColors.Hairline,
                shape = RoundedCornerShape(12.dp)
            )
            .combinedClickable(onClick = onClick, onLongClick = onMoreClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(74.dp)
                .height(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KtvColors.BgDeep)
        ) {
            AsyncImage(
                model = song.coverUrl,
                contentDescription = song.displayTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xC807090E))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "%03d".format(song.indexNumber),
                    color = KtvColors.GoldSoft,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.displayTitle,
                color = KtvColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = song.artist.ifBlank { song.upperName },
                    color = KtvColors.TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = SongTitleParser.formatDuration(song.durationSec),
                    color = KtvColors.TextMuted,
                    fontSize = 11.sp,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                if (song.pageCount > 1) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(KtvColors.SurfaceElevated)
                            .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(4.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "${song.pageCount}P",
                            color = KtvColors.GoldSoft,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(if (isQueued) Color(0xE80F2A1E) else KtvColors.SurfaceElevated)
                .border(
                    width = 0.5.dp,
                    color = if (isQueued) KtvColors.Success.copy(alpha = 0.7f) else KtvColors.Hairline,
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = when {
                    isQueued && queuedCount > 1 -> "已点×$queuedCount"
                    isQueued -> "已点"
                    clickPlaysImmediately -> "开唱"
                    else -> "点歌"
                },
                color = if (isQueued) KtvColors.Success else KtvColors.GoldSoft,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.width(4.dp))

        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .clickable(onClick = onMoreClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "更多操作",
                tint = KtvColors.TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun PhoneQueueRow(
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
            .background(if (isCurrent) KtvColors.SurfaceElevated else Color(0xD9121620))
            .border(
                width = if (isCurrent) 1.dp else 0.5.dp,
                color = if (isCurrent) KtvColors.BorderHighlight else KtvColors.Hairline,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(56.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(KtvColors.BgDeep)
        ) {
            AsyncImage(
                model = entry.song.coverUrl,
                contentDescription = entry.effectiveTitle,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isCurrent) "▶ ${entry.effectiveTitle}" else entry.effectiveTitle,
                color = if (isCurrent) KtvColors.GoldSoft else KtvColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = buildString {
                    append(if (isCurrent) "演唱中" else "#%02d".format(index + 1))
                    append(" · ")
                    append(entry.song.artist.ifBlank { entry.song.upperName })
                    append(" · ")
                    append(SongTitleParser.formatDuration(entry.effectiveDurationSec))
                },
                color = if (isCurrent) KtvColors.Gold else KtvColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(6.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            PhoneCompactSquareAction(
                icon = Icons.Rounded.PlayArrow,
                tint = KtvColors.Gold,
                contentDescription = "立即唱",
                onClick = onPlayNow
            )
            if (!isCurrent) {
                PhoneCompactSquareAction(
                    icon = Icons.Rounded.ArrowUpward,
                    tint = KtvColors.GoldSoft,
                    contentDescription = "顶置",
                    onClick = onMoveNext
                )
            }
            PhoneCompactSquareAction(
                icon = Icons.Rounded.DeleteOutline,
                tint = KtvColors.Danger,
                contentDescription = "移除",
                onClick = onRemove
            )
        }
    }
}

@Composable
private fun PhoneMiniPlayerDock(
    uiState: KtvUiState,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit
) {
    val current = uiState.currentEntry
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xEB0E121B))
            .border(0.5.dp, KtvColors.Hairline)
            .clickable(enabled = current != null, onClick = onOpenFullscreen)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(KtvColors.SurfaceElevated)
                .border(
                    width = if (current != null && isPlaying) 1.dp else 0.5.dp,
                    color = if (current != null && isPlaying) KtvColors.Gold else KtvColors.Hairline,
                    shape = RoundedCornerShape(8.dp)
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
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = current?.effectiveTitle ?: "尚未点歌",
                color = KtvColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (current != null) {
                    "下一首：${uiState.nextEntry?.effectiveTitle ?: "点击展开全屏MV"}"
                } else {
                    "点击上方曲目开始点歌演唱"
                },
                color = KtvColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PhoneCompactSquareAction(
                icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                tint = if (current != null) KtvColors.GoldSoft else KtvColors.TextMuted,
                contentDescription = if (isPlaying) "暂停" else "播放",
                onClick = onTogglePlayPause
            )
            PhoneCompactSquareAction(
                icon = Icons.Rounded.SkipNext,
                tint = if (current != null) KtvColors.TextPrimary else KtvColors.TextMuted,
                contentDescription = "切歌",
                onClick = onNextSong
            )
            if (current != null) {
                PhoneCompactSquareAction(
                    icon = Icons.Rounded.Tv,
                    tint = KtvColors.Gold,
                    contentDescription = "打开MV",
                    onClick = onOpenFullscreen
                )
            }
        }
    }
}

@Composable
private fun PhoneBottomNavBar(
    currentSection: HallSection,
    queueCount: Int,
    onSelectSection: (HallSection) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF7080A10))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        PhoneBottomNavItem(
            icon = Icons.Rounded.LibraryMusic,
            label = "金曲",
            selected = currentSection == HallSection.ALL_SONGS,
            onClick = { onSelectSection(HallSection.ALL_SONGS) },
            modifier = Modifier.weight(1f)
        )
        PhoneBottomNavItem(
            icon = Icons.Rounded.Dialpad,
            label = "拼音",
            selected = currentSection == HallSection.PINYIN_SEARCH,
            onClick = { onSelectSection(HallSection.PINYIN_SEARCH) },
            modifier = Modifier.weight(1f)
        )
        PhoneBottomNavItem(
            icon = Icons.Rounded.PersonSearch,
            label = "歌手",
            selected = currentSection == HallSection.ARTIST_FILTER,
            onClick = { onSelectSection(HallSection.ARTIST_FILTER) },
            modifier = Modifier.weight(1f)
        )
        PhoneBottomNavItem(
            icon = Icons.AutoMirrored.Rounded.QueueMusic,
            label = if (queueCount > 0) "已点($queueCount)" else "已点",
            selected = currentSection == HallSection.QUEUE_LIST,
            onClick = { onSelectSection(HallSection.QUEUE_LIST) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PhoneBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF1A1E2B) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) KtvColors.GoldSoft else KtvColors.TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = if (selected) KtvColors.GoldSoft else KtvColors.TextMuted,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
internal fun PhoneArtistPickerDialog(
    artists: List<Pair<String, Int>>,
    selectedArtist: String?,
    onSelectArtist: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(KtvColors.BgStage)
                .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "全部歌手 / UP主 (${artists.size})",
                    color = KtvColors.GoldSoft,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "关闭",
                    color = KtvColors.TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
            ) {
                item {
                    PhoneArtistPickerRow(
                        name = "全部歌手",
                        count = null,
                        selected = selectedArtist == null,
                        onClick = { onSelectArtist(null) }
                    )
                }
                items(artists, key = { it.first }) { (artist, count) ->
                    PhoneArtistPickerRow(
                        name = artist,
                        count = count,
                        selected = selectedArtist == artist,
                        onClick = { onSelectArtist(artist) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneArtistPickerRow(
    name: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF211C12) else KtvColors.Surface)
            .border(
                width = if (selected) 1.dp else 0.5.dp,
                color = if (selected) KtvColors.BorderHighlight else KtvColors.Hairline,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$count 首",
                color = if (selected) KtvColors.Gold else KtvColors.TextMuted,
                fontSize = 12.sp,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
internal fun PhonePlayerContent(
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
    var controlsVisible by remember { mutableStateOf(true) }
    var lastInteractionMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showQualityDialog by remember { mutableStateOf(false) }

    fun touchControls() {
        lastInteractionMs = System.currentTimeMillis()
        controlsVisible = true
    }

    LaunchedEffect(controlsVisible, lastInteractionMs, isPlaying, showQualityDialog) {
        if (controlsVisible && !showQualityDialog && isPlaying) {
            delay(4000L)
            if (System.currentTimeMillis() - lastInteractionMs >= 3800L) {
                controlsVisible = false
            }
        }
    }

    BackHandler(enabled = showQualityDialog) {
        showQualityDialog = false
    }

    val currentQualityLabel = remember(uiState.availableQualities, uiState.selectedQn) {
        uiState.availableQualities.firstOrNull { it.qn == uiState.selectedQn }?.label ?: "高清"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KtvColors.BgDeep)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // 1. Portrait Mobile Player Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0D14))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(KtvColors.Surface)
                    .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
                    .clickable(onClick = onBackToHall)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "返回点歌台",
                    tint = KtvColors.TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("点歌台", color = KtvColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.width(10.dp))

            Text(
                text = uiState.currentEntry?.effectiveTitle ?: "BiliKTV 播放器",
                color = KtvColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (uiState.availableQualities.isNotEmpty()) {
                Spacer(Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF1F1B12))
                        .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .clickable { showQualityDialog = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HighQuality,
                        contentDescription = null,
                        tint = KtvColors.Gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = currentQualityLabel,
                        color = KtvColors.GoldSoft,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // 2. 16:9 Video Stage with Touch Overlay Controls
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color.Black)
                .pointerInput(Unit) {
                    detectTapGestures {
                        if (controlsVisible) {
                            controlsVisible = false
                        } else {
                            touchControls()
                        }
                    }
                }
        ) {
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

            if (uiState.isResolvingPlayback || isBuffering) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC07090E))
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            color = KtvColors.Gold,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (uiState.isResolvingPlayback) "解析视频流..." else "缓冲中...",
                            color = KtvColors.TextPrimary,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = controlsVisible && !uiState.isResolvingPlayback,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x66000000),
                                0.5f to Color(0x44000000),
                                1.0f to Color(0xCC07090E)
                            )
                        )
                ) {
                    // Center quick transport (-10s, play/pause, +10s)
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0x9907090E))
                                .clickable {
                                    touchControls()
                                    onSeekBy(-10_000L)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "快退10秒",
                                tint = KtvColors.TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xCC1C212D))
                                .border(1.dp, KtvColors.BorderHighlight, CircleShape)
                                .clickable {
                                    touchControls()
                                    onTogglePlayPause()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "暂停" else "播放",
                                tint = KtvColors.GoldSoft,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0x9907090E))
                                .clickable {
                                    touchControls()
                                    onSeekBy(10_000L)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "快进10秒",
                                tint = KtvColors.TextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Bottom slider inside video frame
                    val safeDuration = durationMs.coerceAtLeast(1L)
                    val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = SongTitleParser.formatDuration((positionMs / 1000L).toInt()),
                            color = KtvColors.GoldSoft,
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Spacer(Modifier.width(8.dp))
                        Slider(
                            value = progress,
                            onValueChange = { frac ->
                                touchControls()
                                onSeekTo((frac * safeDuration).toLong())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = KtvColors.Gold,
                                activeTrackColor = KtvColors.Gold,
                                inactiveTrackColor = Color(0x44FFFFFF)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = SongTitleParser.formatDuration((durationMs / 1000L).toInt()),
                            color = KtvColors.TextSecondary,
                            fontSize = 11.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        // 3. Quick KTV Transport Bar directly under video
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E121B))
                .border(0.5.dp, KtvColors.Hairline)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PhoneTransportTile(
                icon = Icons.Rounded.SkipPrevious,
                label = "上一首",
                onClick = onPreviousSong,
                modifier = Modifier.weight(1f)
            )
            PhoneTransportTile(
                icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                label = if (isPlaying) "暂停" else "播放",
                highlight = true,
                onClick = onTogglePlayPause,
                modifier = Modifier.weight(1f)
            )
            PhoneTransportTile(
                icon = Icons.Rounded.Replay,
                label = "重唱",
                onClick = onReplay,
                modifier = Modifier.weight(1f)
            )
            PhoneTransportTile(
                icon = Icons.Rounded.SkipNext,
                label = "切歌",
                onClick = onNextSong,
                modifier = Modifier.weight(1f)
            )
            PhoneTransportTile(
                icon = Icons.Rounded.Repeat,
                label = uiState.loopMode.label,
                onClick = onCycleLoopMode,
                modifier = Modifier.weight(1f)
            )
        }

        // 4. Playback Error / Queue Finished Banners (mobile-safe width)
        if (!uiState.playbackError.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KtvColors.Surface)
                    .border(1.dp, KtvColors.Danger, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text("播放遇到问题", color = KtvColors.Danger, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(uiState.playbackError, color = KtvColors.TextSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhoneActionChip(Icons.Rounded.Refresh, "重试", KtvColors.GoldSoft, onRetry)
                    PhoneActionChip(Icons.Rounded.SkipNext, "下一首", KtvColors.TextPrimary, onNextSong)
                }
            }
        } else if (uiState.queueFinished) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KtvColors.Surface)
                    .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Text("本轮点歌已唱完", color = KtvColors.GoldSoft, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhoneActionChip(Icons.Rounded.LibraryMusic, "回点歌台", KtvColors.GoldSoft, onBackToHall)
                    PhoneActionChip(Icons.Rounded.Shuffle, "随机续唱", KtvColors.TextPrimary, onRandomSong)
                    PhoneActionChip(Icons.Rounded.Replay, "重唱", KtvColors.TextSecondary, onReplay)
                }
            }
        }

        // 5. Persistent Interactive KTV Queue directly below video
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "已点歌单 (${uiState.queue.size})",
                    color = KtvColors.GoldSoft,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "下一首：${uiState.nextEntry?.effectiveTitle ?: "暂无"}",
                    color = KtvColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 200.dp)
                )
            }

            if (uiState.queue.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("已点歌单为空，返回点歌台选歌吧", color = KtvColors.TextMuted, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(uiState.queue, key = { _, e -> e.queueId }) { idx, entry ->
                        PhoneQueueRow(
                            index = idx,
                            entry = entry,
                            isCurrent = idx == uiState.currentQueueIndex,
                            onPlayNow = { onPlayQueueIndex(idx) },
                            onMoveNext = { onMoveQueueNext(entry.queueId) },
                            onRemove = { onRemoveFromQueue(entry.queueId) }
                        )
                    }
                }
            }
        }
    }

    if (showQualityDialog) {
        Dialog(onDismissRequest = { showQualityDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 340.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(KtvColors.BgStage)
                    .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(18.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("选择清晰度", color = KtvColors.GoldSoft, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                uiState.availableQualities.forEach { q ->
                    val selected = q.qn == uiState.selectedQn
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFF211C12) else KtvColors.Surface)
                            .border(
                                width = if (selected) 1.dp else 0.5.dp,
                                color = if (selected) KtvColors.BorderHighlight else KtvColors.Hairline,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                showQualityDialog = false
                                if (!selected) onSwitchQuality(q.qn)
                            }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = q.label,
                            color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (selected) {
                            Text("当前", color = KtvColors.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                HorizontalDivider(color = KtvColors.Hairline, modifier = Modifier.padding(vertical = 2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(KtvColors.SurfaceElevated)
                        .clickable { showQualityDialog = false }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("取消", color = KtvColors.TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun PhoneTransportTile(
    icon: ImageVector,
    label: String,
    highlight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (highlight) Color(0xFF211C12) else KtvColors.Surface)
            .border(
                width = 0.5.dp,
                color = if (highlight) KtvColors.BorderHighlight else KtvColors.Hairline,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlight) KtvColors.GoldSoft else KtvColors.TextPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = if (highlight) KtvColors.GoldSoft else KtvColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
internal fun PhoneActionChip(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(KtvColors.Surface)
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
internal fun PhoneFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) Color(0xFF211C12) else KtvColors.Surface)
            .border(
                width = if (selected) 1.dp else 0.5.dp,
                color = if (selected) KtvColors.BorderHighlight else KtvColors.Hairline,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
internal fun PhoneIconPill(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(KtvColors.Surface)
            .border(0.5.dp, KtvColors.Hairline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = KtvColors.TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
internal fun PhoneCompactSquareAction(
    icon: ImageVector,
    tint: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(KtvColors.SurfaceElevated)
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}
