package com.biliktv.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.biliktv.R
import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.KtvSongItem
import com.biliktv.ui.HallSection
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvImageStageBackdrop
import com.biliktv.ui.theme.TheaterBackdrop

@Composable
internal fun PhoneLandscapeFolderContent(
    uiState: KtvUiState,
    onSelectFolder: (FavFolder) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onOpenImport: () -> Unit,
    onRequestLogout: () -> Unit
) {
    TheaterBackdrop {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            val columns = if (maxWidth >= 780.dp) 3 else 2

            Column(modifier = Modifier.fillMaxSize()) {
                // Single compact top bar with safe horizontal scroll on action pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiliTvMascotIcon(size = 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "BiliKTV",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = KtvColors.TextPrimary
                        )
                        val user = uiState.userInfo
                        if (user != null) {
                            Spacer(Modifier.width(10.dp))
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(KtvColors.Surface)
                                    .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
                                    .padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = user.face,
                                    contentDescription = user.uname,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = user.uname,
                                    color = KtvColors.TextPrimary,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 110.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PhoneActionChip(Icons.Rounded.Refresh, "刷新", KtvColors.GoldSoft, onRefreshFolders)
                        PhoneActionChip(Icons.Rounded.LibraryMusic, "导入歌单", KtvColors.TextPrimary, onOpenImport)
                        PhoneActionChip(Icons.Rounded.SystemUpdate, "更新", KtvColors.TextPrimary, onOpenUpdate)
                        PhoneActionChip(Icons.AutoMirrored.Rounded.Logout, "换号", KtvColors.TextSecondary, onRequestLogout)
                    }
                }

                Spacer(Modifier.height(10.dp))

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
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(KtvColors.Gold)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "选择点歌曲库",
                                color = KtvColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "共 ${uiState.folders.size} 个曲库",
                            color = KtvColors.TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        uiState.isLoadingFolders -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = KtvColors.Gold)
                                Spacer(Modifier.height(10.dp))
                                Text("正在读取 B站收藏夹列表...", color = KtvColors.TextSecondary, fontSize = 14.sp)
                            }
                        }

                        !uiState.folderError.isNullOrBlank() && uiState.folders.isEmpty() -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(uiState.folderError, color = KtvColors.Danger, fontSize = 15.sp)
                                Spacer(Modifier.height(10.dp))
                                PhoneActionChip(Icons.Rounded.Refresh, "重新加载", KtvColors.GoldSoft, onRefreshFolders)
                            }
                        }

                        else -> {
                            val sortedFolders = remember(uiState.folders) {
                                uiState.folders.sortedByDescending {
                                    it.title.equals("KTV", ignoreCase = true)
                                }
                            }
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(columns),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(bottom = 8.dp),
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
}

@Composable
internal fun PhoneLandscapeKtvHallContent(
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
    onReplay: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    var showArtistSheet by remember { mutableStateOf(false) }

    KtvImageStageBackdrop(backgroundResId = R.drawable.bg_anime_ktv_stage) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val usableW = maxWidth
            val gridColumns = if (usableW >= 740.dp) 2 else 1

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // 1. Slim Top Bar (40dp) leaving maximum vertical room for song browsing
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        BiliTvMascotIcon(size = 28.dp)
                        Spacer(Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(KtvColors.Surface)
                                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
                                .clickable(onClick = onSwitchFolder)
                                .padding(start = 10.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = KtvColors.GoldSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = uiState.currentFolder?.title ?: "切换曲库",
                                color = KtvColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 130.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = KtvColors.TextMuted,
                                modifier = Modifier.size(15.dp)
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
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PhoneActionChip(Icons.Rounded.Shuffle, "随机", KtvColors.GoldSoft, onRandomSong)
                        PhoneActionChip(Icons.AutoMirrored.Rounded.PlaylistPlay, "全连播", KtvColors.TextPrimary, onPlayAllFiltered)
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
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        PhoneIconPill(Icons.Rounded.Share, "分享歌单", onOpenShare)
                        PhoneIconPill(Icons.Rounded.SystemUpdate, "检查更新", onOpenUpdate)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 2. Body: Scrollable Compact Left Rail + Main Content Stage
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    // Compact Left Rail (scrollable so nothing ever clips on 340dp tall phones)
                    Column(
                        modifier = Modifier
                            .width(126.dp)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xC8090C14))
                            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        LandscapeRailItem(
                            icon = Icons.Rounded.LibraryMusic,
                            label = "全部金曲",
                            badge = "${uiState.songs.size}",
                            selected = uiState.hallSection == HallSection.ALL_SONGS,
                            onClick = { onSelectSection(HallSection.ALL_SONGS) }
                        )
                        LandscapeRailItem(
                            icon = Icons.Rounded.Dialpad,
                            label = "拼音点歌",
                            badge = uiState.pinyinQuery.takeIf { it.isNotEmpty() },
                            selected = uiState.hallSection == HallSection.PINYIN_SEARCH,
                            onClick = { onSelectSection(HallSection.PINYIN_SEARCH) }
                        )
                        LandscapeRailItem(
                            icon = Icons.Rounded.PersonSearch,
                            label = "歌手/UP",
                            selected = uiState.hallSection == HallSection.ARTIST_FILTER,
                            onClick = { onSelectSection(HallSection.ARTIST_FILTER) }
                        )
                        LandscapeRailItem(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            label = "已点歌单",
                            badge = "${uiState.queue.size}",
                            selected = uiState.hallSection == HallSection.QUEUE_LIST,
                            onClick = { onSelectSection(HallSection.QUEUE_LIST) }
                        )
                        HorizontalDivider(color = KtvColors.Hairline, modifier = Modifier.padding(vertical = 2.dp))
                        LandscapeRailItem(
                            icon = Icons.Rounded.Refresh,
                            label = "刷新曲库",
                            selected = false,
                            onClick = onReloadFolder
                        )
                    }

                    Spacer(Modifier.width(10.dp))

                    // Right Main Stage
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x6E080B12))
                            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        when {
                            uiState.songs.isEmpty() && uiState.isLoadingSongs -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = KtvColors.Gold)
                                    Spacer(Modifier.height(10.dp))
                                    Text("正在加载收藏夹曲库...", color = KtvColors.TextSecondary, fontSize = 14.sp)
                                }
                            }

                            uiState.songs.isEmpty() && !uiState.songsError.isNullOrBlank() -> {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(uiState.songsError, color = KtvColors.Danger, fontSize = 14.sp)
                                    Spacer(Modifier.height(10.dp))
                                    PhoneActionChip(Icons.Rounded.Refresh, "重新加载", KtvColors.GoldSoft, onReloadFolder)
                                }
                            }

                            uiState.hallSection == HallSection.QUEUE_LIST -> {
                                PhoneLandscapeQueueStage(
                                    uiState = uiState,
                                    columns = gridColumns,
                                    onPlayQueueIndex = onPlayQueueIndex,
                                    onMoveQueueNext = onMoveQueueNext,
                                    onRemoveFromQueue = onRemoveFromQueue,
                                    onClearQueue = onClearQueue,
                                    onCycleLoopMode = onCycleLoopMode
                                )
                            }

                            uiState.hallSection == HallSection.PINYIN_SEARCH -> {
                                PhoneLandscapePinyinStage(
                                    query = uiState.pinyinQuery,
                                    songs = filteredSongs,
                                    queuedBvidCounts = queuedBvidCounts,
                                    clickPlaysImmediately = clickPlaysImmediately,
                                    onAppendChar = onAppendPinyin,
                                    onBackspace = onBackspacePinyin,
                                    onClear = onClearPinyin,
                                    onSongClick = onSongClick,
                                    onSongMoreClick = onSongMoreClick
                                )
                            }

                            uiState.hallSection == HallSection.ARTIST_FILTER -> {
                                PhoneLandscapeArtistStage(
                                    artists = artistGroups,
                                    selectedArtist = uiState.selectedArtist,
                                    songs = filteredSongs,
                                    queuedBvidCounts = queuedBvidCounts,
                                    clickPlaysImmediately = clickPlaysImmediately,
                                    onSelectArtist = onSelectArtist,
                                    onOpenAllArtists = { showArtistSheet = true },
                                    onSongClick = onSongClick,
                                    onSongMoreClick = onSongMoreClick
                                )
                            }

                            else -> {
                                PhoneLandscapeAllSongsStage(
                                    songs = filteredSongs,
                                    columns = gridColumns,
                                    queuedBvidCounts = queuedBvidCounts,
                                    clickPlaysImmediately = clickPlaysImmediately,
                                    onSongClick = onSongClick,
                                    onSongMoreClick = onSongMoreClick
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // 3. Slim Bottom Mini-Player Bar (44dp)
                PhoneLandscapeMiniPlayer(
                    uiState = uiState,
                    isPlaying = isPlaying,
                    onTogglePlayPause = onTogglePlayPause,
                    onReplay = onReplay,
                    onNextSong = onNextSong,
                    onOpenFullscreen = onOpenFullscreen
                )
            }

            // Toast Notification
            AnimatedVisibility(
                visible = !uiState.toastMessage.isNullOrBlank(),
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 58.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xF5141822))
                        .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 7.dp),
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
                        fontSize = 12.sp,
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
private fun LandscapeRailItem(
    icon: ImageVector,
    label: String,
    badge: String? = null,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) Color(0xFF1D2231) else Color.Transparent)
            .border(
                width = if (selected) 0.5.dp else 0.dp,
                color = if (selected) KtvColors.BorderHighlight else Color.Transparent,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) KtvColors.GoldSoft else KtvColors.TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!badge.isNullOrBlank()) {
            Spacer(Modifier.width(4.dp))
            Text(
                text = badge,
                color = if (selected) KtvColors.Gold else KtvColors.TextMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun PhoneLandscapeAllSongsStage(
    songs: List<KtvSongItem>,
    columns: Int,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "全部金曲 · ${songs.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (clickPlaysImmediately) "点击即唱 · 长按更多" else "点击点歌 · 长按更多",
                color = KtvColors.TextSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(8.dp))
        if (songs.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("暂无歌曲", color = KtvColors.TextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 4.dp),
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
private fun PhoneLandscapePinyinStage(
    query: String,
    songs: List<KtvSongItem>,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onAppendChar: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    val keys = remember { ('A'..'Z').toList() + ('0'..'9').toList() }

    Row(modifier = Modifier.fillMaxSize()) {
        // Compact scrollable keypad designed for 320–400dp landscape heights
        Column(
            modifier = Modifier
                .width(244.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC0D111A))
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KtvColors.BgDeep)
                        .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = if (query.isEmpty()) "ZJL / QT..." else query,
                        color = if (query.isEmpty()) KtvColors.TextMuted else KtvColors.GoldSoft,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KtvColors.SurfaceElevated)
                        .clickable(onClick = onBackspace),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "退格",
                        tint = KtvColors.Gold,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(KtvColors.SurfaceElevated)
                        .clickable(onClick = onClear)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("清", color = KtvColors.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(keys) { ch ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(27.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(KtvColors.SurfaceElevated)
                            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(6.dp))
                            .clickable { onAppendChar(ch) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ch.toString(),
                            color = KtvColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Text(
                text = if (query.isEmpty()) "全部歌曲 (${songs.size})" else "匹配 \"$query\" · ${songs.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            if (songs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("没有找到匹配的歌曲", color = KtvColors.TextSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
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
}

@Composable
private fun PhoneLandscapeArtistStage(
    artists: List<Pair<String, Int>>,
    selectedArtist: String?,
    songs: List<KtvSongItem>,
    queuedBvidCounts: Map<String, Int>,
    clickPlaysImmediately: Boolean,
    onSelectArtist: (String?) -> Unit,
    onOpenAllArtists: () -> Unit,
    onSongClick: (KtvSongItem) -> Unit,
    onSongMoreClick: (KtvSongItem) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .width(164.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC0D111A))
                .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "歌手 (${artists.size})",
                    color = KtvColors.GoldSoft,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "弹窗",
                    color = KtvColors.Gold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenAllArtists)
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    PhoneFilterChip(
                        label = "全部歌手",
                        selected = selectedArtist == null,
                        onClick = { onSelectArtist(null) }
                    )
                }
                items(artists, key = { it.first }) { (artist, count) ->
                    val selected = selectedArtist == artist
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) Color(0xFF211C12) else KtvColors.Surface)
                            .border(
                                width = if (selected) 0.8.dp else 0.dp,
                                color = if (selected) KtvColors.BorderHighlight else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectArtist(artist) }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = artist,
                            color = if (selected) KtvColors.GoldSoft else KtvColors.TextPrimary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$count",
                            color = if (selected) KtvColors.Gold else KtvColors.TextMuted,
                            fontSize = 10.sp,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Text(
                text = "${selectedArtist ?: "全部歌手"} · ${songs.size} 首",
                color = KtvColors.GoldSoft,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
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
private fun PhoneLandscapeQueueStage(
    uiState: KtvUiState,
    columns: Int,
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
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhoneActionChip(Icons.Rounded.Repeat, uiState.loopMode.label, KtvColors.TextPrimary, onCycleLoopMode)
                if (uiState.queue.isNotEmpty()) {
                    PhoneActionChip(Icons.Rounded.DeleteOutline, "清空", KtvColors.Danger, onClearQueue)
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (uiState.queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("当前点歌单为空，快去挑选好歌吧", color = KtvColors.TextSecondary, fontSize = 14.sp)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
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

@Composable
private fun PhoneLandscapeMiniPlayer(
    uiState: KtvUiState,
    isPlaying: Boolean,
    onTogglePlayPause: () -> Unit,
    onReplay: () -> Unit,
    onNextSong: () -> Unit,
    onOpenFullscreen: () -> Unit
) {
    val current = uiState.currentEntry
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xE60B0E16))
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp))
            .clickable(enabled = current != null, onClick = onOpenFullscreen)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(KtvColors.SurfaceElevated),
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
                Icon(Icons.Rounded.LibraryMusic, null, tint = KtvColors.TextMuted, modifier = Modifier.size(16.dp))
            }
        }

        Spacer(Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = current?.effectiveTitle ?: "尚未点歌",
                color = KtvColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (current != null) {
                    "下一首：${uiState.nextEntry?.effectiveTitle ?: "无"}"
                } else {
                    "选择歌曲开始演唱"
                },
                color = KtvColors.TextMuted,
                fontSize = 10.sp,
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
                icon = Icons.Rounded.Replay,
                tint = if (current != null) KtvColors.TextPrimary else KtvColors.TextMuted,
                contentDescription = "重唱",
                onClick = onReplay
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
                    contentDescription = "全屏MV",
                    onClick = onOpenFullscreen
                )
            }
        }
    }
}
