package com.biliktv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import com.biliktv.data.api.BiliApiClient
import com.biliktv.data.model.AudioChannelMode
import com.biliktv.data.model.PlaybackMediaInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.OkHttpClient

@OptIn(UnstableApi::class)
class KtvPlayerController(
    context: Context,
    okHttpClient: OkHttpClient,
    private val onSongEnded: () -> Unit,
    private val onPlaybackError: (String) -> Unit
) {
    private val audioProcessor = StereoChannelAudioProcessor()

    private val dataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
        .setUserAgent(BiliApiClient.DESKTOP_USER_AGENT)

    private val mediaSourceFactory = ProgressiveMediaSource.Factory(dataSourceFactory)

    val player: ExoPlayer

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _channelMode = MutableStateFlow(AudioChannelMode.STEREO)
    val channelMode: StateFlow<AudioChannelMode> = _channelMode.asStateFlow()

    private var currentMediaInfo: PlaybackMediaInfo? = null
    private var triedProgressiveFallback = false

    init {
        val renderersFactory = object : DefaultRenderersFactory(context) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessors(arrayOf(audioProcessor))
                    .build()
            }
        }

        player = ExoPlayer.Builder(context, renderersFactory).build().apply {
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    _isBuffering.value = playbackState == Player.STATE_BUFFERING
                    if (playbackState == Player.STATE_READY) {
                        val dur = duration
                        if (dur > 0L) _durationMs.value = dur
                    } else if (playbackState == Player.STATE_ENDED) {
                        onSongEnded()
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    val info = currentMediaInfo
                    if (!triedProgressiveFallback && info != null && info.progressiveUrls.isNotEmpty()) {
                        triedProgressiveFallback = true
                        playProgressive(info.bvid, info.progressiveUrls.first(), currentPosition)
                    } else {
                        onPlaybackError(error.localizedMessage ?: "视频播放失败 (${error.errorCodeName})")
                    }
                }
            })
        }
    }

    fun playMedia(mediaInfo: PlaybackMediaInfo, startPositionMs: Long = 0L) {
        currentMediaInfo = mediaInfo
        triedProgressiveFallback = false

        dataSourceFactory.setDefaultRequestProperties(
            mapOf(
                "Referer" to "https://www.bilibili.com/video/${mediaInfo.bvid}",
                "User-Agent" to BiliApiClient.DESKTOP_USER_AGENT
            )
        )

        if (mediaInfo.videoUrls.isNotEmpty() && mediaInfo.audioUrls.isNotEmpty()) {
            val videoSource = mediaSourceFactory.createMediaSource(MediaItem.fromUri(mediaInfo.videoUrls.first()))
            val audioSource = mediaSourceFactory.createMediaSource(MediaItem.fromUri(mediaInfo.audioUrls.first()))
            val merged = MergingMediaSource(videoSource, audioSource)
            player.setMediaSource(merged)
            if (startPositionMs > 0L) {
                player.seekTo(startPositionMs)
            }
            player.prepare()
            player.playWhenReady = true
        } else if (mediaInfo.progressiveUrls.isNotEmpty()) {
            triedProgressiveFallback = true
            playProgressive(mediaInfo.bvid, mediaInfo.progressiveUrls.first(), startPositionMs)
        } else {
            onPlaybackError("没有可用的视频播放地址")
        }
    }

    private fun playProgressive(bvid: String, url: String, startPositionMs: Long) {
        dataSourceFactory.setDefaultRequestProperties(
            mapOf(
                "Referer" to "https://www.bilibili.com/video/$bvid",
                "User-Agent" to BiliApiClient.DESKTOP_USER_AGENT
            )
        )
        val source = mediaSourceFactory.createMediaSource(MediaItem.fromUri(url))
        player.setMediaSource(source)
        if (startPositionMs > 0L) {
            player.seekTo(startPositionMs)
        }
        player.prepare()
        player.playWhenReady = true
    }

    fun updateProgress() {
        val pos = player.currentPosition.coerceAtLeast(0L)
        val dur = player.duration.takeIf { it > 0L } ?: 0L
        _positionMs.value = pos
        if (dur > 0L) _durationMs.value = dur
    }

    fun togglePlayPause() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) {
                player.seekTo(0L)
            }
            player.play()
        }
    }

    fun replay() {
        player.seekTo(0L)
        player.play()
    }

    fun seekBy(deltaMs: Long) {
        val dur = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = (player.currentPosition + deltaMs).coerceIn(0L, dur)
        player.seekTo(target)
        _positionMs.value = target
    }

    fun seekTo(positionMs: Long) {
        val dur = player.duration.takeIf { it > 0L } ?: Long.MAX_VALUE
        val target = positionMs.coerceIn(0L, dur)
        player.seekTo(target)
        _positionMs.value = target
    }

    fun cycleAudioChannel(): AudioChannelMode {
        val next = _channelMode.value.next()
        _channelMode.value = next
        audioProcessor.channelMode = next
        return next
    }

    fun stop() {
        player.stop()
    }

    fun release() {
        player.release()
    }
}
