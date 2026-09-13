package com.example.service

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.FlashPulse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Random
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes dynamic, realistic thunder acoustics using Android's AudioTrack PCM stream.
 * Specifically synchronized with the exact multi-pulse flash timing and intensity:
 * - Direct strike cracks / sharp thunderclaps corresponding to high-intensity flash bursts
 * - Rolling sub-bass atmospheric rumble tailored to the total duration of the lightning strike
 */
class ThunderAudioPlayer {
    private val sampleRate = 22050
    private val random = Random()

    /**
     * Synthesizes and plays a thunder effect matching the exact pulses, intensity, and duration.
     *
     * @param pulses The exact list of flash pulses in the lightning strike sequence.
     * @param globalIntensity Master intensity multiplier (0.0 to 1.0).
     */
    suspend fun playSynchronizedThunder(
        pulses: List<FlashPulse>,
        globalIntensity: Float = 1.0f
    ) = withContext(Dispatchers.IO) {
        var audioTrack: AudioTrack? = null
        try {
            // Calculate total flash sequence duration
            val flashDurationMs = pulses.sumOf { it.onDurationMs + it.offDurationMs }.coerceAtLeast(100L)
            
            // Peak intensity of the strike
            val maxPulseIntensity = pulses.maxOfOrNull { it.intensity } ?: 1.0f
            val effectiveIntensity = (maxPulseIntensity * globalIntensity).coerceIn(0.2f, 1.0f)

            // Duration of thunder rumble: proportional to the flash strike duration + realistic natural atmospheric decay
            // Longer/multiple flashes yield longer rolling thunder claps (from 1.2s up to 2.8s)
            val thunderDurationSeconds = (flashDurationMs / 1000f * 1.5f + 1.2f).coerceIn(1.2f, 3.2f)
            val numSamples = (sampleRate * thunderDurationSeconds).toInt()
            val buffer = ShortArray(numSamples)

            // Generate map of pulse strike offsets in sample count
            data class StrikeEvent(val sampleOffset: Int, val durationSamples: Int, val intensity: Float)
            val strikeEvents = mutableListOf<StrikeEvent>()
            var currentMs = 0L
            for (p in pulses) {
                val startSample = ((currentMs / 1000.0) * sampleRate).toInt().coerceAtMost(numSamples - 1)
                val durSamples = ((p.onDurationMs / 1000.0) * sampleRate).toInt()
                strikeEvents.add(StrikeEvent(startSample, durSamples, p.intensity))
                currentMs += p.onDurationMs + p.offDurationMs
            }

            // Low-pass brownian filter state for deep thunder rumble
            var brownVal = 0.0
            var crackleState = 0.0

            for (i in 0 until numSamples) {
                val tSec = i.toDouble() / sampleRate
                val normProgress = i.toDouble() / numSamples

                // Base atmospheric rumble envelope: exponential roll-off
                val rumbleDecay = exp(-2.2 * normProgress)
                val subBassLfo = 0.75 + 0.25 * sin(2.0 * PI * 4.0 * normProgress)

                // Pink/Brown noise generator
                val white = random.nextDouble() * 2.0 - 1.0
                brownVal = (brownVal + (0.04 * white)) / 1.04

                // Resonant acoustic sub-bass fundamental (42Hz - 58Hz)
                val subBass = sin(2.0 * PI * 48.0 * tSec) * 0.45

                var baseRumble = (brownVal * 1.6 + subBass) * rumbleDecay * subBassLfo

                // Synchronized thunderclap impacts corresponding to each lightning flash pulse
                var flashCracks = 0.0
                for (event in strikeEvents) {
                    val delta = i - event.sampleOffset
                    if (delta in 0..(sampleRate * 0.35).toInt()) {
                        val pulseT = delta.toDouble() / sampleRate
                        // Sharp explosive crack envelope (fast rise, high resonance)
                        val crackAttack = exp(-18.0 * pulseT)
                        crackleState = (crackleState + 0.15 * (random.nextDouble() * 2.0 - 1.0)) / 1.15
                        val crackTone = sin(2.0 * PI * (90.0 - 50.0 * pulseT) * pulseT)
                        flashCracks += (crackleState * 1.8 + crackTone * 0.8) * crackAttack * event.intensity
                    }
                }

                val mixed = (baseRumble * 0.7 + flashCracks * 0.75) * effectiveIntensity
                val clamped = mixed.coerceIn(-0.95, 0.95)
                buffer[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
            }

            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(numSamples * 2)

            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
        } catch (_: Exception) {
            // Audio synthesis fallback: fail silently if device restricts audio
        }
    }
}
