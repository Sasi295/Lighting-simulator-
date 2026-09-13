package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AutoInterval
import com.example.model.FlashSource
import com.example.model.LightningPreset
import com.example.model.ScreenColorTint
import com.example.model.StormMode
import com.example.ui.LightningUiState
import com.example.ui.theme.FlashActiveYellow
import com.example.ui.theme.LightningAmber
import com.example.ui.theme.LightningBorder
import com.example.ui.theme.LightningCyan
import com.example.ui.theme.LightningCyanGlow
import com.example.ui.theme.LightningGreen
import com.example.ui.theme.LightningRed
import com.example.ui.theme.LightningSurface
import com.example.ui.theme.LightningSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

/**
 * Atmospheric Lightning Flash Control Suite:
 * - High-energy tactile discharge trigger button
 * - Shutter sync countdown timers
 * - Capture mode selection
 * - Emitter source & screen gel softbox controls
 * - Multi-burst discharge profile presets
 * - Sound and tactile rumble toggles
 */
@Composable
fun LightningControls(
    uiState: LightningUiState,
    onInstantStrike: () -> Unit,
    onCountdownStrike: (Int) -> Unit,
    onCancelCountdown: () -> Unit,
    onToggleAutoStorm: () -> Unit,
    onSelectPreset: (LightningPreset) -> Unit,
    onSelectMode: (StormMode) -> Unit,
    onSelectFlashSource: (FlashSource) -> Unit,
    onSelectScreenTint: (ScreenColorTint) -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    onSelectAutoInterval: (AutoInterval) -> Unit,
    onEnterLightPanel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High-energy tactile discharge trigger
        TactileShutterTriggerSection(
            isStriking = uiState.isStriking,
            isAutoRunning = uiState.isAutoRunning,
            countdownRemaining = uiState.countdownRemaining,
            onInstantStrike = onInstantStrike,
            onCancelCountdown = onCancelCountdown,
            onToggleAutoStorm = onToggleAutoStorm,
            stormMode = uiState.stormMode
        )

        // Shutter Sync Timer Pills
        if (uiState.stormMode == StormMode.MANUAL) {
            ShutterSyncDelayPills(
                countdownRemaining = uiState.countdownRemaining,
                onCountdownStrike = onCountdownStrike
            )
        }

        // Operating Mode Segmented Bar
        SegmentedModeBar(
            currentMode = uiState.stormMode,
            onSelectMode = onSelectMode
        )

        // Light Source Emitter
        LightSourceCard(
            selectedSource = uiState.flashSource,
            isHardwareAvailable = uiState.isHardwareFlashAvailable,
            selectedTint = uiState.screenColorTint,
            onSelectSource = onSelectFlashSource,
            onSelectTint = onSelectScreenTint,
            onEnterLightPanel = onEnterLightPanel
        )

        // Discharge Profile Presets or Auto Storm Intervals
        if (uiState.stormMode == StormMode.AUTO_STORM) {
            AutoFrequencyCard(
                selectedInterval = uiState.autoInterval,
                onSelectInterval = onSelectAutoInterval
            )
        } else {
            PresetsGroupCard(
                selectedPreset = uiState.selectedPreset,
                onSelectPreset = onSelectPreset
            )
        }

        // Sensory Settings Card
        SensorySettingsCard(
            soundEnabled = uiState.soundEnabled,
            vibrationEnabled = uiState.vibrationEnabled,
            onToggleSound = onToggleSound,
            onToggleVibration = onToggleVibration
        )
    }
}

@Composable
private fun TactileShutterTriggerSection(
    isStriking: Boolean,
    isAutoRunning: Boolean,
    countdownRemaining: Int?,
    onInstantStrike: () -> Unit,
    onCancelCountdown: () -> Unit,
    onToggleAutoStorm: () -> Unit,
    stormMode: StormMode
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shutter")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shutterScale"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (countdownRemaining != null) {
            Surface(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .border(3.dp, LightningAmber, CircleShape)
                    .testTag("countdown_timer_circle"),
                color = LightningSurface
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$countdownRemaining",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightningAmber
                    )
                    Text(
                        text = "SYNCING FLASH",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    IconButton(
                        onClick = onCancelCountdown,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("cancel_countdown_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel countdown",
                            tint = LightningRed
                        )
                    }
                }
            }
        } else if (stormMode == StormMode.AUTO_STORM) {
            Button(
                onClick = onToggleAutoStorm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("auto_storm_toggle_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isAutoRunning) LightningRed else LightningCyan,
                    contentColor = if (isAutoRunning) Color.White else Color.Black
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = if (isAutoRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (isAutoRunning) "STOP AUTO SIMULATION" else "START AUTO STORM LOOP",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        } else {
            val ringColor by animateColorAsState(
                targetValue = if (isStriking) FlashActiveYellow else LightningCyan,
                label = "ringColor"
            )

            Box(
                modifier = Modifier
                    .size(145.dp)
                    .scale(if (isStriking) 1.07f else pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ringColor.copy(alpha = if (isStriking) 0.55f else 0.22f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = onInstantStrike,
                    modifier = Modifier
                        .size(118.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            color = if (isStriking) FlashActiveYellow else LightningCyan,
                            shape = CircleShape
                        )
                        .testTag("strike_lightning_button"),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier.padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isStriking) FlashActiveYellow else LightningCyan
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Trigger lightning strike",
                                    tint = Color.Black,
                                    modifier = Modifier.size(38.dp)
                                )
                                Text(
                                    text = if (isStriking) "FLASH" else "STRIKE",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedModeBar(
    currentMode: StormMode,
    onSelectMode: (StormMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "CAPTURE MODE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, LightningBorder, RoundedCornerShape(12.dp)),
            color = LightningSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StormMode.entries.forEach { mode ->
                    val isSelected = currentMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) LightningCyan else Color.Transparent)
                            .clickable { onSelectMode(mode) }
                            .padding(vertical = 7.dp)
                            .testTag("mode_chip_${mode.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) Color.Black else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShutterSyncDelayPills(
    countdownRemaining: Int?,
    onCountdownStrike: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "SHUTTER DELAY TIMER",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val timers = listOf(3, 5, 10)
            timers.forEach { seconds ->
                val isSelected = countdownRemaining == seconds
                Surface(
                    onClick = { onCountdownStrike(seconds) },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) LightningCyan else LightningBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .testTag("sync_timer_${seconds}s_button"),
                    color = if (isSelected) LightningCyan else LightningSurface
                ) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${seconds}s Delay",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.Black else TextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LightSourceCard(
    selectedSource: FlashSource,
    isHardwareAvailable: Boolean,
    selectedTint: ScreenColorTint,
    onSelectSource: (FlashSource) -> Unit,
    onSelectTint: (ScreenColorTint) -> Unit,
    onEnterLightPanel: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, LightningBorder, RoundedCornerShape(16.dp)),
        color = LightningSurface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIGHT EMITTER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.8.sp
                )

                Surface(
                    onClick = onEnterLightPanel,
                    shape = RoundedCornerShape(8.dp),
                    color = LightningCyanGlow,
                    modifier = Modifier.testTag("full_panel_mode_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = null,
                            tint = LightningCyan,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "FULL SOFTBOX",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = LightningCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Source selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlashSource.entries.forEach { source ->
                    val isSelected = selectedSource == source
                    val enabled = source != FlashSource.HARDWARE_LED || isHardwareAvailable

                    Surface(
                        onClick = { if (enabled) onSelectSource(source) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) LightningCyan else LightningBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .testTag("source_chip_${source.name}"),
                        color = if (isSelected) LightningCyan else LightningSurfaceVariant
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = source.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    !enabled -> TextTertiary
                                    isSelected -> Color.Black
                                    else -> TextPrimary
                                }
                            )
                        }
                    }
                }
            }

            // Screen Softbox Color Temperature Swatches
            AnimatedVisibility(visible = selectedSource != FlashSource.HARDWARE_LED) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = "COLOR TEMPERATURE PRESET",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ScreenColorTint.entries.forEach { tint ->
                            val isChosen = selectedTint == tint
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(tint.color)
                                    .border(
                                        width = if (isChosen) 3.dp else 1.dp,
                                        color = if (isChosen) LightningCyan else LightningBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectTint(tint) }
                                    .testTag("color_tint_${tint.name}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChosen) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetsGroupCard(
    selectedPreset: LightningPreset,
    onSelectPreset: (LightningPreset) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "DISCHARGE PROFILES",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, LightningBorder, RoundedCornerShape(16.dp)),
            color = LightningSurface
        ) {
            Column {
                val presets = listOf(
                    LightningPreset.DIRECT_BOLT,
                    LightningPreset.FORKED_STRIKE,
                    LightningPreset.SHEET_LIGHTNING,
                    LightningPreset.SUPERCELL
                )

                presets.forEachIndexed { index, preset ->
                    val isSelected = selectedPreset == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 16.dp, vertical = 13.dp)
                            .testTag("preset_card_${preset.name}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.title,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) LightningCyan else TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = preset.subtitle,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) LightningCyanGlow else LightningSurfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${preset.pulses.size} pulses",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) LightningCyan else TextSecondary
                            )
                        }
                    }

                    if (index < presets.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.8.dp,
                            color = LightningBorder
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoFrequencyCard(
    selectedInterval: AutoInterval,
    onSelectInterval: (AutoInterval) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "STRIKE REPEAT INTERVAL",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, LightningBorder, RoundedCornerShape(16.dp)),
            color = LightningSurface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AutoInterval.entries.forEach { interval ->
                    val isSelected = selectedInterval == interval
                    Surface(
                        onClick = { onSelectInterval(interval) },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) LightningAmber else LightningBorder,
                                shape = RoundedCornerShape(10.dp)
                            ),
                        color = if (isSelected) LightningAmber else LightningSurfaceVariant
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = interval.label,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.Black else TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorySettingsCard(
    soundEnabled: Boolean,
    vibrationEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "SENSORY & AMBIANCE",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            letterSpacing = 0.8.sp,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, LightningBorder, RoundedCornerShape(16.dp)),
            color = LightningSurface
        ) {
            Column {
                // Thunder Audio Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSound() }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("sound_toggle_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(LightningCyanGlow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SurroundSound,
                                contentDescription = null,
                                tint = LightningCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "Synchronized Thunder Audio",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (soundEnabled) "Acoustic rumble syncs with flash duration" else "Muted for silent studio sets",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = { onToggleSound() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = LightningCyan,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = LightningSurfaceVariant
                        )
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.8.dp,
                    color = LightningBorder
                )

                // Haptic Rumble Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleVibration() }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("vibration_toggle_button"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x287C4DFF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Vibration,
                                contentDescription = null,
                                tint = Color(0xFFB388FF),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "Haptic Lightning Rumble",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            Text(
                                text = if (vibrationEnabled) "Tactile discharge impulse feedback" else "Haptics disabled",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = { onToggleVibration() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = LightningCyan,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = LightningSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}
