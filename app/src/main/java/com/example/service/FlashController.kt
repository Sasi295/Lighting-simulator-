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
                // Ignore camera inspection errors
            }
        }

        cameraIdWithFlash = foundId
        isHardwareFlashAvailable = foundId != null

        // Listen to torch state changes from the OS
        cameraManager?.registerTorchCallback(object : CameraManager.TorchCallback() {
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
        }, null)
    }

    /**
     * Executes a lightning strike sequence across the selected source (Hardware LED, Screen, or Both).
     */
    suspend fun executeStrike(
        pulses: List<FlashPulse>,
        flashSource: FlashSource,
        soundEnabled: Boolean,
        vibrationEnabled: Boolean,
        scope: CoroutineScope
    ) = withContext(Dispatchers.Default) {
        if (soundEnabled) {
            scope.launch {
                thunderAudioPlayer.playSynchronizedThunder(pulses = pulses, globalIntensity = 1.0f)
            }
        }

        val useHardware = (flashSource == FlashSource.HARDWARE_LED || flashSource == FlashSource.DUAL) && isHardwareFlashAvailable
        val useScreen = flashSource == FlashSource.SCREEN_LIGHT || flashSource == FlashSource.DUAL || !isHardwareFlashAvailable

        try {
            for (pulse in pulses) {
                // Pulse ON
                _screenFlashIntensity.value = pulse.intensity
                if (useScreen) {
                    _isScreenFlashActive.value = true
                }
                if (useHardware) {
                    setTorch(true, pulse.intensity)
                }
                if (vibrationEnabled) {
                    vibrateImpulse(pulse.onDurationMs)
                }

                delay(pulse.onDurationMs)

                // Pulse OFF
                if (useScreen) {
                    _isScreenFlashActive.value = false
                }
                if (useHardware) {
                    setTorch(false)
                }

                if (pulse.offDurationMs > 0) {
                    delay(pulse.offDurationMs)
                }
            }
        } finally {
            // Safety guarantee: ensure flash and screen are always turned off
            _isScreenFlashActive.value = false
            if (useHardware) {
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
                    val targetLevel = (maxLevel * intensity).toInt().coerceIn(1, maxLevel)
                    cm.turnOnTorchWithStrengthLevel(cid, targetLevel)
                    return
                }
            }
            cm.setTorchMode(cid, enabled)
        } catch (_: Exception) {
            // Camera hardware might be busy or in use
        }
    }

    private fun vibrateImpulse(durationMs: Long) {
        vibrator ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createOneShot(
                    durationMs.coerceIn(10L, 250L),
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs.coerceIn(10L, 250L))
            }
        } catch (_: Exception) {
            // Vibration restricted or unavailable
        }
    }

    fun release() {
        setTorch(false)
        _isScreenFlashActive.value = false
    }
}
