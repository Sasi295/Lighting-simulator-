package com.example.model

import androidx.compose.ui.graphics.Color

/**
 * Defines a single pulse in a lightning strike sequence.
 * @param onDurationMs Time the flash is ON in milliseconds.
 * @param offDurationMs Time the flash is OFF before next pulse in milliseconds.
 * @param intensity Relative brightness from 0.1f to 1.0f.
 */
data class FlashPulse(
    val onDurationMs: Long,
    val offDurationMs: Long = 0L,
    val intensity: Float = 1.0f
)

/**
 * Flash output source selection.
 */
enum class FlashSource(val label: String, val description: String) {
    HARDWARE_LED("Back Flash", "High-intensity rear camera LED"),
    SCREEN_LIGHT("Screen Softbox", "Full-screen diffused storm light"),
    DUAL("Dual Flash", "Both LED and screen simultaneously")
}

/**
 * Color temperature tint for screen flash mode.
 */
enum class ScreenColorTint(val label: String, val color: Color, val kelvin: String) {
    DAYLIGHT_STORM("Cool Daylight", Color(0xFFF0F8FF), "6500K"),
    ELECTRIC_BLUE("Electric Cyan", Color(0xFF00E5FF), "8000K+"),
    STORM_VIOLET("Deep Violet", Color(0xFFB388FF), "Atmospheric"),
    HEAT_LIGHTNING("Heat Amber", Color(0xFFFFB74D), "Warm 3200K"),
    PURE_WHITE("Studio Neutral", Color(0xFFFFFFFF), "5500K")
}

/**
 * Pre-configured lightning strike patterns modeling atmospheric electrical discharges.
 */
enum class LightningPreset(
    val title: String,
    val subtitle: String,
    val pulses: List<FlashPulse>
) {
    DIRECT_BOLT(
        title = "Direct Bolt",
        subtitle = "Pre-leader flash followed by intense main strike",
        pulses = listOf(
            FlashPulse(onDurationMs = 20, offDurationMs = 25, intensity = 0.5f),
            FlashPulse(onDurationMs = 120, offDurationMs = 35, intensity = 1.0f),
            FlashPulse(onDurationMs = 40, offDurationMs = 0, intensity = 0.7f)
        )
    ),
    FORKED_STRIKE(
        title = "Forked Strike",
        subtitle = "Violent double-discharge with rapid stutter",
        pulses = listOf(
            FlashPulse(onDurationMs = 15, offDurationMs = 20, intensity = 0.4f),
            FlashPulse(onDurationMs = 70, offDurationMs = 30, intensity = 0.9f),
            FlashPulse(onDurationMs = 25, offDurationMs = 20, intensity = 0.6f),
            FlashPulse(onDurationMs = 100, offDurationMs = 0, intensity = 1.0f)
        )
    ),
    SHEET_LIGHTNING(
        title = "Sheet / Cloud",
        subtitle = "Diffused rhythmic flicker through storm clouds",
        pulses = listOf(
            FlashPulse(onDurationMs = 45, offDurationMs = 30, intensity = 0.6f),
            FlashPulse(onDurationMs = 50, offDurationMs = 40, intensity = 0.8f),
            FlashPulse(onDurationMs = 35, offDurationMs = 25, intensity = 0.5f),
            FlashPulse(onDurationMs = 80, offDurationMs = 0, intensity = 0.9f)
        )
    ),
    SUPERCELL(
        title = "Supercell Barrage",
        subtitle = "Continuous chaotic multi-branch electrical storm",
        pulses = listOf(
            FlashPulse(onDurationMs = 30, offDurationMs = 20, intensity = 0.7f),
            FlashPulse(onDurationMs = 90, offDurationMs = 30, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 25, intensity = 0.5f),
            FlashPulse(onDurationMs = 40, offDurationMs = 20, intensity = 0.8f),
            FlashPulse(onDurationMs = 130, offDurationMs = 35, intensity = 1.0f),
            FlashPulse(onDurationMs = 50, offDurationMs = 0, intensity = 0.6f)
        )
    ),
    HIGH_SPEED_STROBE(
        title = "Strobe 10Hz",
        subtitle = "Freeze-motion high speed photography strobe",
        pulses = listOf(
            FlashPulse(onDurationMs = 25, offDurationMs = 75, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 75, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 75, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 75, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 75, intensity = 1.0f),
            FlashPulse(onDurationMs = 25, offDurationMs = 0, intensity = 1.0f)
        )
    )
}

/**
 * Operating mode of the simulator.
 */
enum class StormMode(val label: String) {
    MANUAL("Manual Strike"),
    AUTO_STORM("Auto Storm"),
    STROBE("Action Strobe")
}

/**
 * Interval setting for Auto Storm mode.
 */
enum class AutoInterval(val label: String, val minSec: Int, val maxSec: Int) {
    FREQUENT("Frequent (1-3s)", 1, 3),
    NATURAL("Natural (3-7s)", 3, 7),
    OCCASIONAL("Occasional (7-15s)", 7, 15)
}
