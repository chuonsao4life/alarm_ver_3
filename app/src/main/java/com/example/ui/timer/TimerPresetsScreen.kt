package com.example.ui.timer

import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.WheelTimePicker
import com.example.ui.components.NeumorphicCircleButton
import com.example.ui.components.neumorphicInset
import com.example.ui.components.neumorphicRaised
import com.example.ui.theme.*

data class PresetOption(
    val title: String,
    val subtitle: String,
    val totalSeconds: Int
)

@Composable
fun TimerPresetsScreen(
    viewModel: TimerViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val presets = listOf(
        PresetOption("00:30", "30 sec", 30),
        PresetOption("01:00", "1 min", 60),
        PresetOption("05:00", "5 min", 300),
        PresetOption("10:00", "10 min", 600),
        PresetOption("15:00", "15 min", 900),
        PresetOption("30:00", "30 min", 1800),
        PresetOption("45:00", "45 min", 2700),
        PresetOption("01:00:00", "1 hour", 3600)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeumorphicBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeumorphicCircleButton(
                    onClick = onNavigateBack,
                    size = 44.dp
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PrimarySlate,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Timer",
                    style = ScreenTitle,
                    color = PrimarySlate
                )

                Box {
                    NeumorphicCircleButton(
                        onClick = { showMenu = true },
                        size = 44.dp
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

            Spacer(modifier = Modifier.height(24.dp))

            // Presets 3x3 Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 340.dp)
            ) {
                items(presets) { preset ->
                    val isSelected = uiState.selectedPresetSeconds == preset.totalSeconds

                    PresetCircleItem(
                        title = preset.title,
                        subtitle = preset.subtitle,
                        isSelected = isSelected,
                        onClick = { viewModel.setDuration(preset.totalSeconds) }
                    )
                }

                // Custom Preset Item
                item {
                    val isCustomSelected = presets.none { it.totalSeconds == uiState.selectedPresetSeconds }

                    PresetCustomCircleItem(
                        isSelected = isCustomSelected,
                        onClick = { showCustomDialog = true }
                    )
                }
            }

            // Bottom Primary Start Button
            Button(
                onClick = {
                    viewModel.start()
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(bottom = 8.dp)
                    .testTag("presets_start_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimarySlate,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(30.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Start",
                    style = ButtonLabel,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Custom Duration Dialog
        if (showCustomDialog) {
            CustomDurationDialog(
                initialSeconds = uiState.selectedPresetSeconds,
                onSave = { sec ->
                    viewModel.setDuration(sec)
                    showCustomDialog = false
                },
                onDismiss = { showCustomDialog = false }
            )
        }
    }
}

@Composable
fun PresetCircleItem(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .then(
                if (isSelected) {
                    Modifier
                        .neumorphicInset(cornerRadius = 50.dp, blurRadius = 6.dp)
                        .border(2.dp, PrimarySlate, CircleShape)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = 50.dp, blurRadius = 8.dp)
                }
            )
            .clip(CircleShape)
            .background(NeumorphicSurface)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = ButtonLabel.copy(fontSize = if (title.length > 5) 14.sp else 17.sp),
                color = PrimarySlate
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MetadataText,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun PresetCustomCircleItem(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .then(
                if (isSelected) {
                    Modifier
                        .neumorphicInset(cornerRadius = 50.dp, blurRadius = 6.dp)
                        .border(2.dp, PrimarySlate, CircleShape)
                } else {
                    Modifier.neumorphicRaised(cornerRadius = 50.dp, blurRadius = 8.dp)
                }
            )
            .clip(CircleShape)
            .background(NeumorphicSurface)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Custom duration",
                tint = TextSecondary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Custom",
                style = MetadataText,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun CustomDurationDialog(
    initialSeconds: Int,
    onSave: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var hours by remember { mutableIntStateOf(initialSeconds / 3600) }
    var minutes by remember { mutableIntStateOf((initialSeconds % 3600) / 60) }
    var seconds by remember { mutableIntStateOf(initialSeconds % 60) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 24.dp, blurRadius = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NeumorphicSurface)
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Custom Timer",
                    style = ScreenTitle.copy(fontSize = 18.sp),
                    color = PrimarySlate
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF263041)) // Dark slate translucent-like background
                        .padding(vertical = 12.dp, horizontal = 8.dp)
                ) {
                    // Highlight center row overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .align(Alignment.Center)
                            .background(
                                color = Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            val yStart = size.height * 0.1f
                            val yEnd = size.height * 0.9f
                            val xPositions = listOf(size.width * 0.33f, size.width * 0.66f)
                            xPositions.forEach { xPos ->
                                drawLine(Color.White.copy(alpha = 0.15f), androidx.compose.ui.geometry.Offset(xPos, yStart), androidx.compose.ui.geometry.Offset(xPos, yEnd), strokeWidth = 2f)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("Hr", style = MetadataText.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            WheelTimePicker(value = hours, range = 0..23, onValueChange = { hours = it }, format = "%02d")
                        }

                        Text(
                            text = ":",
                            style = ClockDisplay.copy(fontSize = 28.sp, fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 16.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("Min", style = MetadataText.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            WheelTimePicker(value = minutes, range = 0..59, onValueChange = { minutes = it }, format = "%02d")
                        }

                        Text(
                            text = ":",
                            style = ClockDisplay.copy(fontSize = 28.sp, fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 16.dp)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            Text("Sec", style = MetadataText.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.6f))
                            Spacer(modifier = Modifier.height(4.dp))
                            WheelTimePicker(value = seconds, range = 0..59, onValueChange = { seconds = it }, format = "%02d")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = TextSecondary, style = ButtonLabel)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val totalSec = (hours * 3600) + (minutes * 60) + seconds
                            if (totalSec > 0) {
                                onSave(totalSec)
                            } else {
                                onSave(60) // default 1 min if 0
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF263041), // Matching dark slate
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text("Set Timer", style = ButtonLabel)
                    }
                }
            }
        }
    }
}
