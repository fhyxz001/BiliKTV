package com.biliktv.ui.theme

import android.content.Context
import android.content.pm.PackageManager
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
