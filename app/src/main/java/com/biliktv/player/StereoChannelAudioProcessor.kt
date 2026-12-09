package com.biliktv.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.AudioProcessor.UnhandledAudioFormatException
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import com.biliktv.data.model.AudioChannelMode
import java.nio.ByteBuffer

/**
 * Duplicates either the Left or Right stereo channel into both ears/speakers,
 * enabling instant vocal/accompaniment switching on dual-channel KTV videos.
 */
@OptIn(UnstableApi::class)
class StereoChannelAudioProcessor : BaseAudioProcessor() {

    @Volatile
    var channelMode: AudioChannelMode = AudioChannelMode.STEREO

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            throw UnhandledAudioFormatException(inputAudioFormat)
        }
        return if (inputAudioFormat.channelCount == 2) {
            inputAudioFormat
        } else {
            AudioFormat.NOT_SET
        }
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val mode = channelMode
        val out = replaceOutputBuffer(remaining)

        if (mode == AudioChannelMode.STEREO) {
            out.put(inputBuffer)
            out.flip()
            return
        }

        // Process 2-channel 16-bit PCM frames (4 bytes per frame: L_lo, L_hi, R_lo, R_hi)
        val frameCount = remaining / 4
        for (i in 0 until frameCount) {
            val l0 = inputBuffer.get()
            val l1 = inputBuffer.get()
            val r0 = inputBuffer.get()
            val r1 = inputBuffer.get()
            if (mode == AudioChannelMode.LEFT_ONLY) {
                out.put(l0); out.put(l1)
                out.put(l0); out.put(l1)
            } else {
                out.put(r0); out.put(r1)
                out.put(r0); out.put(r1)
            }
        }
        // Copy any trailing partial frame bytes if present
        while (inputBuffer.hasRemaining()) {
            out.put(inputBuffer.get())
        }
        out.flip()
    }
}
