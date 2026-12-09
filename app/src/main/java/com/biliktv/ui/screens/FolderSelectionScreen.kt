package com.biliktv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.biliktv.R
import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.FolderSourceType
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.AnimeStageBackdrop
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface

@Composable
fun FolderSelectionScreen(
    uiState: KtvUiState,
    onSelectFolder: (FavFolder) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onLogout: () -> Unit
) {
    AnimeStageBackdrop(
        backgroundResId = R.drawable.bg_anime_idol_lounge,
        scrimLeftAlpha = 0.80f,
        scrimRightAlpha = 0.62f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 42.dp, vertical = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiliTvMascotIcon(size = 48.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "选择你的 KTV 曲库收藏夹",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = KtvColors.BiliPinkLight
                        )
                        Text(
                            text = "挑选好收藏夹后，立刻进入粉色二次元舞台点歌台 ♪",
                            fontSize = 14.sp,
                            color = KtvColors.TextSecondary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    val user = uiState.userInfo
                    if (user != null) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(KtvColors.Surface)
                                .border(1.dp, KtvColors.BiliPink.copy(alpha = 0.45f), RoundedCornerShape(50))
                                .padding(start = 6.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = user.face,
                                contentDescription = user.uname,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = user.uname,
                                color = KtvColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                    }

                    KtvFocusableSurface(
                        onClick = onRefreshFolders,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Gold else KtvColors.BiliPinkLight,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "刷新",
                                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    KtvFocusableSurface(
                        onClick = onOpenUpdate,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "检查更新",
                                color = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    KtvFocusableSurface(
                        onClick = onLogout,
                        shape = RoundedCornerShape(50),
                        focusBorderColor = KtvColors.Danger,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Danger else KtvColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "切换账号",
                                color = if (isFocused) KtvColors.Danger else KtvColors.TextSecondary,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoadingFolders -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = KtvColors.BiliPink)
                            Spacer(Modifier.height(14.dp))
                            Text("正在读取 B站收藏夹列表...", color = KtvColors.TextSecondary, fontSize = 16.sp)
                        }
                    }

                    !uiState.folderError.isNullOrBlank() && uiState.folders.isEmpty() -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(uiState.folderError, color = KtvColors.Danger, fontSize = 18.sp)
                            Spacer(Modifier.height(16.dp))
                            KtvFocusableSurface(
                                onClick = onRefreshFolders,
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                Text("重新加载", color = KtvColors.BiliPinkLight, fontSize = 16.sp)
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(
                                items = uiState.folders,
                                key = { "${it.sourceType.code}_${it.id}" }
                            ) { folder ->
                                FolderCard(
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
private fun FolderCard(
    folder: FavFolder,
    isLastSelected: Boolean,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        selected = isLastSelected,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(136.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF4B1E4E), Color(0xFF281845)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (folder.cover.isNotBlank()) {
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
                        tint = KtvColors.BiliPinkLight,
                        modifier = Modifier.size(44.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCC1E0D2A))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${folder.mediaCount} 首",
                        color = KtvColors.BiliPinkLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val tag = when {
                    folder.sourceType == FolderSourceType.SEASON -> "订阅合集"
                    folder.isCollected -> "订阅收藏夹"
                    else -> "我的收藏夹"
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (folder.isCollected) KtvColors.BiliBlue.copy(alpha = 0.22f)
                            else KtvColors.BiliPink.copy(alpha = 0.24f)
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tag,
                        color = if (folder.isCollected) KtvColors.BiliBlue else KtvColors.BiliPinkLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = folder.title,
                    color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isFocused) "按确定进入二次元点歌台 →" else "共 ${folder.mediaCount} 个视频",
                    color = if (isFocused) KtvColors.BiliBlue else KtvColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
