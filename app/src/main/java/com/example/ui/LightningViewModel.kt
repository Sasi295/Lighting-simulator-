package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AutoInterval
import com.example.model.FlashPulse
import com.example.model.FlashSource
import com.example.model.LightningPreset
import com.example.model.ScreenColorTint
import com.example.model.StormMode
import com.example.service.FlashController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Random

data class LightningUiState(
    val selectedPreset: LightningPreset = LightningPreset.DIRECT_BOLT,
    val stormMode: StormMode = StormMode.MANUAL,
    val flashSource: FlashSource = FlashSource.HARDWARE_LED,
    val screenColorTint: ScreenColorTint = ScreenColorTint.ELECTRIC_BLUE,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val autoInterval: AutoInterval = AutoInterval.NATURAL,
    val isStriking: Boolean = false,
    val isAutoRunning: Boolean = false,
    val countdownRemaining: Int? = null,
    val totalStrikesFired: Int = 0,
    val lastStrikeDurationMs: Long = 0L,
    val isHardwareFlashAvailable: Boolean = true,
    val isLightPanelMode: Boolean = false,
    val showTipsDialog: Boolean = false,
    // Custom strike builder parameters (reserved for future UI controls)
    val customBurstCount: Int = 3,
    val customOnDurationMs: Long = 60L,
    val customOffDurationMs: Long = 30L
)

class LightningViewModel(application: Application) : AndroidViewModel(application) {

    val flashController = FlashController(application.applicationContext)
    private val random = Random()

    private val _uiState = MutableStateFlow(
        LightningUiState(
            flashSource = if (flashController.isHardwareFlashAvailable) FlashSource.HARDWARE_LED else FlashSource.SCREEN_LIGHT,
            isHardwareFlashAvailable = flashController.isHardwareFlashAvailable
        )
    )
    val uiState: StateFlow<LightningUiState> = _uiState.asStateFlow()

    val isScreenFlashActive: StateFlow<Boolean> = flashController.isScreenFlashActive
    val screenFlashIntensity: StateFlow<Float> = flashController.screenFlashIntensity
    val isTorchOn: StateFlow<Boolean> = flashController.isTorchOn

    private var autoStormJob: Job? = null
    private var countdownJob: Job? = null
    private var strikeJob: Job? = null

    fun selectPreset(preset: LightningPreset) {
        _uiState.value = _uiState.value.copy(selectedPreset = preset)
    }

    fun selectStormMode(mode: StormMode) {
        if (_uiState.value.isAutoRunning && mode != StormMode.AUTO_STORM) {
            stopAutoStorm()
        }
        _uiState.value = _uiState.value.copy(stormMode = mode)
    }

    fun selectFlashSource(source: FlashSource) {
        _uiState.value = _uiState.value.copy(flashSource = source)
    }

    fun selectScreenColorTint(tint: ScreenColorTint) {
        _uiState.value = _uiState.value.copy(screenColorTint = tint)
    }

    fun toggleSound() {
        _uiState.value = _uiState.value.copy(soundEnabled = !_uiState.value.soundEnabled)
    }

    fun toggleVibration() {
        _uiState.value = _uiState.value.copy(vibrationEnabled = !_uiState.value.vibrationEnabled)
    }

    fun selectAutoInterval(interval: AutoInterval) {
        _uiState.value = _uiState.value.copy(autoInterval = interval)
    }

    fun setLightPanelMode(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isLightPanelMode = enabled)
    }

    fun setShowTipsDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showTipsDialog = show)
    }

    fun updateCustomParameters(burstCount: Int, onMs: Long, offMs: Long) {
        _uiState.value = _uiState.value.copy(
            customBurstCount = burstCount.coerceIn(1, 8),
            customOnDurationMs = onMs.coerceIn(10L, 300L),
            customOffDurationMs = offMs.coerceIn(10L, 200L)
        )
    }

    /**
     * Triggers an instant lightning strike using the currently selected mode/preset.
     */
    fun triggerInstantStrike() {
        if (_uiState.value.isStriking) return

        strikeJob?.cancel()
        strikeJob = viewModelScope.launch {
            executeStrikeSequence(getEffectivePulses())
        }
    }

    /**
     * Starts a countdown before firing a strike, so the user can sync camera exposure.
     */
    fun startCountdownStrike(seconds: Int) {
        if (_uiState.value.countdownRemaining != null || _uiState.value.isStriking) return

        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            try {
                val safeSeconds = seconds.coerceIn(1, 30)
                for (i in safeSeconds downTo 1) {
                    _uiState.value = _uiState.value.copy(countdownRemaining = i)
                    delay(1000L)
                }
                _uiState.value = _uiState.value.copy(countdownRemaining = null)
                executeStrikeSequence(getEffectivePulses())
            } finally {
                // If canceled mid-countdown, clear the timer UI state.
                if (_uiState.value.countdownRemaining != null) {
                    _uiState.value = _uiState.value.copy(countdownRemaining = null)
                }
            }
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _uiState.value = _uiState.value.copy(countdownRemaining = null)
    }

    /**
     * Toggles the automated storm simulation loop.
     */
    fun toggleAutoStorm() {
        if (_uiState.value.isAutoRunning) {
            stopAutoStorm()
        } else {
            startAutoStorm()
        }
    }

    private fun startAutoStorm() {
        _uiState.value = _uiState.value.copy(isAutoRunning = true)
        autoStormJob?.cancel()
        autoStormJob = viewModelScope.launch {
            while (_uiState.value.isAutoRunning) {
                executeStrikeSequence(getEffectivePulses())

                val minS = _uiState.value.autoInterval.minSec
                val maxS = _uiState.value.autoInterval.maxSec
                val delaySec = minS + random.nextInt((maxS - minS + 1).coerceAtLeast(1))
                delay(delaySec * 1000L)
            }
        }
    }

    fun stopAutoStorm() {
        autoStormJob?.cancel()
        autoStormJob = null
        _uiState.value = _uiState.value.copy(isAutoRunning = false)
        flashController.stopActiveOutputs()
    }

    private suspend fun executeStrikeSequence(pulses: List<FlashPulse>) {
        if (pulses.isEmpty()) return

        val totalMs = pulses.sumOf { it.onDurationMs.coerceAtLeast(0L) + it.offDurationMs.coerceAtLeast(0L) }
        _uiState.value = _uiState.value.copy(
            isStriking = true,
            totalStrikesFired = _uiState.value.totalStrikesFired + 1,
            lastStrikeDurationMs = totalMs
        )

        try {
            flashController.executeStrike(
                pulses = pulses,
                flashSource = _uiState.value.flashSource,
                soundEnabled = _uiState.value.soundEnabled,
                vibrationEnabled = _uiState.value.vibrationEnabled,
                scope = viewModelScope
            )
        } finally {
            _uiState.value = _uiState.value.copy(isStriking = false)
        }
    }

    private fun getEffectivePulses(): List<FlashPulse> {
        val state = _uiState.value
        return if (state.stormMode == StormMode.STROBE) {
            LightningPreset.HIGH_SPEED_STROBE.pulses
        } else {
            state.selectedPreset.pulses
        }
    }

    fun resetSessionCounter() {
        _uiState.value = _uiState.value.copy(totalStrikesFired = 0, lastStrikeDurationMs = 0L)
    }

    override fun onCleared() {
        super.onCleared()
        autoStormJob?.cancel()
        countdownJob?.cancel()
        strikeJob?.cancel()
        flashController.release()
    }
}
