package com.example.ui.stopwatch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeumorphicBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // Top App Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Stopwatch",
                        style = ScreenTitle,
                        color = PrimarySlate
                    )
                    Box {
                        NeumorphicCircleButton(
                            onClick = { showMenu = true },
                            size = 44.dp,
                            modifier = Modifier.testTag("stopwatch_overflow_menu")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More options",
                                tint = PrimarySlate,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(NeumorphicSurface)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings", style = BodyMedium, color = PrimarySlate) },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = PrimarySlate) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToSettings()
                                }
                            )
                        }
                    }
                }
            }

            // Stopwatch Dial
            item {
                Spacer(modifier = Modifier.height(16.dp))
                StopwatchCircle(
                    timeFormatted = uiState.formattedTime,
                    currentLapText = uiState.currentLapText
                )
                Spacer(modifier = Modifier.height(40.dp))
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (uiState.status) {
                        StopwatchStatus.IDLE -> {
                            NeumorphicActionCircleButton(
                                text = "Reset",
                                onClick = { /* no-op when idle */ },
                                size = 84.dp,
                                textColor = TextMuted
                            )
                            NeumorphicActionCircleButton(
                                text = "Start",
                                onClick = { viewModel.start() },
                                size = 84.dp,
                                textColor = PrimarySlate,
                                modifier = Modifier.testTag("stopwatch_start_button")
                            )
                        }

                        StopwatchStatus.RUNNING -> {
                            NeumorphicActionCircleButton(
                                text = "Lap",
                                onClick = { viewModel.lap() },
                                size = 84.dp,
                                textColor = PrimarySlate,
                                modifier = Modifier.testTag("stopwatch_lap_button")
                            )
                            NeumorphicActionCircleButton(
                                text = "Stop",
                                onClick = { viewModel.stop() },
                                size = 84.dp,
                                textColor = PrimarySlate,
                                modifier = Modifier.testTag("stopwatch_stop_button")
                            )
                        }

                        StopwatchStatus.PAUSED -> {
                            NeumorphicActionCircleButton(
                                text = "Reset",
                                onClick = { viewModel.reset() },
                                size = 84.dp,
                                textColor = PrimarySlate,
                                modifier = Modifier.testTag("stopwatch_reset_button")
                            )
                            NeumorphicActionCircleButton(
                                text = "Start",
                                onClick = { viewModel.start() },
                                size = 84.dp,
                                textColor = PrimarySlate,
                                modifier = Modifier.testTag("stopwatch_resume_button")
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(36.dp))
            }

            // Lap History Card
            if (uiState.laps.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neumorphicRaised(cornerRadius = 24.dp, blurRadius = 12.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(NeumorphicSurface)
                            .padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            uiState.laps.forEachIndexed { index, lapItem ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format("Lap %02d", lapItem.lapNumber),
                                        style = BodyMedium,
                                        color = if (index == 0) TextPrimary else TextSecondary
                                    )
                                    Text(
                                        text = lapItem.formattedLapTime,
                                        style = BodyMedium,
                                        color = if (index == 0) TextPrimary else TextSecondary
                                    )
                                }

                                if (index < uiState.laps.size - 1) {
                                    HorizontalDivider(
                                        color = DividerColor.copy(alpha = 0.6f),
                                        thickness = 1.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Gradient overlay at the bottom to fade out lap list
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .align(Alignment.BottomCenter)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.6f to NeumorphicBackground,
                        1f to NeumorphicBackground
                    )
                )
        )
    }
}
