package com.jhonnyb.recoveroo.platform

import com.jhonnyb.recoveroo.domain.model.VoiceOption
import com.jhonnyb.recoveroo.domain.service.AudioCueKeys
import com.jhonnyb.recoveroo.domain.service.AudioCueService
import com.jhonnyb.recoveroo.domain.service.AudioCueSpeech
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDuckOthers
import platform.AVFAudio.AVAudioSessionCategoryOptionMixWithOthers
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVAudioSessionSetActiveOptionNotifyOthersOnDeactivation
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesisVoiceQualityEnhanced
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechSynthesizerDelegateProtocol
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.AVFAudio.setActive
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSLocale
import platform.Foundation.NSURL
import platform.Foundation.currentLocale
import platform.Foundation.dataWithBytes
import platform.Foundation.languageCode
import platform.darwin.NSObject

@OptIn(ExperimentalForeignApi::class)
class AppleAudioCueService : AudioCueService {

    private var activePlayer: AVAudioPlayer? = null
    private var activeDelegate: PlaybackCompletionDelegate? = null
    private var ambientPlayer: AVAudioPlayer? = null
    private var isAmbientRequested: Boolean = false
    private var chimeGeneration: Long = 0L
    private var speechGeneration: Long = 0L
    private var isChimeActive: Boolean = false
    private var isSpeechActive: Boolean = false

    private val speechSynthesizer: AVSpeechSynthesizer = AVSpeechSynthesizer()
    private var speechDelegate: SpeechCompletionDelegate? = null

    private val cachedAmbientWavData: NSData? by lazy {
        val wavBytes = AudioCueSynthesizer.synthesizeAmbientLoopWavBytes()
        if (wavBytes.isEmpty()) return@lazy null
        wavBytes.usePinned { pinned ->
            NSData.dataWithBytes(
                bytes = pinned.addressOf(0),
                length = wavBytes.size.toULong(),
            )
        }
    }

    override fun playCue(
        cueKey: String,
        spokenText: String?,
        voiceId: String?,
    ) {
        val normalizedKey = cueKey.trim()
        val normalizedSpeech = spokenText?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedKey.isEmpty() && normalizedSpeech == null) return

        val chimeToken = if (normalizedKey.isNotEmpty()) ++chimeGeneration else -1L
        val speechToken = if (normalizedSpeech != null) ++speechGeneration else -1L

        if (normalizedKey.isNotEmpty()) {
            stopActiveChimeOnly()
            isChimeActive = true
        }
        if (normalizedSpeech != null) {
            stopActiveSpeechOnly()
            isSpeechActive = true
            setAmbientDucked(ducked = true)
            configureAndActivateDuckingSession()
        } else if (!isSpeechActive) {
            configureAmbientSession()
        }

        val onChimeFinished: () -> Unit = {
            if (chimeToken != -1L && chimeGeneration == chimeToken) {
                isChimeActive = false
            }
            if (normalizedSpeech != null && speechGeneration == speechToken) {
                speakUtterance(
                    text = normalizedSpeech,
                    voiceId = voiceId,
                    token = speechToken,
                )
            } else {
                restoreAudioSessionIfIdle()
            }
        }

        if (normalizedKey.isEmpty()) {
            onChimeFinished()
            return
        }

        val player = createPlayerForBundledAsset(normalizedKey)
            ?: createPlayerForSynthesizedCue(normalizedKey)
        if (player == null) {
            onChimeFinished()
            return
        }

        val delegate = PlaybackCompletionDelegate(
            onFinished = { finishedPlayer ->
                if (activePlayer === finishedPlayer) {
                    activePlayer?.delegate = null
                    activePlayer = null
                    activeDelegate = null
                    onChimeFinished()
                }
            },
        )
        activePlayer = player
        activeDelegate = delegate
        player.delegate = delegate
        player.prepareToPlay()
        if (!player.play()) {
            activePlayer = null
            activeDelegate = null
            onChimeFinished()
        }
    }

    override fun previewVoice(
        voiceId: String?,
        sampleText: String,
    ) {
        val normalizedSpeech = sampleText.trim()
        if (normalizedSpeech.isEmpty()) return

        val token = ++speechGeneration
        stopActiveSpeechOnly()
        isSpeechActive = true
        setAmbientDucked(ducked = true)
        configureAndActivateDuckingSession()
        speakUtterance(
            text = normalizedSpeech,
            voiceId = voiceId,
            token = token,
        )
    }

    override suspend fun getAvailableVoices(): List<VoiceOption> {
        val defaultLanguage = AVSpeechSynthesisVoice.currentLanguageCode()
            .substringBefore('-')
            .substringBefore('_')
            .ifBlank { NSLocale.currentLocale.languageCode }
        val voices = AVSpeechSynthesisVoice.speechVoices()
            .filterIsInstance<AVSpeechSynthesisVoice>()
            .filterNot { isNoveltyOrRoboticVoice(it) }

        return voices
            .distinctBy { it.identifier }
            .sortedWith(
                compareByDescending<AVSpeechSynthesisVoice> {
                    it.language.startsWith(defaultLanguage, ignoreCase = true)
                }
                    .thenByDescending { it.quality }
                    .thenByDescending { it.identifier.contains("siri", ignoreCase = true) }
                    .thenBy { it.language }
                    .thenBy { it.name },
            )
            .map { voice ->
                VoiceOption(
                    id = voice.identifier,
                    displayName = "${voice.name} (${voice.language})",
                    localeTag = voice.language,
                    isEnhancedQuality = voice.quality >= AVSpeechSynthesisVoiceQualityEnhanced,
                )
            }
    }

    override fun setAmbientPlaybackEnabled(enabled: Boolean) {
        if (isAmbientRequested == enabled && (ambientPlayer != null || !enabled)) {
            return
        }
        isAmbientRequested = enabled
        if (!enabled) {
            stopAmbientPlayer()
            if (activePlayer == null && !speechSynthesizer.speaking) {
                deactivateAudioSession()
            }
            return
        }

        configureAmbientSession()
        val player = createPlayerForBundledAsset(AudioCueKeys.AMBIENT_CALM)
            ?: cachedAmbientWavData?.let { AVAudioPlayer(data = it, error = null) }
            ?: return

        stopAmbientPlayer()
        player.numberOfLoops = -1
        player.volume = if (activePlayer != null || speechSynthesizer.speaking) {
            AMBIENT_DUCKED_GAIN
        } else {
            AMBIENT_NORMAL_GAIN
        }
        player.prepareToPlay()
        if (player.play()) {
            ambientPlayer = player
        }
    }

    override fun release() {
        ++chimeGeneration
        ++speechGeneration
        isAmbientRequested = false
        stopActiveChimeOnly()
        stopActiveSpeechOnly()
        stopAmbientPlayer()
        deactivateAudioSession()
    }

    private fun speakUtterance(
        text: String,
        voiceId: String?,
        token: Long,
    ) {
        val utterance = AVSpeechUtterance.speechUtteranceWithString(text).apply {
            rate = AVSpeechUtteranceDefaultSpeechRate * AudioCueSpeech.VOICE_SPEECH_RATE
            voice = resolvePreferredVoice(voiceId)
        }

        val delegate = SpeechCompletionDelegate(
            onFinished = {
                finishSpeechIfCurrent(token)
            },
        )
        speechDelegate = delegate
        speechSynthesizer.delegate = delegate
        speechSynthesizer.speakUtterance(utterance)
    }

    private fun resolvePreferredVoice(voiceId: String?): AVSpeechSynthesisVoice? {
        val normalizedVoiceId = voiceId?.trim()?.takeIf { it.isNotEmpty() }
        if (normalizedVoiceId != null) {
            AVSpeechSynthesisVoice.voiceWithIdentifier(normalizedVoiceId)?.let { return it }
        }

        val currentLanguageTag = AVSpeechSynthesisVoice.currentLanguageCode()
        val primaryLanguage = currentLanguageTag
            .substringBefore('-')
            .substringBefore('_')
            .ifBlank { NSLocale.currentLocale.languageCode }

        val naturalVoices = AVSpeechSynthesisVoice.speechVoices()
            .filterIsInstance<AVSpeechSynthesisVoice>()
            .filterNot { isNoveltyOrRoboticVoice(it) }

        val evanPreferred = naturalVoices
            .filter {
                it.language.startsWith(primaryLanguage, ignoreCase = true) &&
                    it.name.equals(PREFERRED_DEFAULT_VOICE_NAME, ignoreCase = true) &&
                    it.quality >= AVSpeechSynthesisVoiceQualityEnhanced
            }
            .maxByOrNull { it.quality }
        if (evanPreferred != null) return evanPreferred

        val voiceQualityComparator = compareBy<AVSpeechSynthesisVoice> { it.quality }
            .thenBy { it.identifier.contains("siri", ignoreCase = true) }

        val exactLocalePreferred = naturalVoices
            .filter {
                it.language.equals(currentLanguageTag, ignoreCase = true) &&
                    (it.quality >= AVSpeechSynthesisVoiceQualityEnhanced ||
                        it.identifier.contains("siri", ignoreCase = true))
            }
            .maxWithOrNull(voiceQualityComparator)
        if (exactLocalePreferred != null) return exactLocalePreferred

        val sameLanguagePreferred = naturalVoices
            .filter {
                it.language.startsWith(primaryLanguage, ignoreCase = true) &&
                    (it.quality >= AVSpeechSynthesisVoiceQualityEnhanced ||
                        it.identifier.contains("siri", ignoreCase = true))
            }
            .maxWithOrNull(voiceQualityComparator)
        if (sameLanguagePreferred != null) return sameLanguagePreferred

        return AVSpeechSynthesisVoice.voiceWithLanguage(currentLanguageTag)
            ?: AVSpeechSynthesisVoice.voiceWithLanguage(primaryLanguage)
    }

    private fun isNoveltyOrRoboticVoice(voice: AVSpeechSynthesisVoice): Boolean {
        val normalizedId = voice.identifier.lowercase()
        return normalizedId.contains("eloquence") ||
            normalizedId.contains("novelty") ||
            normalizedId.startsWith("com.apple.speech.synthesis.voice.")
    }

    private fun finishSpeechIfCurrent(token: Long) {
        if (speechGeneration != token) return
        isSpeechActive = false
        speechSynthesizer.delegate = null
        speechDelegate = null
        restoreAudioSessionIfIdle()
    }

    private fun restoreAudioSessionIfIdle() {
        if (!isSpeechActive) {
            setAmbientDucked(ducked = false)
        }
        if (isChimeActive || isSpeechActive) return
        if (isAmbientRequested && ambientPlayer != null) {
            configureAmbientSession()
        } else {
            deactivateAudioSession()
        }
    }

    private fun setAmbientDucked(ducked: Boolean) {
        val player = ambientPlayer ?: return
        val targetVolume = if (ducked) AMBIENT_DUCKED_GAIN else AMBIENT_NORMAL_GAIN
        val fadeSeconds = if (ducked) AMBIENT_DUCK_FADE_SECONDS else AMBIENT_RESTORE_FADE_SECONDS
        player.setVolume(targetVolume, fadeDuration = fadeSeconds)
    }

    private fun stopAmbientPlayer() {
        ambientPlayer?.let { player ->
            if (player.playing) {
                player.stop()
            }
        }
        ambientPlayer = null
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

    private fun configureAmbientSession() {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(
            category = AVAudioSessionCategoryPlayback,
            withOptions = AVAudioSessionCategoryOptionMixWithOthers,
            error = null,
        )
        session.setActive(active = true, error = null)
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

    private fun stopActiveChimeOnly() {
        activePlayer?.let { player ->
            player.delegate = null
            if (player.playing) {
                player.stop()
            }
        }
        activePlayer = null
        activeDelegate = null
        isChimeActive = false
    }

    private fun stopActiveSpeechOnly() {
        speechSynthesizer.delegate = null
        speechDelegate = null
        if (speechSynthesizer.speaking) {
            speechSynthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        }
        isSpeechActive = false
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

    private class SpeechCompletionDelegate(
        private val onFinished: () -> Unit,
    ) : NSObject(), AVSpeechSynthesizerDelegateProtocol {
        @ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didFinishSpeechUtterance: AVSpeechUtterance,
        ) {
            onFinished()
        }

        @ObjCSignatureOverride
        override fun speechSynthesizer(
            synthesizer: AVSpeechSynthesizer,
            didCancelSpeechUtterance: AVSpeechUtterance,
        ) {
            onFinished()
        }
    }

    private companion object {
        const val AUDIO_BUNDLE_DIRECTORY = "audio"
        const val PREFERRED_DEFAULT_VOICE_NAME = "Evan"
        const val AMBIENT_NORMAL_GAIN = 1.0f
        const val AMBIENT_DUCKED_GAIN = 0.28f
        const val AMBIENT_DUCK_FADE_SECONDS = 0.08
        const val AMBIENT_RESTORE_FADE_SECONDS = 0.30
        val SUPPORTED_AUDIO_EXTENSIONS = listOf("m4a", "wav", "mp3")
    }
}
