package com.biliktv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalContext
import com.biliktv.util.PlaylistShareCodec
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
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
import com.biliktv.ui.theme.WindowBreakpoint
import com.biliktv.ui.theme.rememberIsPhoneLandscape
import com.biliktv.ui.theme.rememberIsPhonePortrait
import com.biliktv.ui.theme.rememberWindowBreakpoint

@Composable
fun FolderSelectionScreen(
    uiState: KtvUiState,
    onSelectFolder: (FavFolder) -> Unit,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onLogout: () -> Unit,
    onImportPlaylist: (String, List<Long>, (Result<Int>) -> Unit) -> Unit
) {
    val isPhonePortrait = rememberIsPhonePortrait()
    val isPhoneLandscape = rememberIsPhoneLandscape()
    val breakpoint = rememberWindowBreakpoint()
    val isCompact = breakpoint == WindowBreakpoint.COMPACT
    val isMedium = breakpoint == WindowBreakpoint.MEDIUM
    val gridColumns = when (breakpoint) {
        WindowBreakpoint.COMPACT -> 1
        WindowBreakpoint.MEDIUM -> 2
        WindowBreakpoint.EXPANDED -> 3
    }
    val horizontalPad = if (isCompact) 16.dp else if (isMedium) 24.dp else 52.dp
    val verticalPad = if (isCompact) 14.dp else if (isMedium) 18.dp else 34.dp
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    if (showImportDialog) {
        ImportPlaylistDialog(
            onDismiss = { showImportDialog = false },
            onImport = { title, aids, cb ->
                onImportPlaylist(title, aids, cb)
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = KtvColors.Surface,
            titleContentColor = KtvColors.TextPrimary,
            textContentColor = KtvColors.TextSecondary,
            title = { Text("切换账号") },
            text = { Text("确定要退出当前账号并重新登录吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text("确认退出", color = KtvColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("取消", color = KtvColors.TextSecondary)
                }
            }
        )
    }

    if (isPhonePortrait) {
        PhoneFolderSelectionContent(
            uiState = uiState,
            onSelectFolder = onSelectFolder,
            onRefreshFolders = onRefreshFolders,
            onOpenUpdate = onOpenUpdate,
            onOpenImport = { showImportDialog = true },
            onRequestLogout = { showLogoutConfirm = true }
        )
        return
    }
    if (isPhoneLandscape) {
        PhoneLandscapeFolderContent(
            uiState = uiState,
            onSelectFolder = onSelectFolder,
            onRefreshFolders = onRefreshFolders,
            onOpenUpdate = onOpenUpdate,
            onOpenImport = { showImportDialog = true },
            onRequestLogout = { showLogoutConfirm = true }
        )
        return
    }
    val titleSize = if (isCompact) 19.sp else if (isMedium) 22.sp else 26.sp
    val mascotSize = if (isCompact) 36.dp else if (isMedium) 40.dp else 48.dp

    AnimeStageBackdrop(
        backgroundResId = R.drawable.bg_anime_idol_lounge,
        scrimLeftAlpha = 0.80f,
        scrimRightAlpha = 0.62f
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = horizontalPad, vertical = verticalPad)
        ) {
            if (isCompact) {
                // 手机竖屏：标题与操作分两行，避免横向溢出
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BiliTvMascotIcon(size = mascotSize)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "BiliKTV",
                        fontSize = titleSize,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.TextPrimary
                    )
                }
                Spacer(Modifier.height(10.dp))
                FolderActionRow(
                    uiState = uiState,
                    compact = true,
                    onRefreshFolders = onRefreshFolders,
                    onOpenUpdate = onOpenUpdate,
                    onLogout = { showLogoutConfirm = true },
                onOpenImport = { showImportDialog = true }
                )
            } else {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiliTvMascotIcon(size = mascotSize)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "BiliKTV",
                            fontSize = titleSize,
                            fontWeight = FontWeight.Bold,
                            color = KtvColors.TextPrimary
                        )
                    }

                    FolderActionRow(
                        uiState = uiState,
                        compact = false,
                        onRefreshFolders = onRefreshFolders,
                        onOpenUpdate = onOpenUpdate,
                        onLogout = { showLogoutConfirm = true },
                onOpenImport = { showImportDialog = true }
                    )
                }
            }

            Spacer(Modifier.height(if (isCompact) 14.dp else 24.dp))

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
                                .height(if (isCompact) 14.dp else 18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(KtvColors.Gold)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "选择点歌曲库",
                            color = KtvColors.TextPrimary,
                            fontSize = if (isCompact) 15.sp else 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = if (isCompact) {
                            "共 ${uiState.folders.size} 个曲库"
                        } else {
                            "共 ${uiState.folders.size} 个收藏夹与合集 · 按确定键进入"
                        },
                        color = KtvColors.TextMuted,
                        fontSize = if (isCompact) 12.sp else 13.sp
                    )
                }
                Spacer(Modifier.height(if (isCompact) 10.dp else 18.dp))
            }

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
                                shape = RoundedCornerShape(50),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                Text("重新加载", color = KtvColors.GoldSoft, fontSize = 16.sp)
                            }
                        }
                    }

                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 20.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 20.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(
                                items = uiState.folders.sortedByDescending {
                                    it.title.equals("KTV", ignoreCase = true)
                                },
                                key = { "${it.sourceType.code}_${it.id}" }
                            ) { folder ->
                                FolderCard(
                                    folder = folder,
                                    isLastSelected = uiState.currentFolder?.id == folder.id,
                                    compact = isCompact,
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
private fun FolderActionRow(
    uiState: KtvUiState,
    compact: Boolean,
    onRefreshFolders: () -> Unit,
    onOpenUpdate: () -> Unit,
    onLogout: () -> Unit,
    onOpenImport: () -> Unit
) {
    Row(
        modifier = if (compact) Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()) else Modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val user = uiState.userInfo
        if (user != null && !compact) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(KtvColors.Surface)
                    .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(50))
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

        val actionFontSize = if (compact) 12.sp else 14.sp
        val iconSize = if (compact) 15.dp else 18.dp
        val actionVPad = if (compact) 7.dp else 10.dp

        KtvFocusableSurface(
            onClick = onRefreshFolders,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp, vertical = actionVPad)
        ) { isFocused ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(Modifier.width(6.dp))
                Text("刷新", color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary, fontSize = actionFontSize)
            }
        }

        Spacer(Modifier.width(if (compact) 8.dp else 10.dp))

        KtvFocusableSurface(
            onClick = onOpenUpdate,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp, vertical = actionVPad)
        ) { isFocused ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(Modifier.width(6.dp))
                Text("检查更新", color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary, fontSize = actionFontSize)
            }
        }

        Spacer(Modifier.width(if (compact) 8.dp else 10.dp))

        KtvFocusableSurface(
            onClick = onOpenImport,
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp, vertical = actionVPad)
        ) { isFocused ->
            Text(
                "导入歌单",
                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                fontSize = actionFontSize
            )
        }

        Spacer(Modifier.width(if (compact) 8.dp else 10.dp))

        KtvFocusableSurface(
            onClick = onLogout,
            shape = RoundedCornerShape(50),
            focusBorderColor = KtvColors.Danger,
            contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 16.dp, vertical = actionVPad)
        ) { isFocused ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = if (isFocused) KtvColors.Danger else KtvColors.TextSecondary,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "切换账号",
                    color = if (isFocused) KtvColors.Danger else KtvColors.TextSecondary,
                    fontSize = actionFontSize
                )
            }
        }
    }
}

@Composable
private fun FolderCard(
    folder: FavFolder,
    isLastSelected: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    val cardHeight = if (compact) 112.dp else 162.dp
    val coverWidth = if (compact) 104.dp else 156.dp
    val coverHeight = if (compact) 84.dp else 130.dp

    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(if (compact) 14.dp else 18.dp),
        containerColor = KtvColors.Surface,
        focusedContainerColor = KtvColors.SurfaceFocused,
        selected = isLastSelected,
        selectedBorderColor = KtvColors.BorderHighlight,
        focusedScale = 1.03f,
        contentPadding = PaddingValues(if (compact) 10.dp else 16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
    ) { isFocused ->
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(coverWidth)
                    .height(coverHeight)
                    .clip(RoundedCornerShape(12.dp))
                    .background(KtvColors.BgDeep)
                    .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                val covers = folder.previewCovers
                if (covers.size >= 2) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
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
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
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
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(Modifier.width(if (compact) 12.dp else 16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(vertical = if (compact) 2.dp else 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = folder.title,
                        color = if (isFocused) KtvColors.GoldSoft else KtvColors.TextPrimary,
                        fontSize = if (compact) 15.sp else 19.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(if (compact) 6.dp else 8.dp))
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
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = sourceLabel,
                                color = KtvColors.TextSecondary,
                                fontSize = if (compact) 10.sp else 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (isLastSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(KtvColors.GoldMuted)
                                    .border(0.5.dp, KtvColors.BorderHighlight, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "上次使用",
                                    color = KtvColors.GoldSoft,
                                    fontSize = if (compact) 10.sp else 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LibraryMusic,
                            contentDescription = null,
                            tint = if (isFocused) KtvColors.Gold else KtvColors.TextMuted,
                            modifier = Modifier.size(if (compact) 13.dp else 15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "${folder.mediaCount} 首曲目",
                            color = if (isFocused) KtvColors.GoldSoft else KtvColors.TextSecondary,
                            fontSize = if (compact) 12.sp else 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    if (!compact && isFocused) {
                        Text(
                            text = "进入 →",
                            color = KtvColors.Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportPlaylistDialog(
    onDismiss: () -> Unit,
    onImport: (String, List<Long>, (Result<Int>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var linkInput by remember { mutableStateOf("") }
    var isImporting by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val src = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                    decoder.isMutableRequired = true
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            val decoded = PlaylistShareCodec.decodeFromBitmap(bitmap)
            if (decoded != null && PlaylistShareCodec.decode(decoded) != null) {
                linkInput = decoded
                statusText = "已识别二维码，点击下方导入"
            } else {
                statusText = "未识别到有效的 BiliKTV 歌单二维码"
            }
        }.onFailure {
            statusText = "读取图片失败: ${it.message}"
        }
    }

    val cameraScanner = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap == null) return@rememberLauncherForActivityResult
        val decoded = PlaylistShareCodec.decodeFromBitmap(bitmap)
        if (decoded != null && PlaylistShareCodec.decode(decoded) != null) {
            linkInput = decoded
            statusText = "已识别二维码，点击下方导入"
        } else {
            statusText = "未识别到有效的 BiliKTV 歌单二维码"
        }
    }

    val parsed = remember(linkInput) { PlaylistShareCodec.decode(linkInput) }

    AlertDialog(
        onDismissRequest = { if (!isImporting) onDismiss() },
        containerColor = KtvColors.Surface,
        titleContentColor = KtvColors.TextPrimary,
        textContentColor = KtvColors.TextSecondary,
        title = { Text("导入分享歌单") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { linkInput = it },
                    label = { Text("粘贴分享链接 (biliktv://share?...)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KtvColors.Gold,
                        unfocusedBorderColor = KtvColors.Hairline,
                        focusedTextColor = KtvColors.TextPrimary,
                        unfocusedTextColor = KtvColors.TextPrimary,
                        focusedLabelColor = KtvColors.Gold,
                        unfocusedLabelColor = KtvColors.TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KtvFocusableSurface(
                        onClick = { if (!isImporting) cameraScanner.launch(null) },
                        shape = RoundedCornerShape(8.dp),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "拍照扫码",
                                color = KtvColors.Gold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    KtvFocusableSurface(
                        onClick = { if (!isImporting) imagePicker.launch("image/*") },
                        shape = RoundedCornerShape(8.dp),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "相册选图",
                                color = KtvColors.Gold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                if (parsed != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "歌单「${parsed.title}」· 共 ${parsed.aids.size} 首",
                        color = KtvColors.TextPrimary,
                        fontSize = 12.sp
                    )
                }
                if (statusText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = statusText.orEmpty(),
                        color = KtvColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = parsed != null && !isImporting,
                onClick = {
                    val target = parsed ?: return@TextButton
                    isImporting = true
                    statusText = "正在B站创建收藏夹并导入..."
                    onImport(target.title, target.aids) { result ->
                        isImporting = false
                        result.onSuccess { count ->
                            Toast.makeText(
                                context,
                                "已创建收藏夹「${target.title}」并导入 $count 首歌曲",
                                Toast.LENGTH_LONG
                            ).show()
                            onDismiss()
                        }.onFailure { err ->
                            statusText = "导入失败: ${err.message}"
                        }
                    }
                }
            ) {
                Text(
                    if (isImporting) "导入中..." else "导入到B站收藏夹",
                    color = if (parsed != null && !isImporting) KtvColors.Gold else KtvColors.TextMuted
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !isImporting, onClick = onDismiss) {
                Text("取消", color = KtvColors.TextSecondary)
            }
        }
    )
}
