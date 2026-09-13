package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FlashPulse
import com.example.model.LightningPreset
import com.example.ui.theme.FlashActiveYellow
import com.example.ui.theme.LightningAmber
import com.example.ui.theme.LightningBorder
import com.example.ui.theme.LightningCyan
import com.example.ui.theme.LightningCyanGlow
import com.example.ui.theme.LightningGreen
import com.example.ui.theme.LightningSurface
import com.example.ui.theme.LightningSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

/**
 * Atmospheric Telemetry & Lightning Discharge Waveform monitor.
 * Displays real-time pulse sequence waveform and camera shutter synchronization metrics.
 */
@Composable
fun LightningVisualizer(
    preset: LightningPreset,
    isStriking: Boolean,
    isTorchOn: Boolean,
    totalStrikes: Int,
    lastDurationMs: Long,
    isHardwareAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val idleGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    val activeColor by animateColorAsState(
        targetValue = if (isStriking || isTorchOn) FlashActiveYellow else LightningCyan,
        animationSpec = tween(durationMillis = 50),
        label = "activeColor"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                width = 1.dp,
                color = if (isStriking) activeColor else LightningBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("lightning_visualizer_card"),
        color = LightningSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Status indicator & hardware flash badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                if (isStriking || isTorchOn) FlashActiveYellow
                                else if (isHardwareAvailable) LightningGreen.copy(alpha = idleGlow)
                                else Color(0xFF9E9E9E)
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isStriking) "DISCHARGING" else "STROBE READY",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = if (isStriking) FlashActiveYellow else TextPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightningCyanGlow)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (isHardwareAvailable) "CAMERA LED FLASH" else "SCREEN SOFTBOX",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = LightningCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pulse Waveform Timeline
            PulseTimelineView(
                pulses = preset.pulses,
                isStriking = isStriking
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3-Column Telemetry Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val totalSequenceMs = preset.pulses.sumOf { it.onDurationMs + it.offDurationMs }
                val recommendedShutter = when {
                    totalSequenceMs <= 60L -> "1/125s"
                    totalSequenceMs <= 120L -> "1/60s"
                    totalSequenceMs <= 250L -> "1/30s"
                    totalSequenceMs <= 500L -> "1/15s"
                    else -> "1/4s"
                }

                TelemetryStatTile(
                    label = "SYNC SHUTTER",
                    value = recommendedShutter,
                    subtext = "REC SPEED",
                    icon = Icons.Default.CameraAlt,
                    accentColor = LightningCyan,
                    modifier = Modifier.weight(1f)
                )

                TelemetryStatTile(
                    label = "SEQUENCE",
                    value = "${totalSequenceMs}ms",
                    subtext = "${preset.pulses.size} BURSTS",
                    icon = Icons.Default.Timer,
                    accentColor = LightningAmber,
                    modifier = Modifier.weight(1f)
                )

                TelemetryStatTile(
                    label = "DISCHARGES",
                    value = "$totalStrikes",
                    subtext = if (lastDurationMs > 0) "${lastDurationMs}ms" else "READY",
                    icon = Icons.Default.Bolt,
                    accentColor = LightningGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PulseTimelineView(
    pulses: List<FlashPulse>,
    isStriking: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LightningSurfaceVariant)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "WAVEFORM DISCHARGE PROFILE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "${pulses.size} PULSE BURSTS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = LightningCyan
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Visualizer waveform bar tracks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            pulses.forEachIndexed { index, pulse ->
                val barHeightFrac = pulse.intensity.coerceIn(0.25f, 1.0f)
                val barColor = when {
                    isStriking -> FlashActiveYellow
                    pulse.intensity > 0.8f -> LightningCyan
                    else -> LightningCyan.copy(alpha = 0.65f)
                }

                Box(
                    modifier = Modifier
                        .weight(pulse.onDurationMs.coerceAtLeast(15L).toFloat())
                        .fillMaxHeight(barHeightFrac)
                        .clip(RoundedCornerShape(6.dp))
                        .background(barColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (pulse.onDurationMs > 40L) {
                        Text(
                            text = "${pulse.onDurationMs}ms",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isStriking) Color.Black else Color.White
                        )
                    }
                }

                // Spacing interval between pulses
                if (pulse.offDurationMs > 0 && index < pulses.size - 1) {
                    Box(
                        modifier = Modifier
                            .weight((pulse.offDurationMs.toFloat() * 0.75f).coerceAtLeast(8f))
                            .height(2.dp)
                            .background(LightningBorder)
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryStatTile(
    label: String,
    value: String,
    subtext: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(LightningSurfaceVariant),
        color = LightningSurfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Text(
                text = subtext,
                fontSize = 9.sp,
                color = TextTertiary
            )
        }
    }
}
