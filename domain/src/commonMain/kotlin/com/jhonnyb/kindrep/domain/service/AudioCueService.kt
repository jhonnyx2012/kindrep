package com.jhonnyb.kindrep.domain.service

import com.jhonnyb.kindrep.domain.model.VoiceOption

interface AudioCueService {
    fun playCue(
        cueKey: String,
        spokenText: String? = null,
        voiceId: String? = null,
    )

    fun previewVoice(
        voiceId: String?,
        sampleText: String,
    )

    suspend fun getAvailableVoices(): List<VoiceOption>

    fun setAmbientPlaybackEnabled(enabled: Boolean)

    fun release()
}
