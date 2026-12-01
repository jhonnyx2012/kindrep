package com.jhonnyb.kindrep.platform

import com.jhonnyb.kindrep.domain.service.AudioCueService
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.setActive
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSURL
import platform.Foundation.dataWithBytes
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
class AppleAudioCueService : AudioCueService {

    private var activePlayer: AVAudioPlayer? = null
    private var activeDelegate: PlaybackCompletionDelegate? = null

    override fun playCue(cueKey: String) {
        val normalizedKey = cueKey.trim()
        if (normalizedKey.isEmpty()) return

        stopActivePlayer(deactivateSession = false)
        configureAndActivateDuckingSession()

        val player = createPlayerForBundledAsset(normalizedKey)
            ?: createPlayerForSynthesizedCue(normalizedKey)
        if (player == null) {
            deactivateAudioSession()
            return
        }

        val delegate = PlaybackCompletionDelegate(
            onFinished = { finishedPlayer ->
                if (activePlayer === finishedPlayer) {
                    stopActivePlayer(deactivateSession = true)
                }
            },
        )
        activePlayer = player
        activeDelegate = delegate
        player.delegate = delegate
        player.prepareToPlay()
        if (!player.play()) {
            stopActivePlayer(deactivateSession = true)
        }
    }

    override fun release() {
        stopActivePlayer(deactivateSession = true)
    }

    private fun createPlayerForBundledAsset(normalizedKey: String): AVAudioPlayer? {
        val assetUrl = resolveBundledAudioUrl(normalizedKey) ?: return null
        return AVAudioPlayer(contentsOfURL = assetUrl, error = null)
    }

    private fun resolveBundledAudioUrl(normalizedKey: String): NSURL? {
        val bundle = NSBundle.mainBundle
        for (extension in SUPPORTED_AUDIO_EXTENSIONS) {
            val subDirectoryUrl = bundle.URLForResource(
                name = normalizedKey,
                withExtension = extension,
                subdirectory = AUDIO_BUNDLE_DIRECTORY,
            )
            if (subDirectoryUrl != null) return subDirectoryUrl

            val rootUrl = bundle.URLForResource(
                name = normalizedKey,
                withExtension = extension,
            )
            if (rootUrl != null) return rootUrl
        }
        return null
    }

    private fun createPlayerForSynthesizedCue(normalizedKey: String): AVAudioPlayer? {
        val wavBytes = AudioCueSynthesizer.synthesizeWavBytes(normalizedKey)
        if (wavBytes.isEmpty()) return null

        val wavData = wavBytes.usePinned { pinned ->
            NSData.dataWithBytes(
                bytes = pinned.addressOf(0),
                length = wavBytes.size.toULong(),
            )
        }
        return AVAudioPlayer(data = wavData, error = null)
    }

    private fun configureAndActivateDuckingSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            category = AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionMixWithOthers or AVAudioSessionCategoryOptionDuckOthers,
            error = null,
        )
        session.setActive(active = true, error = null)
    }

    private fun deactivateAudioSession() {
        AVAudioSession.sharedInstance().setActive(
            active = false,
            withOptions = AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation,
            error = null,
        )
    }

    private fun stopActivePlayer(deactivateSession: Boolean) {
        activePlayer?.let { player ->
            player.delegate = null
            if (player.playing) {
                player.stop()
            }
        }
        activePlayer = null
        activeDelegate = null

        if (deactivateSession) {
            deactivateAudioSession()
        }
    }

    private class PlaybackCompletionDelegate(
        private val onFinished: (AVAudioPlayer) -> Unit,
    ) : NSObject(), AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            onFinished(player)
        }

        override fun audioPlayerDecodeErrorDidOccur(player: AVAudioPlayer, error: NSError?) {
            onFinished(player)
        }
    }

    private companion object {
        const val AUDIO_BUNDLE_DIRECTORY = "audio"
        val SUPPORTED_AUDIO_EXTENSIONS = listOf("m4a", "wav", "mp3")
    }
}
