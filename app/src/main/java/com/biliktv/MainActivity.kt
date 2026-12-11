package com.biliktv

import android.app.Activity
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biliktv.ui.AppScreen
import com.biliktv.ui.KtvViewModel
import com.biliktv.ui.components.UpdateDialog
import com.biliktv.ui.screens.FolderSelectionScreen
import com.biliktv.ui.screens.KtvHallScreen
import com.biliktv.ui.screens.LoginScreen
import com.biliktv.ui.screens.PlayerFullscreenScreen
import com.biliktv.ui.theme.AnimeStageBackdrop
import com.biliktv.ui.theme.BiliKtvTheme
import com.biliktv.ui.theme.BiliTvMascotIcon
import com.biliktv.ui.theme.KtvColors
import com.biliktv.ui.theme.isTvDevice
import com.biliktv.ui.theme.rememberIsPhonePortrait

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (isTvDevice()) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            @Suppress("DEPRECATION")
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
            @Suppress("DEPRECATION")
            window.statusBarColor = AndroidColor.TRANSPARENT
            @Suppress("DEPRECATION")
            window.navigationBarColor = AndroidColor.TRANSPARENT
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            controller.show(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            BiliKtvTheme {
                BiliKtvApp(onExitApp = { finish() })
            }
        }
    }
}

@Composable
private fun BiliKtvApp(
    onExitApp: () -> Unit,
    viewModel: KtvViewModel = viewModel()
) {
    val context = LocalContext.current
    val isTv = remember(context) { context.isTvDevice() }
    val isPhonePortrait = rememberIsPhonePortrait()
    val uiState by viewModel.uiState.collectAsState()
    val isPlaying by viewModel.playerController.isPlaying.collectAsState()
    val isBuffering by viewModel.playerController.isBuffering.collectAsState()
    val positionMs by viewModel.playerController.positionMs.collectAsState()
    val durationMs by viewModel.playerController.durationMs.collectAsState()

    val hideSystemBars = isTv || (uiState.screen == AppScreen.PLAYER_FULLSCREEN && !isPhonePortrait)
    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false
        if (hideSystemBars) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    BackHandler {
        when {
            uiState.updateDialog.visible -> viewModel.dismissUpdateDialog()
            uiState.screen == AppScreen.PLAYER_FULLSCREEN -> viewModel.backToKtvHall()
            uiState.screen == AppScreen.KTV_HALL -> {
                if (uiState.multiPartDialog != null) {
                    viewModel.dismissMultiPartPicker()
                } else {
                    viewModel.enterFolderSelection()
                }
            }
            uiState.screen == AppScreen.FOLDER_SELECTION -> onExitApp()
            else -> onExitApp()
        }
    }

    when (uiState.screen) {
        AppScreen.SPLASH_CHECKING -> {
            AnimeStageBackdrop(
                backgroundResId = R.drawable.bg_anime_idol_lounge,
                scrimLeftAlpha = 0.72f,
                scrimRightAlpha = 0.72f
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .then(
                            if (isPhonePortrait) Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                            else Modifier
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    BiliTvMascotIcon(size = 82.dp)
                    Spacer(Modifier.height(16.dp))
                    CircularProgressIndicator(color = KtvColors.Gold)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "BiliKTV · 剧场点歌台准备中...",
                        color = KtvColors.GoldSoft,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        AppScreen.QR_LOGIN -> {
            LoginScreen(
                uiState = uiState,
                onSelectLoginMethod = { viewModel.selectLoginMethod(it) },
                onRefreshQr = { viewModel.refreshQrCode() },
                onAppendSmsDigit = { viewModel.appendSmsDigit(it) },
                onBackspaceSmsDigit = { viewModel.backspaceSmsDigit() },
                onClearSmsField = { viewModel.clearSmsField() },
                onSelectSmsField = { viewModel.selectSmsField(it) },
                onSendSmsCode = { viewModel.sendSmsCode() },
                onSubmitSmsLogin = { viewModel.submitSmsLogin() },
                onOpenUpdate = { viewModel.openUpdateDialog() }
            )
        }

        AppScreen.FOLDER_SELECTION -> {
            FolderSelectionScreen(
                uiState = uiState,
                onSelectFolder = { viewModel.openFolder(it) },
                onRefreshFolders = { viewModel.enterFolderSelection() },
                onOpenUpdate = { viewModel.openUpdateDialog() },
                onLogout = { viewModel.logout() },
                onImportPlaylist = { title, aids, cb ->
                    viewModel.importSharedPlaylist(title, aids, cb)
                }
            )
        }

        AppScreen.KTV_HALL -> {
            KtvHallScreen(
                uiState = uiState,
                isPlaying = isPlaying,
                onSelectSection = { viewModel.setHallSection(it) },
                onSwitchFolder = { viewModel.enterFolderSelection() },
                onReloadFolder = { viewModel.reloadCurrentFolder() },
                onAppendPinyin = { viewModel.appendPinyinChar(it) },
                onBackspacePinyin = { viewModel.backspacePinyin() },
                onClearPinyin = { viewModel.clearPinyin() },
                onSelectArtist = { viewModel.selectArtist(it) },
                onSongClick = { song, playIfIdle -> viewModel.onSongClicked(song, playIfIdle) },
                onAddToQueue = { song, part -> viewModel.addSongToQueue(song, part) },
                onInsertNext = { song, part -> viewModel.insertSongNext(song, part) },
                onPlayNow = { song, part -> viewModel.playSongImmediately(song, part) },
                onQueueAllParts = { song, parts, startNow -> viewModel.queueAllParts(song, parts, startNow) },
                onDismissMultiPart = { viewModel.dismissMultiPartPicker() },
                onPlayAllFiltered = { viewModel.playAllFiltered(it) },
                onRandomSong = { viewModel.playRandomSong() },
                onPlayQueueIndex = { viewModel.playQueueIndex(it, enterFullscreen = true) },
                onMoveQueueNext = { viewModel.moveQueueItemToNext(it) },
                onRemoveFromQueue = { viewModel.removeFromQueue(it) },
                onClearQueue = { viewModel.clearQueue() },
                onCycleLoopMode = { viewModel.cycleLoopMode() },
                onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                onReplay = { viewModel.replayCurrentSong() },
                onNextSong = { viewModel.playNextSong(fromUserSkip = true) },
                onOpenFullscreen = { viewModel.openFullscreenPlayer() },
                onOpenUpdate = { viewModel.openUpdateDialog() }
            )
        }

        AppScreen.PLAYER_FULLSCREEN -> {
            PlayerFullscreenScreen(
                exoPlayer = viewModel.playerController.player,
                uiState = uiState,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                positionMs = positionMs,
                durationMs = durationMs,
                onTogglePlayPause = { viewModel.playerController.togglePlayPause() },
                onSeekTo = { viewModel.playerController.seekTo(it) },
                onSeekBy = { viewModel.playerController.seekBy(it) },
                onReplay = { viewModel.replayCurrentSong() },
                onNextSong = { viewModel.playNextSong(fromUserSkip = true) },
                onPreviousSong = { viewModel.playPreviousSong() },
                onCycleLoopMode = { viewModel.cycleLoopMode() },
                onSwitchQuality = { viewModel.switchQuality(it) },
                onBackToHall = { viewModel.backToKtvHall() },
                onPlayQueueIndex = { viewModel.playQueueIndex(it, enterFullscreen = true) },
                onMoveQueueNext = { viewModel.moveQueueItemToNext(it) },
                onRemoveFromQueue = { viewModel.removeFromQueue(it) },
                onRetry = { viewModel.retryCurrentPlayback() },
                onRandomSong = { viewModel.playRandomSong() }
            )
        }
    }

    UpdateDialog(
        state = uiState.updateDialog,
        onDismiss = { viewModel.dismissUpdateDialog() },
        onToggleProxy = { viewModel.setUpdateProxyEnabled(it) },
        onProxyAddressChange = { viewModel.setUpdateProxyAddress(it) },
        onResetDefaultProxy = { viewModel.resetDefaultUpdateProxy() },
        onCheckLatest = { viewModel.checkLatestUpdate() },
        onDownloadAndInstall = { viewModel.downloadAndInstallLatest() },
        onInstallDownloaded = { viewModel.installDownloadedApk() }
    )
}
