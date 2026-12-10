package com.biliktv.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biliktv.ui.SmsInputField
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.KtvFocusableSurface
import com.biliktv.util.SmsLoginValidator

private val NumericKeyRows = listOf(
    listOf('1', '2', '3'),
    listOf('4', '5', '6'),
    listOf('7', '8', '9')
)

/**
 * 遥控器友好的手机号验证码登录面板：
 * 屏幕数字键盘 + 焦点导航，无需弹出系统输入法（电视端软键盘体验极差）。
 */
@Composable
internal fun SmsLoginPanel(
    phone: String,
    code: String,
    activeField: SmsInputField,
    countdownSec: Int,
    isSending: Boolean,
    isLoggingIn: Boolean,
    statusText: String,
    errorText: String?,
    compact: Boolean,
    onAppendDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onClearField: () -> Unit,
    onSelectField: (SmsInputField) -> Unit,
    onSendCode: () -> Unit,
    onSubmit: () -> Unit
) {
    val canSend = SmsLoginValidator.isValidPhone(phone) && countdownSec <= 0 && !isSending
    val canSubmit = SmsLoginValidator.isValidPhone(phone) &&
        SmsLoginValidator.isValidCode(code) &&
        !isLoggingIn
    val fieldValueSize = if (compact) 14.sp else 16.sp
    val fieldLabelSize = if (compact) 10.sp else 11.sp
    val fieldVPad = if (compact) 6.dp else 8.dp
    val fieldHPad = if (compact) 8.dp else 10.dp
    val actionVPad = if (compact) 7.dp else 10.dp
    val actionFontSize = if (compact) 12.sp else 13.sp
    val keyVPad = if (compact) 6.dp else 8.dp
    val keyFontSize = if (compact) 15.sp else 17.sp
    val keyGap = if (compact) 5.dp else 7.dp
    val keyCorner = if (compact) 9.dp else 10.dp
    val statusFontSize = if (compact) 11.sp else 13.sp
    val errorFontSize = if (compact) 11.sp else 12.sp

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            SmsFieldBox(
                label = "手机号",
                value = SmsLoginValidator.formatPhoneDisplay(phone),
                placeholder = "请输入 11 位手机号",
                active = activeField == SmsInputField.PHONE,
                compact = compact,
                onClick = { onSelectField(SmsInputField.PHONE) },
                modifier = Modifier.weight(1.55f)
            )
            SmsFieldBox(
                label = "短信验证码",
                value = SmsLoginValidator.formatCodeDisplay(code),
                placeholder = "6 位数字",
                active = activeField == SmsInputField.CODE,
                compact = compact,
                onClick = { onSelectField(SmsInputField.CODE) },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

        // 发送验证码 / 提交登录
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
        ) {
            KtvFocusableSurface(
                onClick = { if (canSend) onSendCode() },
                shape = RoundedCornerShape(12.dp),
                containerColor = if (canSend) KtvColors.SurfaceElevated else KtvColors.BgStage,
                unfocusedBorderColor = if (canSend) KtvColors.BorderHighlight else KtvColors.Hairline,
                contentPadding = PaddingValues(vertical = actionVPad),
                modifier = Modifier.weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = when {
                            isSending -> "发送中..."
                            countdownSec > 0 -> "${countdownSec}s 后重发"
                            else -> "获取验证码"
                        },
                        color = when {
                            !canSend -> KtvColors.TextMuted
                            countdownSec > 0 -> KtvColors.TextSecondary
                            else -> KtvColors.GoldSoft
                        },
                        fontSize = actionFontSize,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            KtvFocusableSurface(
                onClick = { if (canSubmit) onSubmit() },
                shape = RoundedCornerShape(12.dp),
                containerColor = if (canSubmit) KtvColors.GoldMuted else KtvColors.BgStage,
                focusedContainerColor = if (canSubmit) KtvColors.SurfaceFocused else KtvColors.SurfaceElevated,
                unfocusedBorderColor = if (canSubmit) KtvColors.Gold else KtvColors.Hairline,
                contentPadding = PaddingValues(vertical = actionVPad),
                modifier = Modifier.weight(1f)
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isLoggingIn) "登录中..." else "登录",
                        color = if (canSubmit) KtvColors.Gold else KtvColors.TextMuted,
                        fontSize = actionFontSize,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

        // 数字键盘（遥控器可直接输入）
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(keyGap)
        ) {
            NumericKeyRows.forEach { rowKeys ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(keyGap)
                ) {
                    rowKeys.forEach { digit ->
                        SmsKeyCell(
                            cornerRadius = keyCorner,
                            contentVPad = keyVPad,
                            onClick = { onAppendDigit(digit) },
                            modifier = Modifier.weight(1f)
                        ) { isFocused ->
                            Text(
                                text = digit.toString(),
                                color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                                fontSize = keyFontSize,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap)
            ) {
                SmsKeyCell(
                    cornerRadius = keyCorner,
                    contentVPad = keyVPad,
                    onClick = { onAppendDigit('0') },
                    modifier = Modifier.weight(1f)
                ) { isFocused ->
                    Text(
                        text = "0",
                        color = if (isFocused) KtvColors.Gold else KtvColors.TextPrimary,
                        fontSize = keyFontSize,
                        fontWeight = FontWeight.Bold
                    )
                }
                SmsKeyCell(
                    cornerRadius = keyCorner,
                    contentVPad = keyVPad,
                    onClick = onBackspace,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "退格",
                            tint = KtvColors.Gold,
                            modifier = Modifier.size(if (compact) 15.dp else 17.dp)
                        )
                    }
                }
                SmsKeyCell(
                    cornerRadius = keyCorner,
                    contentVPad = keyVPad,
                    onClick = onClearField,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "清空",
                        color = KtvColors.Danger,
                        fontSize = if (compact) 12.sp else 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(if (compact) 8.dp else 10.dp))

        Text(
            text = statusText,
            color = KtvColors.Gold,
            fontSize = statusFontSize,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        if (!errorText.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = errorText,
                color = KtvColors.Danger,
                fontSize = errorFontSize,
                lineHeight = if (compact) 14.sp else 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SmsFieldBox(
    label: String,
    value: String,
    placeholder: String,
    active: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        containerColor = if (active) KtvColors.SurfaceElevated else KtvColors.BgStage,
        focusedContainerColor = KtvColors.SurfaceFocused,
        selected = active,
        selectedBorderColor = KtvColors.Gold,
        unfocusedBorderColor = KtvColors.Hairline,
        contentPadding = PaddingValues(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 6.dp else 8.dp),
        modifier = modifier
    ) { isFocused ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = if (active) "$label · 输入中" else label,
                color = when {
                    isFocused -> KtvColors.Gold
                    active -> KtvColors.GoldSoft
                    else -> KtvColors.TextMuted
                },
                fontSize = if (compact) 10.sp else 11.sp
            )
            Text(
                text = value.ifBlank { placeholder },
                color = when {
                    value.isBlank() -> KtvColors.TextMuted
                    active -> KtvColors.GoldSoft
                    else -> KtvColors.TextPrimary
                },
                fontSize = if (compact) 14.sp else 16.sp,
                fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SmsKeyCell(
    cornerRadius: Dp,
    contentVPad: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (isFocused: Boolean) -> Unit
) {
    KtvFocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerRadius),
        containerColor = KtvColors.SurfaceElevated,
        contentPadding = PaddingValues(vertical = contentVPad),
        modifier = modifier
    ) { isFocused ->
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            content(isFocused)
        }
    }
}
