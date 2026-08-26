package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Star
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
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    var activeDialogOption by remember { mutableStateOf<String?>(null) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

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
            contentPadding = PaddingValues(bottom = 48.dp)
        ) {
            // Top App Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 24.dp),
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
                        text = "Settings",
                        style = ScreenTitle,
                        color = PrimarySlate
                    )

                    Spacer(modifier = Modifier.width(44.dp))
                }
            }

            // GENERAL Section
            item {
                Text(
                    text = "GENERAL",
                    style = SectionTitle,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicRaised(cornerRadius = 20.dp, blurRadius = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(NeumorphicSurface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Second Style
                        SettingNavRow(
                            title = "Second Style",
                            value = uiState.secondStyle,
                            onClick = { activeDialogOption = "second_style" }
                        )

                        HorizontalDivider(color = DividerColor.copy(alpha = 0.8f))

                        // Theme
                        SettingNavRow(
                            title = "Theme",
                            value = uiState.theme,
                            onClick = { activeDialogOption = "theme" }
                        )

                        HorizontalDivider(color = DividerColor.copy(alpha = 0.8f))

                        // Sound
                        SettingNavRow(
                            title = "Sound",
                            value = uiState.sound,
                            onClick = { activeDialogOption = "sound" }
                        )

                        HorizontalDivider(color = DividerColor.copy(alpha = 0.8f))

                        // Vibration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Vibration",
                                style = BodyMedium,
                                color = PrimarySlate
                            )
                            NeumorphicToggle(
                                checked = uiState.vibration,
                                onCheckedChange = { viewModel.setVibration(it) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // ABOUT Section
            item {
                Text(
                    text = "ABOUT",
                    style = SectionTitle,
                    color = TextSecondary,
                    modifier = Modifier.padding(start = 8.dp, bottom = 12.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neumorphicRaised(cornerRadius = 20.dp, blurRadius = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(NeumorphicSurface)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Rate This App
                        SettingNavRow(
                            title = "Rate This App",
                            value = "",
                            onClick = { showRateDialog = true }
                        )

                        HorizontalDivider(color = DividerColor.copy(alpha = 0.8f))

                        // Privacy Policy
                        SettingNavRow(
                            title = "Privacy Policy",
                            value = "",
                            onClick = { showPrivacyDialog = true }
                        )

                        HorizontalDivider(color = DividerColor.copy(alpha = 0.8f))

                        // About
                        SettingNavRow(
                            title = "About",
                            value = "v1.0.0",
                            onClick = { showAboutDialog = true }
                        )
                    }
                }
            }
        }

        // Selection Pickers
        when (activeDialogOption) {
            "second_style" -> {
                SingleChoiceListDialog(
                    title = "Second Style",
                    options = listOf("Sweep", "None"),
                    selectedOption = uiState.secondStyle,
                    onOptionSelected = {
                        viewModel.setSecondStyle(it)
                        activeDialogOption = null
                    },
                    onDismiss = { activeDialogOption = null }
                )
            }
            "theme" -> {
                SingleChoiceListDialog(
                    title = "Theme",
                    options = listOf("Light", "Dark", "System"),
                    selectedOption = uiState.theme,
                    onOptionSelected = {
                        viewModel.setTheme(it)
                        activeDialogOption = null
                    },
                    onDismiss = { activeDialogOption = null }
                )
            }
            "sound" -> {
                SingleChoiceListDialog(
                    title = "Alarm & Timer Sound",
                    options = listOf("Soft Bell", "Classic Chime", "Gentle Wave"),
                    selectedOption = uiState.sound,
                    onOptionSelected = {
                        viewModel.setSound(it)
                        activeDialogOption = null
                    },
                    onDismiss = { activeDialogOption = null }
                )
            }
        }

        // Rate Dialog
        if (showRateDialog) {
            AlertDialog(
                onDismissRequest = { showRateDialog = false },
                containerColor = NeumorphicSurface,
                title = { Text("Rate Clock App", style = ScreenTitle.copy(fontSize = 20.sp), color = PrimarySlate) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Thank you for using the Neumorphic Clock app! We hope you enjoy the experience.",
                            style = BodyMedium,
                            color = PrimarySlate
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.Center) {
                            repeat(5) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFE9C081), modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showRateDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySlate, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Thanks!", style = ButtonLabel)
                    }
                }
            )
        }

        // Privacy Policy Dialog
        if (showPrivacyDialog) {
            AlertDialog(
                onDismissRequest = { showPrivacyDialog = false },
                containerColor = NeumorphicSurface,
                title = { Text("Privacy Policy", style = ScreenTitle.copy(fontSize = 20.sp), color = PrimarySlate) },
                text = {
                    Text(
                        "Clock is a 100% offline and local native application. Your alarms, world cities, stopwatch laps, and timer settings are stored entirely on your device and are never transmitted to any external server.",
                        style = BodyMedium,
                        color = PrimarySlate
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showPrivacyDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySlate, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close", style = ButtonLabel)
                    }
                }
            )
        }

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                containerColor = NeumorphicSurface,
                title = { Text("Clock", style = ScreenTitle.copy(fontSize = 20.sp), color = PrimarySlate) },
                text = {
                    Column {
                        Text("Version 1.0.0", style = BodyMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = PrimarySlate)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "A native Android clock application featuring World Clock, Alarm, Stopwatch, Countdown Timer, Presets, and soft Neumorphic design.",
                            style = BodyMedium,
                            color = TextSecondary
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showAboutDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySlate, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("OK", style = ButtonLabel)
                    }
                }
            )
        }
    }
}

@Composable
fun SettingNavRow(
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = BodyMedium,
            color = PrimarySlate
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (value.isNotEmpty()) {
                Text(
                    text = value,
                    style = SecondaryText,
                    color = TextSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SingleChoiceListDialog(
    title: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NeumorphicSurface)
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    style = ScreenTitle.copy(fontSize = 20.sp),
                    color = PrimarySlate
                )

                Spacer(modifier = Modifier.height(16.dp))

                options.forEach { option ->
                    val isSelected = option.equals(selectedOption, ignoreCase = true)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) PrimarySlate.copy(alpha = 0.1f) else Color.Transparent)
                            .clickable { onOptionSelected(option) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            style = BodyMedium,
                            color = if (isSelected) PrimarySlate else TextSecondary
                        )

                        RadioButton(
                            selected = isSelected,
                            onClick = { onOptionSelected(option) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = PrimarySlate,
                                unselectedColor = TextMuted
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Cancel", color = PrimarySlate, style = ButtonLabel)
                }
            }
        }
    }
}
