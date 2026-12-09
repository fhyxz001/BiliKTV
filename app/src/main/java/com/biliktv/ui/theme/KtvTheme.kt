package com.biliktv.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object KtvColors {
    val BgDeep = Color(0xFF090C18)
    val BgStage = Color(0xFF14112C)
    val BgCrimson = Color(0xFF210E2D)
    val Surface = Color(0xFF191F38)
    val SurfaceElevated = Color(0xFF242B4B)
    val SurfaceFocused = Color(0xFF2E3760)
    val Gold = Color(0xFFFFD166)
    val Amber = Color(0xFFF59E0B)
    val NeonPink = Color(0xFFFF3B8B)
    val NeonCyan = Color(0xFF00E5FF)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFB4BED8)
    val TextMuted = Color(0xFF7B87A8)
    val Success = Color(0xFF2EE59D)
    val Danger = Color(0xFFFF5A5F)
    val OverlayDark = Color(0xCC090C18)
}

val KtvStageBackgroundBrush = Brush.radialGradient(
    colors = listOf(
        Color(0xFF241545),
        Color(0xFF11142B),
        Color(0xFF070913)
    ),
    radius = 1600f
)

private val KtvDarkScheme = darkColorScheme(
    primary = KtvColors.Gold,
    secondary = KtvColors.NeonCyan,
    tertiary = KtvColors.NeonPink,
    background = KtvColors.BgDeep,
    surface = KtvColors.Surface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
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

@Composable
fun KtvFocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
    containerColor: Color = KtvColors.Surface,
    focusedContainerColor: Color = KtvColors.SurfaceFocused,
    focusBorderColor: Color = KtvColors.Gold,
    unfocusedBorderColor: Color = Color(0x33FFFFFF),
    selected: Boolean = false,
    selectedBorderColor: Color = KtvColors.NeonCyan,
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
            selected -> Color(0xFF232C52)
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
        shadowElevation = if (isFocused) 14.dp else 2.dp
    ) {
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = Alignment.CenterStart
        ) {
            content(isFocused)
        }
    }
}
