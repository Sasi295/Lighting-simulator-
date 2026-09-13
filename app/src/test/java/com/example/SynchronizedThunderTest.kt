package com.example

import com.example.model.FlashPulse
import com.example.model.LightningPreset
import com.example.service.ThunderAudioPlayer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SynchronizedThunderTest {

    @Test
    fun testPresetPulseDurationsAndCount() {
        val boltPulses = LightningPreset.DIRECT_BOLT.pulses
        assertTrue(boltPulses.isNotEmpty())
        val totalMs = boltPulses.sumOf { it.onDurationMs + it.offDurationMs }
        assertTrue("Direct bolt duration should be greater than 100ms", totalMs > 100L)

        val strobePulses = LightningPreset.HIGH_SPEED_STROBE.pulses
        assertEquals(6, strobePulses.size)
    }

    @Test
    fun testSynchronizedThunderPlayback() = runBlocking {
        val player = ThunderAudioPlayer()
        val pulses = listOf(
            FlashPulse(onDurationMs = 25L, offDurationMs = 35L, intensity = 0.5f),
            FlashPulse(onDurationMs = 90L, offDurationMs = 40L, intensity = 1.0f)
        )
        // Should synthesize and process PCM without throwing exceptions
        player.playSynchronizedThunder(pulses, 1.0f)
        assertTrue(true)
    }
}
