package com.biliktv.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biliktv.R
import com.biliktv.ui.KtvUiState
import com.biliktv.ui.LoginMethod
import com.biliktv.ui.SmsInputField
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.ui.theme.WindowBreakpoint
import com.biliktv.ui.theme.isTvDevice
import com.biliktv.ui.theme.rememberIsPhoneLandscape
import com.biliktv.ui.theme.rememberIsPhonePortrait
import com.biliktv.ui.theme.rememberWindowBreakpoint

private object LoginPalette {
    val BackdropBase = Color(0xFF07090F)
    val BackdropMidnight = Color(0xFF0C101B)
    val StageCobaltGlow = Color(0x361654A8)
    val StageSapphireGlow = Color(0x160E2A56)
    val DockGoldHalo = Color(0x14D4AF37)

    val CardTop = Color(0xEB171A23)
    val CardBottom = Color(0xF5111319)
    val CardBorderTop = Color(0x66E5C76B)
    val CardBorderMid = Color(0x24FFFFFF)
    val CardBorderBottom = Color(0x12FFFFFF)

    val QrTrayBg = Color(0xFF0C0E14)
    val QrTrayBorder = Color(0x22FFFFFF)
    val RefreshBtnBg = Color(0xFF1E222E)
    val AuthBtnBg = Color(0xFF151822)
    val AuthBtnFocusedBg = Color(0xFF262118)
    val PillBg = Color(0xCC141720)
    val FooterMuted = Color(0xFF83889A)
}

private const val LOGIN_STAGE_ART_ASPECT = 576f / 1024f

@Suppress("UNUSED_PARAMETER")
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
    val context = LocalContext.current
    val breakpoint = rememberWindowBreakpoint()
    val isPhonePortrait = rememberIsPhonePortrait()
    val isPhoneLandscape = rememberIsPhoneLandscape()
    val isTv = remember(context) { context.isTvDevice() }
    val appVersion = remember(context) {
        readInstalledVersionName(context, fallback = uiState.updateDialog.currentVersion)
    }

    if (isPhonePortrait || breakpoint == WindowBreakpoint.COMPACT) {
        CompactLoginLayout(
            uiState = uiState,
            appVersion = appVersion,
            onRefreshQr = onRefreshQr,
            onOpenUpdate = onOpenUpdate
        )
    } else {
        WideLoginLayout(
            uiState = uiState,
            isMedium = breakpoint == WindowBreakpoint.MEDIUM,
            isTv = isTv,
            isPhoneLandscape = isPhoneLandscape,
            appVersion = appVersion,
            onRefreshQr = onRefreshQr,
            onOpenUpdate = onOpenUpdate
        )
    }
}

@Composable
private fun CompactLoginLayout(
    uiState: KtvUiState,
    appVersion: String,
    onRefreshQr: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginPalette.BackdropBase)
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_login_stage),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x9907090F),
                            Color(0xD807090F),
                            Color(0xF507090F)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BiliTvMascotIcon(
                    size = 42.dp,
                    modifier = Modifier.border(
                        width = 1.dp,
                        color = Color(0x33FFFFFF),
                        shape = RoundedCornerShape(percent = 22)
                    )
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "BiliKTV",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.TextPrimary
                    )
                    Text(
                        text = "B站收藏夹点歌台",
                        fontSize = 11.sp,
                        color = KtvColors.TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            LoginCard(
                uiState = uiState,
                qrSize = 188.dp,
                compact = true,
                requestInitialFocus = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp),
                onRefreshQr = onRefreshQr
            )

            Spacer(Modifier.height(16.dp))
            UpdateEntryButton(compact = true, onOpenUpdate = onOpenUpdate)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "v$appVersion · power by cx",
                color = LoginPalette.FooterMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun WideLoginLayout(
    uiState: KtvUiState,
    isMedium: Boolean,
    isTv: Boolean,
    isPhoneLandscape: Boolean,
    appVersion: String,
    onRefreshQr: () -> Unit,
    onOpenUpdate: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        LoginPalette.BackdropBase,
                        LoginPalette.BackdropMidnight,
                        LoginPalette.BackdropBase
                    )
                )
            )
    ) {
        val screenW = maxWidth
        val screenH = maxHeight
        val isCompactHeight = screenH < 450.dp
        val isTightLayout = isMedium || isCompactHeight || screenW < 760.dp

        val hPad = if (isTightLayout) 24.dp else (screenW * 0.048f).coerceIn(36.dp, 56.dp)
        val vPad = if (isCompactHeight) 18.dp else (screenH * 0.06f).coerceIn(28.dp, 42.dp)
        val cardWidth = if (isTightLayout) {
            (screenW * 0.42f).coerceIn(280.dp, 360.dp)
        } else {
            (screenW * 0.375f).coerceIn(340.dp, 416.dp)
        }
        val editorialWidth = if (isTightLayout) {
            (screenW * 0.28f).coerceIn(170.dp, 240.dp)
        } else {
            (screenW * 0.25f).coerceIn(220.dp, 300.dp)
        }

        val maxQrByHeight = (screenH - vPad * 2 - if (isTightLayout) 216.dp else 264.dp)
            .coerceAtLeast(132.dp)
        val maxQrByCard = cardWidth - if (isTightLayout) 76.dp else 92.dp
        val qrSize = minOf(maxQrByHeight, maxQrByCard).coerceIn(132.dp, 232.dp)

        // Full-height uncropped character art positioned in the open middle-left stage
        val artHeight = screenH * 1.02f
        val artWidth = artHeight * LOGIN_STAGE_ART_ASPECT
        val cardLeftEdge = screenW - hPad - cardWidth
        val stageCenterX = (hPad + editorialWidth * 0.80f + cardLeftEdge) / 2f
        val artOffsetX = (stageCenterX - artWidth / 2f).coerceAtLeast(hPad * 0.5f)
        val artAlpha = if (isTightLayout) 0.78f else 0.96f

        // 1. Ambient lighting layer bridging left artwork glow and right theater dock
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LoginPalette.StageCobaltGlow,
                        LoginPalette.StageSapphireGlow,
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.38f, size.height * 0.56f),
                    radius = size.height * 0.92f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LoginPalette.DockGoldHalo,
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.78f, size.height * 0.46f),
                    radius = size.height * 0.72f
                )
            )
        }

        // 2. Feathered 2233 stage artwork without harsh box framing or cropped limbs
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_login_stage),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = artOffsetX)
                    .size(width = artWidth, height = artHeight)
                    .alpha(artAlpha)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.14f to Color.White,
                                0.86f to Color.White,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.06f to Color.White,
                                0.86f to Color.White,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            )
        }

        // 3. Soft left protective scrim so brand typography remains razor-sharp
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.38f)
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xD607090F),
                        0.58f to Color(0x8807090F),
                        1.0f to Color.Transparent
                    )
                )
        )

        // 4. Foreground layout: Left editorial column + Right elevated QR login dock
        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isPhoneLandscape) Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    else Modifier
                )
                .padding(horizontal = hPad, vertical = vPad),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LeftEditorialColumn(
                appVersion = appVersion,
                compact = isTightLayout,
                showTvBadge = isTv,
                scrollable = isCompactHeight || isPhoneLandscape,
                onOpenUpdate = onOpenUpdate,
                modifier = Modifier
                    .width(editorialWidth)
                    .fillMaxHeight()
            )

            Box(
                modifier = Modifier
                    .width(cardWidth)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                LoginCard(
                    uiState = uiState,
                    qrSize = qrSize,
                    compact = isTightLayout,
                    requestInitialFocus = isTv,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isCompactHeight || isMedium) {
                                Modifier.verticalScroll(rememberScrollState())
                            } else {
                                Modifier
                            }
                        ),
                    onRefreshQr = onRefreshQr
                )
            }
        }
    }
}

@Composable
private fun LeftEditorialColumn(
    appVersion: String,
    compact: Boolean,
    showTvBadge: Boolean,
    scrollable: Boolean,
    onOpenUpdate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.then(
            if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
        ),
        horizontalAlignment = Alignment.Start
    ) {
        // Top brand lockup
        Row(verticalAlignment = Alignment.CenterVertically) {
            BiliTvMascotIcon(
                size = if (compact) 40.dp else 48.dp,
                modifier = Modifier.border(
                    width = 1.dp,
                    color = Color(0x2EFFFFFF),
                    shape = RoundedCornerShape(percent = 22)
                )
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "BiliKTV",
                        fontSize = if (compact) 22.sp else 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = KtvColors.TextPrimary,
                        letterSpacing = 0.3.sp
                    )
                    if (showTvBadge) {
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x22D4AF37))
                                .border(0.5.dp, Color(0x55D4AF37), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "TV",
                                color = KtvColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "哔哩哔哩收藏夹点歌台",
                    color = KtvColors.TextSecondary,
                    fontSize = if (compact) 11.sp else 12.sp
                )
            }
        }

        if (scrollable) {
            Spacer(Modifier.height(14.dp))
        } else {
            Spacer(Modifier.weight(1f))
        }

        // Lower-left hero title & subtitle
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(KtvColors.Gold, KtvColors.GoldSoft)
                    )
                )
        )
        Spacer(Modifier.height(if (compact) 10.dp else 14.dp))
        Text(
            text = "登录 B站账号",
            fontSize = if (compact) 21.sp else 28.sp,
            fontWeight = FontWeight.Bold,
            color = KtvColors.TextPrimary
        )
        Spacer(Modifier.height(if (compact) 6.dp else 8.dp))
        Text(
            text = "同步个人收藏夹与订阅合集\n客厅大屏畅唱每一首爱歌",
            fontSize = if (compact) 12.sp else 14.sp,
            lineHeight = if (compact) 17.sp else 21.sp,
            color = KtvColors.TextSecondary
        )

        Spacer(Modifier.height(if (compact) 14.dp else 22.dp))

        // Bottom utility bar
        if (compact) {
            UpdateEntryButton(compact = true, onOpenUpdate = onOpenUpdate)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "v$appVersion · power by cx",
                color = LoginPalette.FooterMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UpdateEntryButton(compact = false, onOpenUpdate = onOpenUpdate)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "v$appVersion · power by cx",
                    color = LoginPalette.FooterMuted,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun LoginCard(
    uiState: KtvUiState,
    qrSize: Dp,
    compact: Boolean,
    requestInitialFocus: Boolean,
    modifier: Modifier = Modifier,
    onRefreshQr: () -> Unit
) {
    val context = LocalContext.current
    val refreshFocusRequester = remember { FocusRequester() }

    if (requestInitialFocus) {
        LaunchedEffect(Unit) {
            runCatching { refreshFocusRequester.requestFocus() }
        }
    }

    val isScannedConfirm = !uiState.isQrExpired &&
        uiState.qrError == null &&
        uiState.qrStatusText.contains("已扫码")
    val isErrorState = uiState.qrError != null || uiState.isQrExpired

    val frameAccentColor by animateColorAsState(
        targetValue = when {
            isErrorState -> KtvColors.Danger
            isScannedConfirm -> KtvColors.Success
            else -> KtvColors.Gold
        },
        label = "qr_frame_accent"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(LoginPalette.CardTop, LoginPalette.CardBottom)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        LoginPalette.CardBorderTop,
                        LoginPalette.CardBorderMid,
                        LoginPalette.CardBorderBottom
                    )
                ),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(
                horizontal = if (compact) 18.dp else 26.dp,
                vertical = if (compact) 18.dp else 24.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "手机扫码安全登录",
            color = KtvColors.TextPrimary,
            fontSize = if (compact) 16.sp else 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "打开手机哔哩哔哩 App「扫一扫」",
            color = KtvColors.TextSecondary,
            fontSize = if (compact) 12.sp else 13.sp
        )

        Spacer(Modifier.height(if (compact) 14.dp else 18.dp))

        // Recessed scanner tray + gold viewfinder corner brackets around QR code
        val trayPad = if (compact) 10.dp else 12.dp
        val outerTraySize = qrSize + trayPad * 2
        Box(
            modifier = Modifier
                .size(outerTraySize)
                .clip(RoundedCornerShape(18.dp))
                .background(LoginPalette.QrTrayBg)
                .border(0.5.dp, LoginPalette.QrTrayBorder, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            ViewfinderCornerOverlay(
                color = frameAccentColor,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .size(qrSize)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(if (compact) 8.dp else 10.dp),
                contentAlignment = Alignment.Center
            ) {
                val bmp = uiState.qrBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "B站登录二维码",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    CircularProgressIndicator(
                        color = KtvColors.Gold,
                        strokeWidth = 3.dp
                    )
                }

                if (uiState.isQrExpired) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xEB0E1017)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = KtvColors.Gold,
                                modifier = Modifier.size(if (compact) 26.dp else 32.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "二维码已失效",
                                color = KtvColors.GoldSoft,
                                fontSize = if (compact) 14.sp else 16.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "按下方「刷新二维码」重新获取",
                                color = KtvColors.TextSecondary,
                                fontSize = if (compact) 11.sp else 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(if (compact) 12.dp else 14.dp))

        // Status indicator capsule
        val statusPillBg = when {
            isErrorState -> Color(0x1FEF4444)
            isScannedConfirm -> KtvColors.SuccessMuted
            else -> Color(0x12FFFFFF)
        }
        val statusDotColor = when {
            isErrorState -> KtvColors.Danger
            isScannedConfirm -> KtvColors.Success
            else -> KtvColors.GoldSoft
        }
        val statusTextColor = when {
            isErrorState -> Color(0xFFFCA5A5)
            isScannedConfirm -> KtvColors.Success
            else -> KtvColors.TextPrimary
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(statusPillBg)
                .padding(horizontal = 14.dp, vertical = if (compact) 7.dp else 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isScannedConfirm) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = KtvColors.Success,
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(statusDotColor)
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = uiState.qrError ?: uiState.qrStatusText,
                color = statusTextColor,
                fontSize = if (compact) 12.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(if (compact) 14.dp else 16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KtvFocusableSurface(
                onClick = onRefreshQr,
                shape = RoundedCornerShape(12.dp),
                containerColor = LoginPalette.RefreshBtnBg,
                focusedContainerColor = KtvColors.SurfaceFocused,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusBorderColor = KtvColors.Gold,
                contentPadding = PaddingValues(vertical = if (compact) 10.dp else 12.dp),
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (requestInitialFocus) Modifier.focusRequester(refreshFocusRequester)
                        else Modifier
                    )
            ) { isFocused ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "刷新二维码",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                        fontSize = if (compact) 12.sp else 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            KtvFocusableSurface(
                onClick = {
                    val authUrl = uiState.qrLoginUrl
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
                                "未检测到哔哩哔哩 App，请使用扫码登录",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                containerColor = LoginPalette.AuthBtnBg,
                focusedContainerColor = LoginPalette.AuthBtnFocusedBg,
                unfocusedBorderColor = Color(0x4DD4AF37),
                focusBorderColor = KtvColors.Gold,
                contentPadding = PaddingValues(vertical = if (compact) 10.dp else 12.dp),
                modifier = Modifier.weight(1f)
            ) { isFocused ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "APP授权登录",
                        color = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                        fontSize = if (compact) 12.sp else 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ViewfinderCornerOverlay(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokePx = 2.2.dp.toPx()
        val inset = strokePx / 2f + 2.dp.toPx()
        val radius = 12.dp.toPx()
        val arm = 14.dp.toPx()

        val left = inset
        val top = inset
        val right = size.width - inset
        val bottom = size.height - inset

        val path = Path().apply {
            // Top-left
            moveTo(left, top + radius + arm)
            lineTo(left, top + radius)
            arcTo(Rect(left, top, left + 2 * radius, top + 2 * radius), 180f, 90f, false)
            lineTo(left + radius + arm, top)

            // Top-right
            moveTo(right - radius - arm, top)
            lineTo(right - radius, top)
            arcTo(Rect(right - 2 * radius, top, right, top + 2 * radius), 270f, 90f, false)
            lineTo(right, top + radius + arm)

            // Bottom-right
            moveTo(right, bottom - radius - arm)
            lineTo(right, bottom - radius)
            arcTo(Rect(right - 2 * radius, bottom - 2 * radius, right, bottom), 0f, 90f, false)
            lineTo(right - radius - arm, bottom)

            // Bottom-left
            moveTo(left + radius + arm, bottom)
            lineTo(left + radius, bottom)
            arcTo(Rect(left, bottom - 2 * radius, left + 2 * radius, bottom), 90f, 90f, false)
            lineTo(left, bottom - radius - arm)
        }

        drawPath(
            path = path,
            color = color.copy(alpha = 0.85f),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun UpdateEntryButton(compact: Boolean, onOpenUpdate: () -> Unit) {
    KtvFocusableSurface(
        onClick = onOpenUpdate,
        shape = RoundedCornerShape(50),
        containerColor = LoginPalette.PillBg,
        focusedContainerColor = KtvColors.SurfaceFocused,
        unfocusedBorderColor = Color(0x30FFFFFF),
        focusBorderColor = KtvColors.Gold,
        contentPadding = PaddingValues(
            horizontal = if (compact) 14.dp else 16.dp,
            vertical = if (compact) 8.dp else 9.dp
        )
    ) { isFocused ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                modifier = Modifier.size(if (compact) 14.dp else 15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "检查更新",
                color = if (isFocused) KtvColors.Gold else KtvColors.TextSecondary,
                fontSize = if (compact) 12.sp else 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun readInstalledVersionName(context: android.content.Context, fallback: String): String {
    return try {
        val pm = context.packageManager
        val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(context.packageName, 0)
        }
        info.versionName?.takeIf { it.isNotBlank() } ?: fallback
    } catch (_: Throwable) {
        fallback
    }
}
