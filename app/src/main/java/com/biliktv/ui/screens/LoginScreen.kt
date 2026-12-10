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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.biliktv.ui.theme.TheaterBackdrop
import com.biliktv.ui.theme.WindowBreakpoint
import com.biliktv.ui.theme.rememberWindowBreakpoint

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
    val breakpoint = rememberWindowBreakpoint()

    TheaterBackdrop {
        if (breakpoint == WindowBreakpoint.COMPACT) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.bg_login_stage),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x880E0E10),
                                    Color(0xCC0E0E10),
                                    Color(0xEE0E0E10)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiliTvMascotIcon(size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "BiliKTV",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = KtvColors.TextPrimary
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    LoginCard(
                        uiState = uiState,
                        qrSize = 188.dp,
                        compact = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 400.dp),
                        onRefreshQr = onRefreshQr
                    )

                    Spacer(Modifier.height(16.dp))
                    UpdateEntryButton(compact = true, onOpenUpdate = onOpenUpdate)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "power by cx",
                        color = KtvColors.TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            val isMedium = breakpoint == WindowBreakpoint.MEDIUM
            val horizontalPad = if (isMedium) 28.dp else 56.dp
            val verticalPad = if (isMedium) 20.dp else 36.dp
            val cardWidth = if (isMedium) 340.dp else 380.dp
            val qrSize = if (isMedium) 200.dp else 232.dp

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPad, vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isMedium) 24.dp else 48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.bg_login_stage),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x180E0E10),
                                        Color(0x550E0E10),
                                        Color(0xE60E0E10)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            BiliTvMascotIcon(size = if (isMedium) 44.dp else 56.dp)
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = "BiliKTV",
                                fontSize = if (isMedium) 26.sp else 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = KtvColors.TextPrimary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "登录 B站账号",
                            fontSize = if (isMedium) 16.sp else 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = KtvColors.TextPrimary
                        )
                        Spacer(Modifier.height(14.dp))
                        UpdateEntryButton(compact = false, onOpenUpdate = onOpenUpdate)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "power by cx",
                            color = KtvColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                LoginCard(
                    uiState = uiState,
                    qrSize = qrSize,
                    compact = false,
                    modifier = Modifier
                        .width(cardWidth)
                        .then(
                            if (isMedium) Modifier.verticalScroll(rememberScrollState())
                            else Modifier
                        ),
                    onRefreshQr = onRefreshQr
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
    modifier: Modifier = Modifier,
    onRefreshQr: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(KtvColors.Surface)
            .border(0.5.dp, KtvColors.Hairline, RoundedCornerShape(18.dp))
            .padding(if (compact) 18.dp else 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "手机扫码安全登录",
            color = KtvColors.TextPrimary,
            fontSize = if (compact) 15.sp else 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "打开手机哔哩哔哩 App 扫一扫",
            color = KtvColors.TextMuted,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(qrSize)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, KtvColors.BorderHighlight, RoundedCornerShape(12.dp))
                .padding(if (compact) 10.dp else 12.dp),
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
                CircularProgressIndicator(color = KtvColors.Gold)
            }

            if (uiState.isQrExpired) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(KtvColors.OverlayDark),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "二维码已失效",
                        color = KtvColors.Gold,
                        fontSize = if (compact) 13.sp else 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Text(
            text = uiState.qrError ?: uiState.qrStatusText,
            color = when {
                uiState.qrError != null || uiState.isQrExpired -> KtvColors.Danger
                else -> KtvColors.TextSecondary
            },
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            KtvFocusableSurface(
                onClick = onRefreshQr,
                shape = RoundedCornerShape(8.dp),
                containerColor = KtvColors.SurfaceElevated,
                contentPadding = PaddingValues(vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) { isFocused ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "刷新二维码",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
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
                shape = RoundedCornerShape(8.dp),
                containerColor = KtvColors.GoldMuted,
                unfocusedBorderColor = KtvColors.BorderHighlight,
                focusBorderColor = KtvColors.Gold,
                contentPadding = PaddingValues(vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) { isFocused ->
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "APP授权登录",
                        color = if (isFocused) KtvColors.Gold else KtvColors.GoldSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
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
        shape = RoundedCornerShape(8.dp),
        containerColor = KtvColors.Surface,
        contentPadding = PaddingValues(
            horizontal = if (compact) 14.dp else 16.dp,
            vertical = if (compact) 8.dp else 10.dp
        )
    ) { isFocused ->
        Text(
            text = "检查更新",
            color = if (isFocused) KtvColors.Gold else KtvColors.TextMuted,
            fontSize = 12.sp
        )
    }
}
