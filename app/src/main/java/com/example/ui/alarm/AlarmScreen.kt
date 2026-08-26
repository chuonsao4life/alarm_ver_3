package com.example.ui.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entity.AlarmEntity
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AlarmScreen(
    viewModel: AlarmViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToTestChallenge: () -> Unit = {},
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
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // Top App Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Alarm",
                        style = ScreenTitle,
                        color = PrimarySlate
                    )
                    Box {
                        NeumorphicCircleButton(
                            onClick = { showMenu = true },
                            size = 44.dp,
                            modifier = Modifier.testTag("alarm_overflow_menu")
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
                                text = { Text("Test Video Challenge", style = BodyMedium, color = PrimarySlate) },
                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimarySlate) },
                                onClick = {
                                    showMenu = false
                                    onNavigateToTestChallenge()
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

            // Quick Test Button for User
            item {
                Button(
                    onClick = onNavigateToTestChallenge,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimarySlate),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("TEST VIDEO CHALLENGE", color = Color.White)
                }
            }

            // Add Alarm Round Button
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    NeumorphicCircleButton(
                        onClick = { viewModel.openAddAlarmDialog() },
                        size = 48.dp,
                        modifier = Modifier.testTag("add_alarm_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add alarm",
                            tint = PrimarySlate,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // Alarm Cards List
            items(uiState.alarms, key = { it.id }) { alarm ->
                AlarmItemCard(
                    alarm = alarm,
                    is24Hour = uiState.is24HourFormat,
                    onToggle = { isChecked -> viewModel.toggleAlarm(alarm, isChecked) },
                    onClick = { viewModel.openEditAlarmDialog(alarm) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                )
            }
        }

        // Add / Edit Dialog
        // Gradient overlay at the bottom to fade out list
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

        if (uiState.isAddEditDialogOpen) {
            AddEditAlarmDialog(
                alarm = uiState.selectedAlarmToEdit,
                is24Hour = uiState.is24HourFormat,
                onSave = { id, hour, min, repeatDays, label, vibrate, challengeType, challengeReps ->
                    viewModel.saveAlarm(id, hour, min, repeatDays, label, vibrate, challengeType, challengeReps)
                },
                onDelete = { alarm -> viewModel.deleteAlarm(alarm) },
                onDismiss = { viewModel.closeAddEditDialog() }
            )
        }
    }
}

@Composable
fun AlarmItemCard(
    alarm: AlarmEntity,
    is24Hour: Boolean,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFormatted = if (is24Hour) {
        String.format("%02d:%02d", alarm.hour, alarm.minute)
    } else {
        val hour12 = if (alarm.hour % 12 == 0) 12 else alarm.hour % 12
        val amPm = if (alarm.hour < 12) "AM" else "PM"
        String.format("%02d:%02d %s", hour12, alarm.minute, amPm)
    }

    val repeatText = formatRepeatText(alarm.repeatDays, alarm.label)

    Box(
        modifier = modifier
            .neumorphicRaised(cornerRadius = 24.dp, blurRadius = 12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(NeumorphicSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = timeFormatted,
                    style = ClockDisplay,
                    color = if (alarm.isEnabled) PrimarySlate else TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = repeatText,
                    style = MetadataText,
                    color = TextSecondary
                )
            }

            NeumorphicToggle(
                checked = alarm.isEnabled,
                onCheckedChange = onToggle
            )
        }
    }
}

private fun formatRepeatText(repeatDays: String, label: String): String {
    val schedule = when (repeatDays) {
        "ALL" -> "Every day"
        "WEEKDAY" -> "Mon, Tue, Wed, Thu, Fri"
        "WEEKEND" -> "Weekend"
        "ONCE" -> "Once"
        else -> {
            val dayMap = mapOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat", 7 to "Sun")
            val days = repeatDays.split(",").mapNotNull { it.trim().toIntOrNull() }
            if (days.size == 7) "Every day"
            else if (days.isEmpty()) "Once"
            else days.mapNotNull { dayMap[it] }.joinToString(", ")
        }
    }
    return if (label.isNotBlank()) "$schedule • $label" else schedule
}

@Composable
fun AddEditAlarmDialog(
    alarm: AlarmEntity?,
    is24Hour: Boolean,
    onSave: (id: Long, hour: Int, minute: Int, repeatDays: String, label: String, vibrate: Boolean, challengeType: String, challengeReps: Int) -> Unit,
    onDelete: (AlarmEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedHour by remember { mutableIntStateOf(alarm?.hour ?: 7) }
    var selectedMinute by remember { mutableIntStateOf(alarm?.minute ?: 0) }
    var selectedRepeat by remember { mutableStateOf(alarm?.repeatDays ?: "ALL") }
    var labelText by remember { mutableStateOf(alarm?.label ?: "") }
    var vibrateEnabled by remember { mutableStateOf(alarm?.vibrate ?: true) }
    var challengeType by remember { mutableStateOf(alarm?.challengeType ?: "NONE") }
    var challengeReps by remember { mutableIntStateOf(alarm?.challengeReps ?: 10) }

    val daysOfWeek = listOf("Mon" to 1, "Tue" to 2, "Wed" to 3, "Thu" to 4, "Fri" to 5, "Sat" to 6, "Sun" to 7)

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
                    text = if (alarm == null) "Add Alarm" else "Edit Alarm",
                    style = ScreenTitle.copy(fontSize = 18.sp),
                    color = PrimarySlate
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Time Pickers (Hours & Minutes)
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
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WheelTimePicker(
                            value = selectedHour,
                            range = 0..23,
                            onValueChange = { selectedHour = it },
                            format = "%02d",
                            modifier = Modifier.weight(1f)
                        )

                        Text(
                            text = ":",
                            style = ClockDisplay.copy(fontSize = 28.sp, fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.6f)
                        )

                        WheelTimePicker(
                            value = selectedMinute,
                            range = 0..59,
                            onValueChange = { selectedMinute = it },
                            format = "%02d",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Quick Repeat Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Every day" to "ALL", "Weekdays" to "WEEKDAY", "Weekend" to "WEEKEND", "Once" to "ONCE").forEach { (title, key) ->
                        val isSelected = selectedRepeat == key
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) PrimarySlate else NeumorphicSurfaceContainer)
                                .clickable { selectedRepeat = key }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MetadataText.copy(fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                                color = if (isSelected) Color.White else PrimarySlate
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Label TextField
                OutlinedTextField(
                    value = labelText,
                    onValueChange = { labelText = it },
                    label = { Text("Alarm Label", style = MetadataText) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimarySlate,
                        unfocusedBorderColor = DividerColor,
                        focusedTextColor = PrimarySlate,
                        unfocusedTextColor = PrimarySlate
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Challenge Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Challenge", style = BodyMedium, color = PrimarySlate)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeumorphicSurfaceContainer)
                            .clickable { 
                                challengeType = if (challengeType == "NONE") "HIGH_KNEES" else "NONE" 
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (challengeType == "NONE") "None" else "High Knees",
                            style = MetadataText,
                            color = PrimarySlate
                        )
                    }
                }

                if (challengeType == "HIGH_KNEES") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Reps: $challengeReps", style = MetadataText, color = PrimarySlate, modifier = Modifier.width(70.dp))
                        Slider(
                            value = challengeReps.toFloat(),
                            onValueChange = { challengeReps = it.toInt() },
                            valueRange = 5f..30f,
                            steps = 24,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = PrimarySlate,
                                activeTrackColor = PrimarySlate
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Vibration Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Vibration",
                        style = BodyMedium,
                        color = PrimarySlate
                    )
                    NeumorphicToggle(
                        checked = vibrateEnabled,
                        onCheckedChange = { vibrateEnabled = it }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (alarm != null) {
                        IconButton(
                            onClick = { onDelete(alarm) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete alarm",
                                tint = Color(0xFFBA1A1A)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = TextSecondary, style = ButtonLabel)
                        }

                        Button(
                            onClick = {
                                onSave(
                                    alarm?.id ?: 0L,
                                    selectedHour,
                                    selectedMinute,
                                    selectedRepeat,
                                    labelText,
                                    vibrateEnabled,
                                    challengeType,
                                    challengeReps
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF263041), // Matching dark slate
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text("Save", style = ButtonLabel)
                        }
                    }
                }
            }
        }
    }
}


