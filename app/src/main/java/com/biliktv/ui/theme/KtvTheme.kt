package com.biliktv.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dark Theater Mode (暗调剧场模式)
 * 90% deep charcoal / matte dark gray backgrounds, high-contrast neutral typography,
 * and a single restrained warm accent (Vinyl Gold #D4AF37).
 */
object KtvColors {
    val BgDeep = Color(0xFF0E0E10)
    val BgStage = Color(0xFF141417)
    val Surface = Color(0xFF18181B)
    val SurfaceElevated = Color(0xFF222226)
    val SurfaceFocused = Color(0xFF2A2A30)
    val Hairline = Color(0xFF27272A)

    // Single restrained warm accent: Vinyl Gold
    val Gold = Color(0xFFD4AF37)
    val GoldSoft = Color(0xFFE5C76B)
    val GoldMuted = Color(0x33D4AF37)

    // Semantic aliases mapped to the restrained Dark Theater palette
    val BiliPink = Gold
    val BiliPinkLight = GoldSoft
    val BiliPinkDeep = Color(0xFFB5922A)
    val BiliBlue = Color(0xFFA1A1AA)
    val SakuraTint = Color(0xFF27272A)
    val Amber = Gold
    val NeonPink = Gold
    val NeonCyan = Color(0xFFA1A1AA)

    val TextPrimary = Color(0xFFF4F4F5)
    val TextSecondary = Color(0xFFA1A1AA)
    val TextMuted = Color(0xFF71717A)
    val Success = Color(0xFF4ADE80)
    val Danger = Color(0xFFEF4444)
    val OverlayDark = Color(0xE60E0E10)
}

val KtvStageBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        KtvColors.BgDeep,
        KtvColors.BgStage,
        KtvColors.BgDeep
    )
)

private val KtvDarkScheme = darkColorScheme(
    primary = KtvColors.Gold,
    secondary = KtvColors.TextSecondary,
    tertiary = KtvColors.GoldSoft,
    background = KtvColors.BgDeep,
    surface = KtvColors.Surface,
    onPrimary = KtvColors.BgDeep,
    onSecondary = KtvColors.TextPrimary,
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
 * Matte dark theater backdrop without neon gradients or decorative imagery.
 */
@Composable
fun TheaterBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KtvColors.BgDeep)
    ) {
        content()
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun AnimeStageBackdrop(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    scrimLeftAlpha: Float = 0.80f,
    scrimRightAlpha: Float = 0.48f,
    content: @Composable BoxScope.() -> Unit
) {
    TheaterBackdrop(modifier = modifier, content = content)
}

/**
 * Minimal 1.5px geometric acoustic vinyl/display mark.
 */
@Composable
fun BiliTvMascotIcon(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.5.dp.toPx()

        drawRoundRect(
            color = KtvColors.TextPrimary,
            topLeft = Offset(w * 0.10f, h * 0.16f),
            size = Size(w * 0.80f, h * 0.68f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = stroke)
        )

        drawCircle(
            color = KtvColors.Gold,
            radius = w * 0.16f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = Stroke(width = stroke)
        )

        drawCircle(
            color = KtvColors.Gold,
            radius = w * 0.04f,
            center = Offset(w * 0.50f, h * 0.50f)
        )

        drawLine(
            color = KtvColors.TextSecondary,
            start = Offset(w * 0.36f, h * 0.88f),
            end = Offset(w * 0.64f, h * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun KtvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(10.dp),
    containerColor: Color = KtvColors.Surface,
    focusedContainerColor: Color = KtvColors.SurfaceFocused,
    focusBorderColor: Color = KtvColors.Gold,
    unfocusedBorderColor: Color = KtvColors.Hairline,
    selected: Boolean = false,
    selectedBorderColor: Color = KtvColors.Gold,
    focusedScale: Float = 1.015f,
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
            selected -> KtvColors.SurfaceElevated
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
    val borderWidth: Dp = if (isFocused) 1.5.dp else if (selected) 1.dp else 0.5.dp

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
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            content(isFocused)
        }
    }
}
