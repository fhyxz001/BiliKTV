package com.biliktv.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object KtvColors {
    // Classic Bilibili Pink + Sky Blue + ACG Sakura Palette
    val BiliPink = Color(0xFFFB7299)
    val BiliPinkLight = Color(0xFFFF9DB9)
    val BiliPinkDeep = Color(0xFFD64572)
    val BiliBlue = Color(0xFF00AEEC)
    val SakuraTint = Color(0xFFFFD6E7)

    val BgDeep = Color(0xFF160B21)
    val BgStage = Color(0xFF231233)
    val Surface = Color(0xCC2A173C)
    val SurfaceElevated = Color(0xDF3B2054)
    val SurfaceFocused = Color(0xF2562973)

    // Keep semantic aliases used across screens, upgraded to Bilibili Pink ACG palette
    val Gold = Color(0xFFFFDF8E)
    val Amber = Color(0xFFFB7299)
    val NeonPink = Color(0xFFFB7299)
    val NeonCyan = Color(0xFF00AEEC)

    val TextPrimary = Color(0xFFFFF7FA)
    val TextSecondary = Color(0xFFE6CADA)
    val TextMuted = Color(0xFFB892AA)
    val Success = Color(0xFF4ADE80)
    val Danger = Color(0xFFFF5C8A)
    val OverlayDark = Color(0xCC14091E)
}

val KtvStageBackgroundBrush = Brush.radialGradient(
    colors = listOf(
        Color(0xFF45194D),
        Color(0xFF231133),
        Color(0xFF13081C)
    ),
    radius = 1700f
)

private val KtvDarkScheme = darkColorScheme(
    primary = KtvColors.BiliPink,
    secondary = KtvColors.BiliBlue,
    tertiary = KtvColors.Gold,
    background = KtvColors.BgDeep,
    surface = KtvColors.Surface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = KtvColors.TextPrimary,
    onSurface = KtvColors.TextPrimary
)

@Composable
fun BiliKtvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KtvDarkScheme,
        content = content
    )
}

/**
 * Full-bleed anime girl backdrop with a soft plum-sakura glass scrim so
 * foreground TV cards, song titles, and QR codes remain ultra-legible.
 */
@Composable
fun AnimeStageBackdrop(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    scrimLeftAlpha: Float = 0.80f,
    scrimRightAlpha: Float = 0.48f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KtvStageBackgroundBrush)
    ) {
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Left-to-right + subtle sakura vignette so anime artwork shines on the side while UI stays crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF160B22).copy(alpha = scrimLeftAlpha),
                            Color(0xFF231133).copy(alpha = (scrimLeftAlpha + scrimRightAlpha) / 2f),
                            Color(0xFF2E123B).copy(alpha = scrimRightAlpha)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x55FB7299),
                            Color.Transparent,
                            Color(0xB314081D)
                        )
                    )
                )
        )
        content()
    }
}

/**
 * Cute Bilibili-inspired little TV mascot badge with twin slanted antennas and cheerful face.
 */
@Composable
fun BiliTvMascotIcon(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Twin slanted antennas
        drawLine(
            color = Color.White,
            start = Offset(w * 0.30f, h * 0.08f),
            end = Offset(w * 0.43f, h * 0.25f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.70f, h * 0.08f),
            end = Offset(w * 0.57f, h * 0.25f),
            strokeWidth = w * 0.075f,
            cap = StrokeCap.Round
        )

        // Outer pink rounded TV body
        drawRoundRect(
            brush = Brush.linearGradient(
                listOf(KtvColors.BiliPinkLight, KtvColors.BiliPink)
            ),
            topLeft = Offset(w * 0.06f, h * 0.23f),
            size = Size(w * 0.88f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
        )

        // Inner dark screen
        drawRoundRect(
            color = Color(0xFF261238),
            topLeft = Offset(w * 0.14f, h * 0.32f),
            size = Size(w * 0.72f, h * 0.50f),
            cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
        )

        // Cute "> <" anime eyes + smile
        drawLine(
            color = KtvColors.BiliPinkLight,
            start = Offset(w * 0.28f, h * 0.51f),
            end = Offset(w * 0.38f, h * 0.57f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = KtvColors.BiliPinkLight,
            start = Offset(w * 0.28f, h * 0.63f),
            end = Offset(w * 0.38f, h * 0.57f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )

        drawLine(
            color = KtvColors.BiliPinkLight,
            start = Offset(w * 0.72f, h * 0.51f),
            end = Offset(w * 0.62f, h * 0.57f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = KtvColors.BiliPinkLight,
            start = Offset(w * 0.72f, h * 0.63f),
            end = Offset(w * 0.62f, h * 0.57f),
            strokeWidth = w * 0.06f,
            cap = StrokeCap.Round
        )

        // Little cute smile arc
        drawArc(
            color = KtvColors.BiliBlue,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(w * 0.42f, h * 0.57f),
            size = Size(w * 0.16f, h * 0.12f),
            style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun KtvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = KtvColors.Surface,
    focusedContainerColor: Color = KtvColors.SurfaceFocused,
    focusBorderColor: Color = KtvColors.BiliPinkLight,
    unfocusedBorderColor: Color = Color(0x40FB7299),
    selected: Boolean = false,
    selectedBorderColor: Color = KtvColors.BiliBlue,
    focusedScale: Float = 1.035f,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.(isFocused: Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        label = "tv_focus_scale"
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            isFocused -> focusedContainerColor
            selected -> Color(0xDB441F58)
            else -> containerColor
        },
        label = "tv_focus_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> focusBorderColor
            selected -> selectedBorderColor
            else -> unfocusedBorderColor
        },
        label = "tv_focus_border"
    )
    val borderWidth: Dp = if (isFocused) 2.5.dp else if (selected) 1.5.dp else 1.dp

    Surface(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isFocused) 16.dp else 3.dp
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            content(isFocused)
        }
    }
}
