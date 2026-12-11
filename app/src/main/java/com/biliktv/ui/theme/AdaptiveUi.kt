package com.biliktv.ui.theme

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/**
 * 窗口断点，参照 Material 3 Window Size Classes：
 * - COMPACT  < 600dp  手机竖屏
 * - MEDIUM   600~839dp 手机横屏 / 竖屏平板
 * - EXPANDED ≥ 840dp  横屏平板 / TV 大屏
 */
enum class WindowBreakpoint {
    COMPACT,
    MEDIUM,
    EXPANDED
}

@Composable
fun rememberWindowBreakpoint(): WindowBreakpoint {
    // TV / 盒子永远按大屏布局渲染（部分盒子上报的 dp 宽度可能偏小）
    if (LocalContext.current.isTvDevice()) return WindowBreakpoint.EXPANDED
    val widthDp = LocalConfiguration.current.screenWidthDp
    return when {
        widthDp < 600 -> WindowBreakpoint.COMPACT
        widthDp < 840 -> WindowBreakpoint.MEDIUM
        else -> WindowBreakpoint.EXPANDED
    }
}

/**
 * 纯函数判定：仅在非 TV 设备、竖屏且宽度小于 600dp 时启用专属手机竖屏 UI。
 */
internal fun shouldUsePhonePortraitLayout(
    isTv: Boolean,
    isPortraitOrientation: Boolean,
    isLandscapeOrientation: Boolean,
    screenWidthDp: Int,
    screenHeightDp: Int
): Boolean {
    if (isTv) return false
    if (isLandscapeOrientation) return false
    val isPortrait = isPortraitOrientation || screenHeightDp > screenWidthDp
    return isPortrait && screenWidthDp < 600
}

/**
 * 纯函数判定：仅在非 TV 设备、横屏且高度较矮（< 500dp）的小屏手机横屏时启用专属手机横屏 UI。
 */
internal fun shouldUsePhoneLandscapeLayout(
    isTv: Boolean,
    isPortraitOrientation: Boolean,
    isLandscapeOrientation: Boolean,
    screenWidthDp: Int,
    screenHeightDp: Int
): Boolean {
    if (isTv) return false
    if (isPortraitOrientation) return false
    val isLandscape = isLandscapeOrientation || screenWidthDp > screenHeightDp
    return isLandscape && screenHeightDp < 500
}

/**
 * 仅在非 TV 设备、屏幕处于竖屏且宽度小于 600dp 时启用专属手机竖屏 UI。
 */
@Composable
fun rememberIsPhonePortrait(): Boolean {
    if (LocalContext.current.isTvDevice()) return false
    val config = LocalConfiguration.current
    return shouldUsePhonePortraitLayout(
        isTv = false,
        isPortraitOrientation = config.orientation == Configuration.ORIENTATION_PORTRAIT,
        isLandscapeOrientation = config.orientation == Configuration.ORIENTATION_LANDSCAPE,
        screenWidthDp = config.screenWidthDp,
        screenHeightDp = config.screenHeightDp
    )
}

/**
 * 仅在非 TV 设备、屏幕处于小屏手机横屏（高度 < 500dp）时启用专属手机横屏 UI。
 */
@Composable
fun rememberIsPhoneLandscape(): Boolean {
    if (LocalContext.current.isTvDevice()) return false
    val config = LocalConfiguration.current
    return shouldUsePhoneLandscapeLayout(
        isTv = false,
        isPortraitOrientation = config.orientation == Configuration.ORIENTATION_PORTRAIT,
        isLandscapeOrientation = config.orientation == Configuration.ORIENTATION_LANDSCAPE,
        screenWidthDp = config.screenWidthDp,
        screenHeightDp = config.screenHeightDp
    )
}

@Composable
inline fun <T> breakpointValue(
    compact: T,
    medium: T,
    expanded: T
): T = when (rememberWindowBreakpoint()) {
    WindowBreakpoint.COMPACT -> compact
    WindowBreakpoint.MEDIUM -> medium
    WindowBreakpoint.EXPANDED -> expanded
}

/** TV / 盒子设备判定：有 Leanback 特性，或没有触摸屏 */
fun Context.isTvDevice(): Boolean =
    packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK) ||
        !packageManager.hasSystemFeature(PackageManager.FEATURE_TOUCHSCREEN)
