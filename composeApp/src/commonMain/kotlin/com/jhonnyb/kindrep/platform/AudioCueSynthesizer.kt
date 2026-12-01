package com.jhonnyb.kindrep.platform

import com.jhonnyb.kindrep.domain.service.AudioCueKeys
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object AudioCueSynthesizer {
    const val SAMPLE_RATE_HZ: Int = 44_100
    const val CHANNEL_COUNT: Int = 1
    const val BITS_PER_SAMPLE: Int = 16
    const val WAV_HEADER_SIZE_BYTES: Int = 44

    private const val PEAK_AMPLITUDE_RATIO: Double = 0.55
    private const val SECOND_HARMONIC_WEIGHT: Double = 0.18
    private const val ENVELOPE_EDGE_RATIO: Double = 0.22
    private const val MAX_PCM_16_VALUE: Double = 32_767.0

    private const val NOTE_C5_HZ: Double = 523.25
    private const val NOTE_D5_HZ: Double = 587.33
    private const val NOTE_E5_HZ: Double = 659.25
    private const val NOTE_G5_HZ: Double = 783.99

    private data class ToneSegment(
        val frequencyHz: Double,
        val durationMilliseconds: Int,
    )

    fun synthesizePcm16(cueKey: String): ShortArray {
        val normalizedKey = cueKey.trim()
        if (normalizedKey.isEmpty()) return ShortArray(0)

        val segments = segmentsForCue(normalizedKey)
        val totalSamples = segments.sumOf { sampleCountForMilliseconds(it.durationMilliseconds) }
        val output = ShortArray(totalSamples)

        var writeOffset = 0
        for (segment in segments) {
            val segmentSamples = sampleCountForMilliseconds(segment.durationMilliseconds)
            if (segment.frequencyHz > 0.0) {
                writeWarmTone(
                    target = output,
                    offset = writeOffset,
                    length = segmentSamples,
                    frequencyHz = segment.frequencyHz,
                )
            }
            writeOffset += segmentSamples
        }
        return output
    }

    fun synthesizeWavBytes(cueKey: String): ByteArray {
        val pcmSamples = synthesizePcm16(cueKey)
        return encodeWav(pcmSamples)
    }

    fun encodeWav(pcmSamples: ShortArray): ByteArray {
        if (pcmSamples.isEmpty()) return ByteArray(0)

        val dataSizeBytes = pcmSamples.size * (BITS_PER_SAMPLE / 8)
        val byteRate = SAMPLE_RATE_HZ * CHANNEL_COUNT * (BITS_PER_SAMPLE / 8)
        val blockAlign = CHANNEL_COUNT * (BITS_PER_SAMPLE / 8)
        val riffChunkSize = 36 + dataSizeBytes

        val wavBytes = ByteArray(WAV_HEADER_SIZE_BYTES + dataSizeBytes)
        writeAscii(wavBytes, 0, "RIFF")
        writeIntLittleEndian(wavBytes, 4, riffChunkSize)
        writeAscii(wavBytes, 8, "WAVE")
        writeAscii(wavBytes, 12, "fmt ")
        writeIntLittleEndian(wavBytes, 16, 16)
        writeShortLittleEndian(wavBytes, 20, 1)
        writeShortLittleEndian(wavBytes, 22, CHANNEL_COUNT)
        writeIntLittleEndian(wavBytes, 24, SAMPLE_RATE_HZ)
        writeIntLittleEndian(wavBytes, 28, byteRate)
        writeShortLittleEndian(wavBytes, 32, blockAlign)
        writeShortLittleEndian(wavBytes, 34, BITS_PER_SAMPLE)
        writeAscii(wavBytes, 36, "data")
        writeIntLittleEndian(wavBytes, 40, dataSizeBytes)

        var byteIndex = WAV_HEADER_SIZE_BYTES
        for (sample in pcmSamples) {
            val value = sample.toInt()
            wavBytes[byteIndex++] = (value and 0xFF).toByte()
            wavBytes[byteIndex++] = ((value shr 8) and 0xFF).toByte()
        }
        return wavBytes
    }

    private fun segmentsForCue(normalizedKey: String): List<ToneSegment> = when (normalizedKey) {
        AudioCueKeys.READY -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 25),
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 170),
        )

        AudioCueKeys.SWITCH_SIDES -> listOf(
            ToneSegment(frequencyHz = NOTE_D5_HZ, durationMilliseconds = 110),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 60),
            ToneSegment(frequencyHz = NOTE_D5_HZ, durationMilliseconds = 110),
        )

        AudioCueKeys.BREAK_START -> listOf(
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 25),
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 180),
        )

        AudioCueKeys.SESSION_COMPLETE -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 20),
            ToneSegment(frequencyHz = NOTE_E5_HZ, durationMilliseconds = 120),
            ToneSegment(frequencyHz = 0.0, durationMilliseconds = 20),
            ToneSegment(frequencyHz = NOTE_G5_HZ, durationMilliseconds = 220),
        )

        else -> listOf(
            ToneSegment(frequencyHz = NOTE_C5_HZ, durationMilliseconds = 140),
        )
    }

    private fun writeWarmTone(
        target: ShortArray,
        offset: Int,
        length: Int,
        frequencyHz: Double,
    ) {
        if (length <= 0) return
        val fadeSamples = (length * ENVELOPE_EDGE_RATIO).roundToInt().coerceAtLeast(1)
        val normalization = 1.0 / (1.0 + SECOND_HARMONIC_WEIGHT)

        for (index in 0 until length) {
            val timeSeconds = index.toDouble() / SAMPLE_RATE_HZ.toDouble()
            val fundamental = sin(2.0 * PI * frequencyHz * timeSeconds)
            val harmonic = sin(2.0 * PI * frequencyHz * 2.0 * timeSeconds)
            val blendedWave = (fundamental + SECOND_HARMONIC_WEIGHT * harmonic) * normalization

            val envelope = when {
                index < fadeSamples -> 0.5 * (1.0 - cos(PI * index.toDouble() / fadeSamples.toDouble()))
                index >= length - fadeSamples -> {
                    val remaining = (length - 1 - index).coerceAtLeast(0)
                    0.5 * (1.0 - cos(PI * remaining.toDouble() / fadeSamples.toDouble()))
                }
                else -> 1.0
            }

            val scaledSample = (blendedWave * envelope * PEAK_AMPLITUDE_RATIO * MAX_PCM_16_VALUE)
                .roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            target[offset + index] = scaledSample.toShort()
        }
    }

    private fun sampleCountForMilliseconds(durationMilliseconds: Int): Int =
        ((SAMPLE_RATE_HZ.toLong() * durationMilliseconds.coerceAtLeast(0).toLong()) / 1_000L).toInt()

    private fun writeAscii(buffer: ByteArray, offset: Int, text: String) {
        for (index in text.indices) {
            buffer[offset + index] = text[index].code.toByte()
        }
    }

    private fun writeIntLittleEndian(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value shr 8) and 0xFF).toByte()
        buffer[offset + 2] = ((value shr 16) and 0xFF).toByte()
        buffer[offset + 3] = ((value shr 24) and 0xFF).toByte()
    }

    private fun writeShortLittleEndian(buffer: ByteArray, offset: Int, value: Int) {
        buffer[offset] = (value and 0xFF).toByte()
        buffer[offset + 1] = ((value shr 8) and 0xFF).toByte()
    }

    internal fun peakAbsoluteAmplitude(samples: ShortArray): Int {
        var peak = 0
        for (sample in samples) {
            val magnitude = abs(sample.toInt())
            if (magnitude > peak) peak = magnitude
        }
        return peak
    }
}
