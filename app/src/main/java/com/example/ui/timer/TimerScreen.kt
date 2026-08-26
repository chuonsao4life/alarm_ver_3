package com.example.ui.timer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    onNavigateToPresets: () -> Unit,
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
                        text = "Timer",
                        style = ScreenTitle,
                        color = PrimarySlate
                    )
                    Box {
                        NeumorphicCircleButton(
                            onClick = { showMenu = true },
                            size = 44.dp,
                            modifier = Modifier.testTag("timer_overflow_menu")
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
                                text = { Text("Presets", style = BodyMedium, color = PrimarySlate) },
                                leadingIcon = { Icon(Icons.Default.ListAlt, contentDescription = null, tint = PrimarySlate) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToPresets()
                                }
                            )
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

            // Timer Circle
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .testTag("timer_circle_box")
                        .clickable { onNavigateToPresets() }
                ) {
                    TimerCircle(
                        timeFormatted = uiState.formattedTime,
                        progress = uiState.progress
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))
            }

            // Action Buttons (Reset / Start / Pause)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset Button
                    NeumorphicActionCircleButton(
                        text = "Reset",
                        onClick = { viewModel.reset() },
                        size = 84.dp,
                        textColor = PrimarySlate,
                        modifier = Modifier.testTag("timer_reset_button")
                    )

                    // Start / Pause / Resume Button
                    val actionText = when (uiState.status) {
                        TimerStatus.RUNNING -> "Pause"
                        TimerStatus.PAUSED -> "Start"
                        TimerStatus.IDLE -> "Start"
                        TimerStatus.FINISHED -> "Start"
                    }

                    NeumorphicActionCircleButton(
                        text = actionText,
                        onClick = {
                            when (uiState.status) {
                                TimerStatus.RUNNING -> viewModel.pause()
                                TimerStatus.PAUSED -> viewModel.start()
                                TimerStatus.IDLE -> viewModel.start()
                                TimerStatus.FINISHED -> {
                                    viewModel.reset()
                                    viewModel.start()
                                }
                            }
                        },
                        size = 84.dp,
                        textColor = PrimarySlate,
                        modifier = Modifier.testTag("timer_start_pause_button")
                    )
                }
            }
        }
    }
}
