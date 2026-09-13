package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.LightningControls
import com.example.ui.components.LightningVisualizer
import com.example.ui.components.PhotographyGuideDialog
import com.example.ui.theme.LightningBorder
import com.example.ui.theme.LightningCyan
import com.example.ui.theme.LightningCyanGlow
import com.example.ui.theme.LightningNavyDark
import com.example.ui.theme.LightningSurface
import com.example.ui.theme.LightningSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary

/**
 * Main Atmospheric Lightning Studio Screen:
 * - High-energy storm visualizer
 * - Real-time pulse waveform monitor
 * - Multi-burst discharge presets and auto simulation
 * - Studio softbox and synchronized audio / rumble controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LightningScreen(
    viewModel: LightningViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val isScreenFlashActive by viewModel.isScreenFlashActive.collectAsState()
    val screenFlashIntensity by viewModel.screenFlashIntensity.collectAsState()
    val isTorchOn by viewModel.isTorchOn.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        if (uiState.isLightPanelMode) {
            // Dedicated Full-Screen Softbox Light Panel
            FullScreenLightPanel(
                uiState = uiState,
                isScreenFlashActive = isScreenFlashActive,
                screenFlashIntensity = screenFlashIntensity,
                onTriggerStrike = { viewModel.triggerInstantStrike() },
                onExitPanel = { viewModel.setLightPanelMode(false) }
            )
        } else {
            // Main Studio Screen
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(LightningCyanGlow),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = null,
                                        tint = LightningCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Lightning Flash",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Studio Strobe Simulator",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                onClick = { viewModel.resetSessionCounter() },
                                shape = CircleShape,
                                color = LightningSurfaceVariant,
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("reset_counter_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "Reset strike counter",
                                        tint = TextPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                onClick = { viewModel.setShowTipsDialog(true) },
                                shape = CircleShape,
                                color = LightningCyanGlow,
                                modifier = Modifier
                                    .size(38.dp)
                                    .padding(end = 4.dp)
                                    .testTag("tips_guide_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.HelpOutline,
                                        contentDescription = "Photo session guide",
                                        tint = LightningCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = LightningNavyDark,
                            titleContentColor = TextPrimary
                        )
                    )
                },
                containerColor = LightningNavyDark
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Atmospheric Storm Hero Card
                        AtmosphericHeroBannerCard()

                        // Telemetry & Waveform Visualizer
                        LightningVisualizer(
                            preset = uiState.selectedPreset,
                            isStriking = uiState.isStriking,
                            isTorchOn = isTorchOn,
                            totalStrikes = uiState.totalStrikesFired,
                            lastDurationMs = uiState.lastStrikeDurationMs,
                            isHardwareAvailable = uiState.isHardwareFlashAvailable
                        )

                        // Studio Controls
                        LightningControls(
                            uiState = uiState,
                            onInstantStrike = { viewModel.triggerInstantStrike() },
                            onCountdownStrike = { seconds -> viewModel.startCountdownStrike(seconds) },
                            onCancelCountdown = { viewModel.cancelCountdown() },
                            onToggleAutoStorm = { viewModel.toggleAutoStorm() },
                            onSelectPreset = { preset -> viewModel.selectPreset(preset) },
                            onSelectMode = { mode -> viewModel.selectStormMode(mode) },
                            onSelectFlashSource = { source -> viewModel.selectFlashSource(source) },
                            onSelectScreenTint = { tint -> viewModel.selectScreenColorTint(tint) },
                            onToggleSound = { viewModel.toggleSound() },
                            onToggleVibration = { viewModel.toggleVibration() },
                            onSelectAutoInterval = { interval -> viewModel.selectAutoInterval(interval) },
                            onEnterLightPanel = { viewModel.setLightPanelMode(true) }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }

        // Full screen flash overlay for screen softbox bursts
        AnimatedVisibility(
            visible = isScreenFlashActive,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(uiState.screenColorTint.color.copy(alpha = screenFlashIntensity))
                    .testTag("full_screen_flash_overlay")
            )
        }

        // Photography Tips Dialog
        if (uiState.showTipsDialog) {
            PhotographyGuideDialog(
                onDismiss = { viewModel.setShowTipsDialog(false) }
            )
        }
    }
}

@Composable
private fun AtmosphericHeroBannerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, LightningBorder, RoundedCornerShape(16.dp))
            .testTag("hero_banner_card")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_storm_hero),
            contentDescription = "Storm lightning photography",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            LightningNavyDark.copy(alpha = 0.92f),
                            LightningNavyDark.copy(alpha = 0.50f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(LightningCyanGlow)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "LIGHTNING SIMULATOR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightningCyan,
                    letterSpacing = 0.6.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Atmospheric Storm Flash",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Multi-burst discharge sequence for camera effects",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun FullScreenLightPanel(
    uiState: LightningUiState,
    isScreenFlashActive: Boolean,
    screenFlashIntensity: Float,
    onTriggerStrike: () -> Unit,
    onExitPanel: () -> Unit
) {
    val panelBg = if (isScreenFlashActive) {
        uiState.screenColorTint.color.copy(alpha = screenFlashIntensity)
    } else {
        LightningSurface
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(panelBg)
            .clickable { onTriggerStrike() }
            .testTag("light_panel_touch_area"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.WbSunny,
                contentDescription = null,
                tint = LightningCyan,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Full Screen Softbox",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap anywhere on the screen to trigger lightning strike",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                onClick = onExitPanel,
                shape = RoundedCornerShape(12.dp),
                color = LightningSurfaceVariant,
                modifier = Modifier.testTag("exit_light_panel_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Exit Softbox Mode",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}
