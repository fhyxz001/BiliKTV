package com.biliktv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.biliktv.data.api.BiliSessionStore
import com.biliktv.ui.UpdateDialogState
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface

@Composable
fun UpdateDialog(
    state: UpdateDialogState,
    onDismiss: () -> Unit,
    onToggleProxy: (Boolean) -> Unit,
    onProxyAddressChange: (String) -> Unit,
    onResetDefaultProxy: () -> Unit,
    onCheckLatest: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onInstallDownloaded: () -> Unit
) {
    if (!state.visible) return

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .width(580.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(KtvColors.BgStage)
                .border(1.5.dp, KtvColors.Gold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = KtvColors.Gold,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "软件在线更新",
                        color = KtvColors.Gold,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(KtvColors.Surface)
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "当前版本 v${state.currentVersion}",
                        color = KtvColors.NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // LAN Proxy Acceleration Config Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(KtvColors.Surface)
                    .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Router,
                            contentDescription = null,
                            tint = KtvColors.NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "局域网代理加速（仅用于更新）",
                            color = KtvColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    KtvFocusableSurface(
                        onClick = { onToggleProxy(!state.proxyEnabled) },
                        shape = RoundedCornerShape(8.dp),
                        containerColor = if (state.proxyEnabled) {
                            KtvColors.Success.copy(alpha = 0.22f)
                        } else {
                            KtvColors.SurfaceElevated
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (state.proxyEnabled) "已开启" else "已关闭",
                            color = if (state.proxyEnabled) KtvColors.Success else KtvColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = state.proxyAddress,
                        onValueChange = onProxyAddressChange,
                        enabled = state.proxyEnabled && !state.isChecking && !state.isDownloading,
                        singleLine = true,
                        label = { Text("HTTP 代理地址 (IP:端口)", fontSize = 12.sp) },
                        placeholder = { Text(BiliSessionStore.DEFAULT_UPDATE_PROXY) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = KtvColors.Gold,
                            unfocusedBorderColor = Color(0x44FFFFFF),
                            focusedTextColor = KtvColors.TextPrimary,
                            unfocusedTextColor = KtvColors.TextPrimary,
                            disabledTextColor = KtvColors.TextMuted,
                            focusedLabelColor = KtvColors.Gold,
                            unfocusedLabelColor = KtvColors.TextSecondary
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(10.dp))

                    KtvFocusableSurface(
                        onClick = onResetDefaultProxy,
                        shape = RoundedCornerShape(10.dp),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "默认地址",
                            color = KtvColors.Gold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Check / Download Status Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x880C1022))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                when {
                    state.isChecking -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = KtvColors.Gold,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = state.statusMessage ?: "正在从 GitHub 获取最新版本...",
                                color = KtvColors.TextPrimary,
                                fontSize = 14.sp
                            )
                        }
                    }

                    state.isDownloading -> {
                        Text(
                            text = state.statusMessage ?: "正在下载更新包...",
                            color = KtvColors.Gold,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        val progress = if (state.totalBytes > 0L) {
                            (state.downloadedBytes.toFloat() / state.totalBytes.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        if (state.totalBytes > 0L) {
                            LinearProgressIndicator(
                                progress = { progress },
                                color = KtvColors.NeonPink,
                                trackColor = Color(0x33FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            val dlMb = state.downloadedBytes / (1024f * 1024f)
                            val totalMb = state.totalBytes / (1024f * 1024f)
                            Text(
                                text = "已下载 %.2f MB / %.2f MB (%d%%)".format(
                                    dlMb,
                                    totalMb,
                                    (progress * 100).toInt()
                                ),
                                color = KtvColors.NeonCyan,
                                fontSize = 12.sp
                            )
                        } else {
                            LinearProgressIndicator(
                                color = KtvColors.NeonPink,
                                trackColor = Color(0x33FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            val dlMb = state.downloadedBytes / (1024f * 1024f)
                            Text(
                                text = "已下载 %.2f MB...".format(dlMb),
                                color = KtvColors.NeonCyan,
                                fontSize = 12.sp
                            )
                        }
                    }

                    !state.errorMessage.isNullOrBlank() -> {
                        Text(
                            text = state.errorMessage,
                            color = KtvColors.Danger,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (state.proxyEnabled) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "提示：若代理不可用，可点击上方「已开启」关闭代理或调整地址后重试。",
                                color = KtvColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }

                    state.latestInfo != null -> {
                        val info = state.latestInfo
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (info.hasNewVersion) KtvColors.Gold else KtvColors.Success,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = state.statusMessage ?: "最新版本：v${info.displayVersion}",
                                color = if (info.hasNewVersion) KtvColors.Gold else KtvColors.Success,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Release 标签：${info.tagName}  ·  文件：${info.apkFileName}",
                            color = KtvColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    else -> {
                        Text(
                            text = "点击下方「检查最新」从 GitHub Releases 页面获取最新安装包。",
                            color = KtvColors.TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                KtvFocusableSurface(
                    onClick = onCheckLatest,
                    shape = RoundedCornerShape(10.dp),
                    containerColor = KtvColors.SurfaceElevated,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = KtvColors.NeonCyan,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "检查最新",
                            color = KtvColors.NeonCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (state.latestInfo != null && !state.isDownloading) {
                    Spacer(Modifier.width(10.dp))
                    KtvFocusableSurface(
                        onClick = onDownloadAndInstall,
                        shape = RoundedCornerShape(10.dp),
                        containerColor = KtvColors.NeonPink.copy(alpha = 0.28f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = KtvColors.Gold,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (state.latestInfo.hasNewVersion) "下载并更新" else "下载最新包",
                                color = KtvColors.Gold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!state.downloadedApkPath.isNullOrBlank() && !state.isDownloading) {
                    Spacer(Modifier.width(10.dp))
                    KtvFocusableSurface(
                        onClick = onInstallDownloaded,
                        shape = RoundedCornerShape(10.dp),
                        containerColor = KtvColors.Success.copy(alpha = 0.24f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = "立即安装",
                            color = KtvColors.Success,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(10.dp))

                KtvFocusableSurface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    containerColor = KtvColors.Surface,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "关闭",
                        color = KtvColors.TextSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
