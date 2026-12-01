package com.jhonnyb.kindrep.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.jhonnyb.kindrep.domain.service.AudioCueService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

class AndroidAudioCueService(
    private val context: Context,
) : AudioCueService {

    private val audioManager: AudioManager? =
        runCatching { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }.getOrNull()

    private val cueAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val playbackExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor { runnable ->
        Thread(runnable, "KindrepAudioCue").apply { isDaemon = true }
    }

    private val availableAudioAssetNames: Set<String> by lazy {
        runCatching {
            context.assets.list(AUDIO_ASSET_DIRECTORY)?.toSet().orEmpty()
        }.getOrDefault(emptySet())
    }

    private val playbackLock = Any()
    private val playbackGeneration = AtomicLong(0L)
    private var activeAudioTrack: AudioTrack? = null
    private var activeMediaPlayer: MediaPlayer? = null
    private var activeFocusRequest: AudioFocusRequest? = null
    private var pendingCleanupFuture: ScheduledFuture<*>? = null

    override fun playCue(cueKey: String) {
        val normalizedKey = cueKey.trim()
        if (normalizedKey.isEmpty()) return

        val token = playbackGeneration.incrementAndGet()
        playbackExecutor.execute {
            if (playbackGeneration.get() != token) return@execute
            stopActivePlaybackLocked()
            val focusRequest = requestTransientDuckingFocus()

            val assetPath = resolveBundledAudioAssetPath(normalizedKey)
            val startedAsset = if (assetPath != null) {
                playBundledAsset(assetPath = assetPath, token = token, focusRequest = focusRequest)
            } else {
                false
            }

            if (!startedAsset) {
                playSynthesizedChime(cueKey = normalizedKey, token = token, focusRequest = focusRequest)
            }
        }
    }

    override fun release() {
        playbackGeneration.incrementAndGet()
        playbackExecutor.execute {
            stopActivePlaybackLocked()
        }
    }

    private fun resolveBundledAudioAssetPath(normalizedKey: String): String? {
        for (extension in SUPPORTED_AUDIO_EXTENSIONS) {
            val fileName = "$normalizedKey.$extension"
            if (fileName in availableAudioAssetNames) {
                return "$AUDIO_ASSET_DIRECTORY/$fileName"
            }
        }
        return null
    }

    private fun playBundledAsset(
        assetPath: String,
        token: Long,
        focusRequest: AudioFocusRequest?,
    ): Boolean = runCatching {
        val mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(cueAudioAttributes)
            context.assets.openFd(assetPath).use { descriptor ->
                setDataSource(descriptor.fileDescriptor, descriptor.startOffset, descriptor.length)
            }
            setOnCompletionListener {
                finishPlaybackIfCurrent(token)
            }
            setOnErrorListener { _, _, _ ->
                finishPlaybackIfCurrent(token)
                true
            }
            prepare()
        }

        synchronized(playbackLock) {
            if (playbackGeneration.get() != token) {
                mediaPlayer.release()
                abandonFocus(focusRequest)
                return true
            }
            activeMediaPlayer = mediaPlayer
            activeFocusRequest = focusRequest
        }
        mediaPlayer.start()
        true
    }.onFailure { error ->
        Log.w(LOG_TAG, "Failed to play bundled audio asset $assetPath; falling back to chime", error)
    }.getOrDefault(false)

    private fun playSynthesizedChime(
        cueKey: String,
        token: Long,
        focusRequest: AudioFocusRequest?,
    ) {
        val pcmSamples = AudioCueSynthesizer.synthesizePcm16(cueKey)
        if (pcmSamples.isEmpty()) {
            abandonFocus(focusRequest)
            return
        }

        val minBufferSize = AudioTrack.getMinBufferSize(
            AudioCueSynthesizer.SAMPLE_RATE_HZ,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        ).coerceAtLeast(DEFAULT_MIN_BUFFER_BYTES)
        val pcmByteLength = pcmSamples.size * Short.SIZE_BYTES
        val bufferSizeBytes = maxOf(minBufferSize, pcmByteLength)
        val durationMilliseconds = ((pcmSamples.size * 1_000L) / AudioCueSynthesizer.SAMPLE_RATE_HZ)
            .coerceAtLeast(100L)

        runCatching {
            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(cueAudioAttributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(AudioCueSynthesizer.SAMPLE_RATE_HZ)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(bufferSizeBytes)
                .build()

            if (audioTrack.state != AudioTrack.STATE_INITIALIZED) {
                audioTrack.release()
                abandonFocus(focusRequest)
                Log.w(LOG_TAG, "AudioTrack failed to initialize for cue=$cueKey")
                return
            }

            synchronized(playbackLock) {
                if (playbackGeneration.get() != token) {
                    audioTrack.release()
                    abandonFocus(focusRequest)
                    return
                }
                activeAudioTrack = audioTrack
                activeFocusRequest = focusRequest
            }

            audioTrack.play()
            audioTrack.write(pcmSamples, 0, pcmSamples.size, AudioTrack.WRITE_BLOCKING)

            synchronized(playbackLock) {
                if (playbackGeneration.get() != token) {
                    return
                }
                pendingCleanupFuture = playbackExecutor.schedule(
                    { finishPlaybackIfCurrent(token) },
                    durationMilliseconds + CLEANUP_BUFFER_MILLISECONDS,
                    TimeUnit.MILLISECONDS,
                )
            }
        }.onFailure { error ->
            Log.w(LOG_TAG, "Failed to play synthesized chime for cue=$cueKey", error)
            abandonFocus(focusRequest)
        }
    }

    private fun finishPlaybackIfCurrent(token: Long) {
        playbackExecutor.execute {
            if (playbackGeneration.get() != token) return@execute
            stopActivePlaybackLocked()
        }
    }

    private fun stopActivePlaybackLocked() {
        synchronized(playbackLock) {
            pendingCleanupFuture?.cancel(false)
            pendingCleanupFuture = null

            activeMediaPlayer?.let { player ->
                runCatching {
                    if (player.isPlaying) player.stop()
                    player.release()
                }
            }
            activeMediaPlayer = null

            activeAudioTrack?.let { track ->
                runCatching {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                    track.release()
                }
            }
            activeAudioTrack = null

            abandonFocus(activeFocusRequest)
            activeFocusRequest = null
        }
    }

    private fun requestTransientDuckingFocus(): AudioFocusRequest? {
        val manager = audioManager ?: return null
        return runCatching {
            val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(cueAudioAttributes)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { }
                .build()
            manager.requestAudioFocus(request)
            request
        }.getOrNull()
    }

    private fun abandonFocus(focusRequest: AudioFocusRequest?) {
        val manager = audioManager ?: return
        val request = focusRequest ?: return
        runCatching {
            manager.abandonAudioFocusRequest(request)
        }
    }

    private companion object {
        const val LOG_TAG = "KindrepAudioCue"
        const val AUDIO_ASSET_DIRECTORY = "audio"
        const val DEFAULT_MIN_BUFFER_BYTES = 4_096
        const val CLEANUP_BUFFER_MILLISECONDS = 150L
        val SUPPORTED_AUDIO_EXTENSIONS = listOf("m4a", "wav", "mp3")
    }
}
