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
import androidx.compose.material.icons.rounded.FolderSpecial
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
import com.biliktv.data.model.FavFolder
import com.biliktv.data.model.FolderSourceType
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.ui.theme.KtvStageBackgroundBrush

@Composable
fun FolderSelectionScreen(
    uiState: KtvUiState,
    onSelectFolder: (FavFolder) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KtvStageBackgroundBrush)
            .padding(horizontal = 42.dp, vertical = 28.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(KtvColors.NeonPink, KtvColors.Amber))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderSpecial,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "选择你的 KTV 曲库收藏夹",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.Gold
                    )
                    Text(
                        text = "选中收藏夹后，将自动载入经典 KTV 点歌界面",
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
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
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
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) { isFocused ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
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
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) { isFocused ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = if (isFocused) KtvColors.Gold else KtvColors.NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "检查更新",
                            color = if (isFocused) KtvColors.Gold else KtvColors.NeonCyan,
                            fontSize = 14.sp
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                KtvFocusableSurface(
                    onClick = onLogout,
                    shape = RoundedCornerShape(12.dp),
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
                        CircularProgressIndicator(color = KtvColors.Gold)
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
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text("重新加载", color = KtvColors.Gold, fontSize = 16.sp)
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

@Composable
private fun FolderCard(
    folder: FavFolder,
    isLastSelected: Boolean,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        selected = isLastSelected,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(134.dp)
    ) { isFocused ->
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(126.dp)
                    .height(106.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF281D4D), Color(0xFF17274D)))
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
                        tint = KtvColors.Gold.copy(alpha = 0.85f),
                        modifier = Modifier.size(44.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xCC000000))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${folder.mediaCount} 首",
                        color = KtvColors.Gold,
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
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (folder.isCollected) KtvColors.NeonCyan.copy(alpha = 0.16f)
                            else KtvColors.NeonPink.copy(alpha = 0.2f)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = tag,
                        color = if (folder.isCollected) KtvColors.NeonCyan else KtvColors.NeonPink,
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
                    text = if (isFocused) "按确定键进入点歌台 →" else "共 ${folder.mediaCount} 个视频",
                    color = if (isFocused) KtvColors.NeonCyan else KtvColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}
