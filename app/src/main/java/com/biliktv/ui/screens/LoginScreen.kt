package com.biliktv.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sms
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biliktv.R
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.LoginMethod
import com.biliktv.ui.SmsInputField
import com.biliktv.ui.theme.AnimeStageBackdrop
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.ui.theme.WindowBreakpoint
import com.biliktv.ui.theme.rememberWindowBreakpoint

/**
 * 登录页：支持「B站扫码登录」与「手机号 + 短信验证码登录」两种方式。
 * 响应式适配：
 * - COMPACT  手机竖屏：上下堆叠 + 可滚动
 * - MEDIUM   手机横屏 / 小平板：双栏紧凑版（卡片超高可滚动）
 * - EXPANDED 平板横屏 / TV：原始大屏双栏版
 */
@Composable
fun LoginScreen(
    uiState: KtvUiState,
    onSelectLoginMethod: (LoginMethod) -> Unit,
    onRefreshQr: () -> Unit,
    onAppendSmsDigit: (Char) -> Unit,
    onBackspaceSmsDigit: () -> Unit,
    onClearSmsField: () -> Unit,
    onSelectSmsField: (SmsInputField) -> Unit,
    onSendSmsCode: () -> Unit,
    onSubmitSmsLogin: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    val breakpoint = rememberWindowBreakpoint()
    val isPhoneLogin = uiState.loginMethod == LoginMethod.APP_AUTH

    AnimeStageBackdrop(
        backgroundResId = R.drawable.bg_anime_idol_lounge,
        scrimLeftAlpha = 0.78f,
        scrimRightAlpha = 0.56f
    ) {
        if (breakpoint == WindowBreakpoint.COMPACT) {
            // 手机竖屏：纵向堆叠，整体可滚动
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CompactBrandRow()
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (isPhoneLogin) "哔哩哔哩 App 授权登录" else "扫码登录 B站账号",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = KtvColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isPhoneLogin) "跳转哔哩哔哩 App 确认授权即可登录" else "把你的收藏夹变成专属 KTV",
                    fontSize = 12.sp,
                    color = KtvColors.BiliBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))

                LoginMethodCard(
                    uiState = uiState,
                    qrSize = 176.dp,
                    compact = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp),
                    onSelectLoginMethod = onSelectLoginMethod,
                    onRefreshQr = onRefreshQr,
                    onAppendSmsDigit = onAppendSmsDigit,
                    onBackspaceSmsDigit = onBackspaceSmsDigit,
                    onClearSmsField = onClearSmsField,
                    onSelectSmsField = onSelectSmsField,
                    onSendSmsCode = onSendSmsCode,
                    onSubmitSmsLogin = onSubmitSmsLogin,
                    onOpenUpdate = onOpenUpdate
                )

                Spacer(Modifier.height(16.dp))
                CompactGuideList(isPhoneLogin = isPhoneLogin)
            }
        } else {
            // 手机横屏 / 平板 / TV：左右双栏
            val isMedium = breakpoint == WindowBreakpoint.MEDIUM
            val horizontalPad = if (isMedium) 28.dp else 64.dp
            val verticalPad = if (isMedium) 20.dp else 40.dp
            val cardWidth = if (isMedium) 350.dp else 386.dp
            val qrSize = if (isMedium) 204.dp else 240.dp
            val mascotSize = if (isMedium) 46.dp else 62.dp
            val brandSize = if (isMedium) 28.sp else 38.sp
            val titleSize = if (isMedium) 21.sp else 28.sp
            val titleLineHeight = if (isMedium) 30.sp else 40.sp
            val stepTextSize = if (isMedium) 13 else 17
            val stepBadgeSize = if (isMedium) 26.dp else 32.dp
            val sectionGap = if (isMedium) 18.dp else 34.dp
            val stepGap = if (isMedium) 10.dp else 14.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Bilibili Mascot Branding & Guide
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiliTvMascotIcon(size = mascotSize)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "BiliKTV",
                                    fontSize = brandSize,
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
                                fontSize = 13.sp,
                                color = KtvColors.BiliBlue
                            )
                        }
                    }

                    Spacer(Modifier.height(sectionGap))

                    Text(
                        text = if (isPhoneLogin) {
                            "手机号验证码登录\n遥控器方向键也能输入手机号"
                        } else {
                            "扫码登录 B站账号\n把你的二次元收藏夹变成专属 KTV"
                        },
                        fontSize = titleSize,
                        lineHeight = titleLineHeight,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.TextPrimary
                    )

                    Spacer(Modifier.height(if (isMedium) 16.dp else 28.dp))

                    if (isPhoneLogin) {
                        StepGuideItem("1", "方向键移动到手机号框，按数字键输入 11 位号码", stepTextSize, stepBadgeSize)
                        Spacer(Modifier.height(stepGap))
                        StepGuideItem("2", "点击【获取验证码】，输入手机收到的 6 位短信验证码", stepTextSize, stepBadgeSize)
                        Spacer(Modifier.height(stepGap))
                        StepGuideItem("3", "验证通过后自动登录，挑选收藏夹开唱", stepTextSize, stepBadgeSize)
                        Spacer(Modifier.height(if (isMedium) 12.dp else 20.dp))
                        Text(
                            text = "提示：若 B站要求人机验证无法下发短信，请切换回【扫码登录】",
                            fontSize = 12.sp,
                            color = KtvColors.TextMuted
                        )
                    } else {
                        StepGuideItem("1", "打开手机上的【哔哩哔哩】App", stepTextSize, stepBadgeSize)
                        Spacer(Modifier.height(stepGap))
                        StepGuideItem("2", "点击首页左上角或「我的」右上角扫一扫", stepTextSize, stepBadgeSize)
                        Spacer(Modifier.height(stepGap))
                        StepGuideItem("3", "扫描右侧二维码并确认，即可挑选收藏夹开唱", stepTextSize, stepBadgeSize)
                    }
                }

                Spacer(Modifier.width(if (isMedium) 20.dp else 48.dp))

                // Right: Frosted Sakura Glass Login Card
                LoginMethodCard(
                    uiState = uiState,
                    qrSize = qrSize,
                    compact = false,
                    modifier = Modifier
                        .width(cardWidth)
                        .then(
                            // 手机横屏高度有限，内容超高时允许滚动
                            if (isMedium) Modifier.verticalScroll(rememberScrollState())
                            else Modifier
                        ),
                    onSelectLoginMethod = onSelectLoginMethod,
                    onRefreshQr = onRefreshQr,
                    onAppendSmsDigit = onAppendSmsDigit,
                    onBackspaceSmsDigit = onBackspaceSmsDigit,
                    onClearSmsField = onClearSmsField,
                    onSelectSmsField = onSelectSmsField,
                    onSendSmsCode = onSendSmsCode,
                    onSubmitSmsLogin = onSubmitSmsLogin,
                    onOpenUpdate = onOpenUpdate
                )
            }
        }
    }
}

/** 登录卡片：方式切换 Tab + 扫码 / 短信面板 + 检查更新入口 */
@Composable
private fun LoginMethodCard(
    uiState: KtvUiState,
    qrSize: Dp,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onSelectLoginMethod: (LoginMethod) -> Unit,
    onRefreshQr: () -> Unit,
    onAppendSmsDigit: (Char) -> Unit,
    onBackspaceSmsDigit: () -> Unit,
    onClearSmsField: () -> Unit,
    onSelectSmsField: (SmsInputField) -> Unit,
    onSendSmsCode: () -> Unit,
    onSubmitSmsLogin: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    val isPhoneLogin = uiState.loginMethod == LoginMethod.APP_AUTH
    val cardPadding = if (compact) 16.dp else 24.dp
    val cardCorner = if (compact) 22.dp else 28.dp

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(cardCorner))
            .background(Color(0xD8261336))
            .border(
                width = if (compact) 1.5.dp else 2.dp,
                brush = Brush.linearGradient(
                    listOf(KtvColors.BiliPink, KtvColors.BiliBlue)
                ),
                shape = RoundedCornerShape(cardCorner)
            )
            .padding(cardPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Login method switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LoginMethodTab(
                method = LoginMethod.QR,
                selected = !isPhoneLogin,
                compact = compact,
                modifier = Modifier.weight(1f)
            ) { onSelectLoginMethod(LoginMethod.QR) }
            LoginMethodTab(
                method = LoginMethod.APP_AUTH,
                selected = isPhoneLogin,
                compact = compact,
                modifier = Modifier.weight(1f)
            ) { onSelectLoginMethod(LoginMethod.APP_AUTH) }
        }

        Spacer(Modifier.height(if (compact) 12.dp else 16.dp))

        if (isPhoneLogin) {
            BiliAppAuthPanel(
                uiState = uiState,
                compact = compact,
                onRefreshQr = onRefreshQr
            )
        } else {
            QrCodePanel(
                uiState = uiState,
                qrSize = qrSize,
                compact = compact,
                onRefreshQr = onRefreshQr
            )
        }

        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))
        Row(horizontalArrangement = Arrangement.Center) {
            UpdateEntryButton(compact = compact, onOpenUpdate = onOpenUpdate)
        }
    }
}

@Composable
private fun CompactBrandRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BiliTvMascotIcon(size = 42.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = "BiliKTV",
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            color = KtvColors.BiliPinkLight
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(KtvColors.BiliPink, KtvColors.BiliBlue)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "二次元点歌台",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun LoginMethodTab(
    method: LoginMethod,
    selected: Boolean,
    compact: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        containerColor = KtvColors.SurfaceElevated,
        focusedContainerColor = KtvColors.SurfaceFocused,
        selected = selected,
        selectedBorderColor = KtvColors.BiliPink,
        contentPadding = PaddingValues(vertical = if (compact) 8.dp else 10.dp),
        modifier = modifier
    ) { isFocused ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (method == LoginMethod.QR) Icons.Rounded.QrCode2 else Icons.Rounded.Sms,
                contentDescription = null,
                tint = when {
                    isFocused -> KtvColors.Gold
                    selected -> KtvColors.BiliPinkLight
                    else -> KtvColors.TextSecondary
                },
                modifier = Modifier.size(if (compact) 16.dp else 18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = method.label,
                color = when {
                    isFocused -> KtvColors.Gold
                    selected -> KtvColors.TextPrimary
                    else -> KtvColors.TextSecondary
                },
                fontSize = if (compact) 12.sp else 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QrCodePanel(
    uiState: KtvUiState,
    qrSize: Dp,
    compact: Boolean,
    onRefreshQr: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                fontSize = if (compact) 16.sp else 20.sp,
                fontWeight = FontWeight.Bold,
                color = KtvColors.TextPrimary
            )
        }

        Spacer(Modifier.height(if (compact) 12.dp else 18.dp))

        Box(
            modifier = Modifier
                .size(qrSize)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(3.dp, KtvColors.BiliPinkLight.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                .padding(if (compact) 10.dp else 14.dp),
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
                        fontSize = if (compact) 14.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 12.dp else 18.dp))

        Text(
            text = uiState.qrStatusText,
            color = if (uiState.isQrExpired) KtvColors.Danger else KtvColors.Gold,
            fontSize = if (compact) 12.sp else 15.sp,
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

        Spacer(Modifier.height(if (compact) 12.dp else 18.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            KtvFocusableSurface(
                onClick = onRefreshQr,
                shape = RoundedCornerShape(50),
                containerColor = KtvColors.SurfaceElevated,
                contentPadding = PaddingValues(
                    horizontal = if (compact) 14.dp else 18.dp,
                    vertical = if (compact) 9.dp else 12.dp
                )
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
                        fontSize = if (compact) 12.sp else 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateEntryButton(compact: Boolean, onOpenUpdate: () -> Unit) {
    KtvFocusableSurface(
        onClick = onOpenUpdate,
        shape = RoundedCornerShape(50),
        containerColor = KtvColors.SurfaceElevated,
        contentPadding = PaddingValues(
            horizontal = if (compact) 13.dp else 16.dp,
            vertical = if (compact) 9.dp else 12.dp
        )
    ) { isFocused ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                modifier = Modifier.size(if (compact) 16.dp else 19.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "检查更新",
                color = if (isFocused) KtvColors.Gold else KtvColors.BiliBlue,
                fontSize = if (compact) 12.sp else 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun CompactGuideList(isPhoneLogin: Boolean) {
    Column(horizontalAlignment = Alignment.Start, modifier = Modifier.widthIn(max = 460.dp)) {
        if (isPhoneLogin) {
            CompactGuideText("1", "方向键 / 点按输入 11 位手机号")
            CompactGuideText("2", "获取验证码后输入 6 位短信码")
            CompactGuideText("3", "验证通过自动登录开唱")
            CompactGuideText("!", "若 B站要求人机验证，请改用扫码登录")
        } else {
            CompactGuideText("1", "打开手机【哔哩哔哩】App 扫一扫")
            CompactGuideText("2", "扫描上方二维码并确认登录")
            CompactGuideText("3", "挑选收藏夹即可开唱")
        }
    }
}

@Composable
private fun CompactGuideText(step: String, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(KtvColors.BiliPink.copy(alpha = 0.28f))
                .border(1.dp, KtvColors.BiliPinkLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                color = KtvColors.SakuraTint,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            color = KtvColors.TextSecondary,
            fontSize = 12.sp
        )
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun StepGuideItem(
    step: String,
    text: String,
    textSizeSp: Int = 17,
    badgeSize: Dp = 32.dp
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(badgeSize)
                .clip(CircleShape)
                .background(KtvColors.BiliPink.copy(alpha = 0.28f))
                .border(1.5.dp, KtvColors.BiliPinkLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                color = KtvColors.SakuraTint,
                fontWeight = FontWeight.Bold,
                fontSize = (textSizeSp * 0.82f).sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            color = KtvColors.TextSecondary,
            fontSize = textSizeSp.sp
        )
    }
}

@Composable
private fun BiliAppAuthPanel(
    uiState: KtvUiState,
    compact: Boolean,
    onRefreshQr: () -> Unit
) {
    val context = LocalContext.current
    val authUrl = uiState.qrLoginUrl

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (compact) 8.dp else 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "授权确认",
            color = KtvColors.TextPrimary,
            fontSize = if (compact) 16.sp else 18.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "点击下方按钮将调起本机哔哩哔哩 App，确认授权后自动登录。",
            color = KtvColors.TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))

        KtvFocusableSurface(
            onClick = {
                if (authUrl.isNullOrBlank() || uiState.isQrExpired) {
                    onRefreshQr()
                } else {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(authUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(
                            context,
                            "未检测到哔哩哔哩 App 或无法打开授权链接，请使用扫码登录",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            shape = RoundedCornerShape(10.dp),
            containerColor = KtvColors.GoldMuted,
            focusedContainerColor = KtvColors.Gold.copy(alpha = 0.28f),
            unfocusedBorderColor = KtvColors.Gold,
            focusBorderColor = KtvColors.GoldSoft,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (uiState.isQrExpired) "授权链接已过期，点击刷新"
                    else if (authUrl.isNullOrBlank()) "正在生成授权链接..."
                    else "打开哔哩哔哩 App 授权登录",
                    color = KtvColors.Gold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Text(
            text = uiState.qrError ?: uiState.qrStatusText,
            color = if (uiState.qrError != null) KtvColors.Danger else KtvColors.TextMuted,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        if (!uiState.isQrExpired && !authUrl.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            KtvFocusableSurface(
                onClick = onRefreshQr,
                shape = RoundedCornerShape(8.dp),
                containerColor = KtvColors.SurfaceElevated,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "刷新授权链接",
                        tint = KtvColors.TextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "刷新授权链接",
                        color = KtvColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
