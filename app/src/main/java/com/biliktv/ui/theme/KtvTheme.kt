package com.biliktv.ui.theme

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.biliktv.R

/**
 * Dark Theater Mode (暗调剧场模式)
 * 90% deep charcoal / matte dark gray backgrounds, high-contrast neutral typography,
 * and a single restrained warm accent (Vinyl Gold #D4AF37).
 */
object KtvColors {
    val BgDeep = Color(0xFF07090E)
    val BgStage = Color(0xFF0E1118)
    val Surface = Color(0xFF141821)
    val SurfaceElevated = Color(0xFF1C212D)
    val SurfaceFocused = Color(0xFF252B3B)
    val Hairline = Color(0x1FFFFFFF)

    // Single restrained warm accent: Champagne / Vinyl Gold
    val Gold = Color(0xFFE2BE53)
    val GoldSoft = Color(0xFFF0D47A)
    val GoldMuted = Color(0x24E2BE53)
    val BorderHighlight = Color(0x66E2BE53)

    // Semantic aliases mapped to the restrained Dark Theater palette
    val BiliPink = Gold
    val BiliPinkLight = GoldSoft
    val BiliPinkDeep = Color(0xFFB5922A)
    val BiliBlue = Color(0xFF9CA3B8)
    val SakuraTint = Color(0xFF1E2330)
    val Amber = Gold
    val NeonPink = Gold
    val NeonCyan = Color(0xFF9CA3B8)

    val TextPrimary = Color(0xFFF4F5F7)
    val TextSecondary = Color(0xFFA3AAB8)
    val TextMuted = Color(0xFF707789)
    val Success = Color(0xFF4ADE80)
    val SuccessMuted = Color(0x284ADE80)
    val Danger = Color(0xFFEF4444)
    val OverlayDark = Color(0xEB07090E)
    val SurfaceGlass = Color(0xE00C0F17)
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
 * Matte dark theater backdrop using smooth linear gradients to prevent radial color banding on large TV panels.
 */
@Composable
fun TheaterBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xFF0B0E17),
                    0.45f to KtvColors.BgDeep,
                    1.0f to Color(0xFF05070B)
                )
            )
            .background(
                Brush.horizontalGradient(
                    0.0f to Color(0x141A2744),
                    0.5f to Color.Transparent,
                    1.0f to Color(0x0EE2BE53)
                )
            )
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
 * Full-bleed atmospheric artwork backdrop for the song selection hall with protective scrims
 * so the 75-inch TV sidebar, headers, and song cards remain crisp and glare-free.
 */
@Composable
fun KtvImageStageBackdrop(
    @DrawableRes backgroundResId: Int,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(KtvColors.BgDeep)
    ) {
        Image(
            painter = painterResource(id = backgroundResId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.0f to Color(0xE607090E),
                        0.24f to Color(0xB807090E),
                        0.56f to Color(0x5207090E),
                        1.0f to Color(0x7807090E)
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xCC07090E),
                        0.16f to Color(0x1F07090E),
                        0.78f to Color(0x3D07090E),
                        1.0f to Color(0xE007090E)
                    )
                )
        )
        content()
    }
}

/**
 * App logo mark rendered from the launcher artwork with rounded corners.
 */
@Composable
fun BiliTvMascotIcon(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher),
        contentDescription = "BiliKTV Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(percent = 22))
    )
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
    val borderWidth: Dp = if (isFocused) 2.dp else if (selected) 1.dp else 0.5.dp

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
