package com.example.service

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.FlashPulse
import com.example.model.FlashSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FlashController(private val context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val thunderAudioPlayer = ThunderAudioPlayer()

    private var cameraIdWithFlash: String? = null
    val isHardwareFlashAvailable: Boolean

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn.asStateFlow()

    private val _isScreenFlashActive = MutableStateFlow(false)
    val isScreenFlashActive: StateFlow<Boolean> = _isScreenFlashActive.asStateFlow()

    private val _screenFlashIntensity = MutableStateFlow(1.0f)
    val screenFlashIntensity: StateFlow<Float> = _screenFlashIntensity.asStateFlow()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vibratorManager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == cameraIdWithFlash) {
                _isTorchOn.value = enabled
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == cameraIdWithFlash) {
                _isTorchOn.value = false
            }
        }
    }

    init {
        val hasFeature = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)
        var foundId: String? = null

        if (cameraManager != null && hasFeature) {
            try {
                for (id in cameraManager.cameraIdList) {
                    val characteristics = cameraManager.getCameraCharacteristics(id)
                    val flashAvailable = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: false
                    val facing = characteristics.get(CameraCharacteristics.LENS_FACING)
                    if (flashAvailable && facing == CameraCharacteristics.LENS_FACING_BACK) {
                        foundId = id
                        break
                    } else if (flashAvailable && foundId == null) {
                        foundId = id
                    }
                }
            } catch (_: Exception) {
                // Ignore camera inspection errors and continue without hardware flash.
            }
        }

        cameraIdWithFlash = foundId
        isHardwareFlashAvailable = foundId != null

        try {
            cameraManager?.registerTorchCallback(torchCallback, null)
        } catch (_: Exception) {
            // Torch callback registration can fail on some devices; app still works.
        }
    }

    /**
     * Executes a lightning strike sequence across the selected source (hardware LED, screen, or both).
     */
    suspend fun executeStrike(
        pulses: List<FlashPulse>,
        flashSource: FlashSource,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        scope: CoroutineScope
    ) = withContext(Dispatchers.Default) {
        if (pulses.isEmpty()) return@withContext

        if (soundEnabled) {
            scope.launch {
                thunderAudioPlayer.playSynchronizedThunder(pulses = pulses, globalIntensity = 1.0f)
            }
        }

        val useHardware = (flashSource == FlashSource.HARDWARE_LED || flashSource == FlashSource.DUAL) && isHardwareFlashAvailable
        val useScreen = flashSource == FlashSource.SCREEN_LIGHT || flashSource == FlashSource.DUAL || !isHardwareFlashAvailable

        try {
            for (pulse in pulses) {
                val onMs = pulse.onDurationMs.coerceAtLeast(10L)
                val offMs = pulse.offDurationMs.coerceAtLeast(0L)

                // Pulse ON
                _screenFlashIntensity.value = pulse.intensity.coerceIn(0.1f, 1.0f)
                if (useScreen) {
                    _isScreenFlashActive.value = true
                }
                if (useHardware) {
                    setTorch(true, pulse.intensity)
                }
                if (vibrationEnabled) {
                    vibrateImpulse(onMs)
                }

                delay(onMs)

                // Pulse OFF
                if (useScreen) {
                    _isScreenFlashActive.value = false
                }
                if (useHardware) {
                    setTorch(false)
                }

                if (offMs > 0) {
                    delay(offMs)
                }
            }
        } finally {
            // Safety guarantee: always turn outputs off, including on cancellation.
            _isScreenFlashActive.value = false
            if (useHardware || isHardwareFlashAvailable) {
                setTorch(false)
            }
        }
    }

    private fun setTorch(enabled: Boolean, intensity: Float = 1.0f) {
        val cid = cameraIdWithFlash ?: return
        val cm = cameraManager ?: return
        try {
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val characteristics = cm.getCameraCharacteristics(cid)
                val maxLevel = characteristics.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                if (maxLevel > 1) {
                    val targetLevel = (maxLevel * intensity.coerceIn(0.1f, 1.0f)).toInt().coerceIn(1, maxLevel)
                    cm.turnOnTorchWithStrengthLevel(cid, targetLevel)
                    return
                }
            }
            cm.setTorchMode(cid, enabled)
        } catch (_: Exception) {
            // Camera hardware might be busy or temporarily unavailable.
        }
    }

    private fun vibrateImpulse(durationMs: Long) {
        val vib = vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(
                    durationMs.coerceIn(10L, 250L),
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs.coerceIn(10L, 250L))
            }
        } catch (_: Exception) {
            // Vibration may be restricted by device settings.
        }
    }

    /** Turns off active outputs (safe to call when app backgrounds). */
    fun stopActiveOutputs() {
        _isScreenFlashActive.value = false
        setTorch(false)
    }

    /** Fully releases resources used by this controller. */
    fun release() {
        stopActiveOutputs()
        try {
            cameraManager?.unregisterTorchCallback(torchCallback)
        } catch (_: Exception) {
            // Ignore if callback was never registered.
        }
    }
}
