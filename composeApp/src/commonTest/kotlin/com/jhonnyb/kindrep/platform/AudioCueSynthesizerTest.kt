package com.jhonnyb.kindrep.platform

import com.jhonnyb.kindrep.domain.service.AudioCueKeys
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AudioCueSynthesizerTest {

    @Test
    fun allStandardCueKeysSynthesizeNonEmptyCalmPcmBuffers() {
        val cueKeys = listOf(
            AudioCueKeys.READY,
            AudioCueKeys.SWITCH_SIDES,
            AudioCueKeys.BREAK_START,
            AudioCueKeys.SESSION_COMPLETE,
        )

        cueKeys.forEach { cueKey ->
            val pcm = AudioCueSynthesizer.synthesizePcm16(cueKey)
            assertTrue(pcm.isNotEmpty(), "Expected non-empty PCM buffer for $cueKey")

            val peak = AudioCueSynthesizer.peakAbsoluteAmplitude(pcm)
            assertTrue(peak in 10_000..22_000, "Expected calm audible non-clipping peak for $cueKey, got $peak")
            assertTrue(abs(pcm.first().toInt()) <= 2, "Expected zero-click start edge for $cueKey")
            assertTrue(abs(pcm.last().toInt()) <= 2, "Expected zero-click end edge for $cueKey")
        }
    }

    @Test
    fun sessionCompleteChimeIsLongerThanShortTransitionCues() {
        val readySamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.READY).size
        val switchSidesSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.SWITCH_SIDES).size
        val completeSamples = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.SESSION_COMPLETE).size

        assertTrue(completeSamples > readySamples)
        assertTrue(completeSamples > switchSidesSamples)
    }

    @Test
    fun blankCueKeyReturnsEmptyPcmAndEmptyWav() {
        assertEquals(0, AudioCueSynthesizer.synthesizePcm16("").size)
        assertEquals(0, AudioCueSynthesizer.synthesizePcm16("   ").size)
        assertEquals(0, AudioCueSynthesizer.synthesizeWavBytes(" ").size)
    }

    @Test
    fun unknownCueKeyFallsBackToSafeGentleSingleTone() {
        val pcm = AudioCueSynthesizer.synthesizePcm16("custom_future_cue")

        assertTrue(pcm.isNotEmpty())
        assertTrue(AudioCueSynthesizer.peakAbsoluteAmplitude(pcm) in 10_000..22_000)
    }

    @Test
    fun wavEncodingProducesValidRiffWaveHeaderAndMatchingPayloadLength() {
        val pcm = AudioCueSynthesizer.synthesizePcm16(AudioCueKeys.READY)
        val wav = AudioCueSynthesizer.encodeWav(pcm)

        assertEquals(AudioCueSynthesizer.WAV_HEADER_SIZE_BYTES + pcm.size * 2, wav.size)
        assertEquals("RIFF", wav.copyOfRange(0, 4).decodeToString())
        assertEquals("WAVE", wav.copyOfRange(8, 12).decodeToString())
        assertEquals("fmt ", wav.copyOfRange(12, 16).decodeToString())
        assertEquals("data", wav.copyOfRange(36, 40).decodeToString())
        assertEquals(AudioCueSynthesizer.SAMPLE_RATE_HZ, readIntLittleEndian(wav, 24))
        assertEquals(pcm.size * 2, readIntLittleEndian(wav, 40))
    }

    private fun readIntLittleEndian(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)
}
