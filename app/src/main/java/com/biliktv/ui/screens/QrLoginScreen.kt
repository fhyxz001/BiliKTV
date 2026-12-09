package com.biliktv.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCode2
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biliktv.R
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.theme.AnimeStageBackdrop
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface

@Composable
fun QrLoginScreen(
    uiState: KtvUiState,
    onRefreshQr: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    AnimeStageBackdrop(
        backgroundResId = R.drawable.bg_anime_idol_lounge,
        scrimLeftAlpha = 0.78f,
        scrimRightAlpha = 0.56f
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 64.dp, vertical = 40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Bilibili Mascot Branding & Guide
            Column(
                modifier = Modifier.weight(1.1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiliTvMascotIcon(size = 62.dp)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "BiliKTV",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = KtvColors.BiliPinkLight
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(KtvColors.BiliPink, KtvColors.BiliBlue)
                                        )
                                    )
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "二次元点歌台",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "bilibili 收藏夹专属 · 客厅大屏应援演唱会 ♪",
                            fontSize = 15.sp,
                            color = KtvColors.BiliBlue
                        )
                    }
                }

                Spacer(Modifier.height(34.dp))

                Text(
                    text = "扫码登录 B站账号\n把你的二次元收藏夹变成专属 KTV",
                    fontSize = 28.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = KtvColors.TextPrimary
                )

                Spacer(Modifier.height(28.dp))

                StepGuideItem("1", "打开手机上的【哔哩哔哩】App")
                Spacer(Modifier.height(14.dp))
                StepGuideItem("2", "点击首页左上角或「我的」右上角扫一扫")
                Spacer(Modifier.height(14.dp))
                StepGuideItem("3", "扫描右侧二维码并确认，即可挑选收藏夹开唱")
            }

            Spacer(Modifier.width(48.dp))

            // Right: Frosted Sakura Glass QR Card
            Column(
                modifier = Modifier
                    .width(386.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xD8261336))
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(KtvColors.BiliPink, KtvColors.BiliBlue)
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode2,
                        contentDescription = null,
                        tint = KtvColors.BiliPinkLight,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "哔哩哔哩扫码登录",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.TextPrimary
                    )
                }

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .border(3.dp, KtvColors.BiliPinkLight.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = uiState.qrBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Bilibili Login QR Code",
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        CircularProgressIndicator(color = KtvColors.BiliPink)
                    }

                    if (uiState.isQrExpired) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xDD1A0C26)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "二维码已失效\n请点击下方刷新",
                                color = KtvColors.BiliPinkLight,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = uiState.qrStatusText,
                    color = if (uiState.isQrExpired) KtvColors.Danger else KtvColors.Gold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                if (!uiState.qrError.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = uiState.qrError,
                        color = KtvColors.TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KtvFocusableSurface(
                        onClick = onRefreshQr,
                        shape = RoundedCornerShape(50),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Gold else KtvColors.BiliPinkLight,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "刷新二维码",
                                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    KtvFocusableSurface(
                        onClick = onOpenUpdate,
                        shape = RoundedCornerShape(50),
                        containerColor = KtvColors.SurfaceElevated,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    ) { isFocused ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = null,
                                tint = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "检查更新",
                                color = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepGuideItem(step: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(KtvColors.BiliPink.copy(alpha = 0.28f))
                .border(1.5.dp, KtvColors.BiliPinkLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                color = KtvColors.SakuraTint,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = KtvColors.TextSecondary,
            fontSize = 17.sp
        )
    }
}
