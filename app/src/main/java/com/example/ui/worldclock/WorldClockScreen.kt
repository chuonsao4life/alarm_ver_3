package com.example.ui.worldclock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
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
fun WorldClockScreen(
    viewModel: WorldClockViewModel,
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
                        .padding(top = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Clock",
                        style = ScreenTitle,
                        color = PrimarySlate
                    )
                    Box {
                        NeumorphicCircleButton(
                            onClick = { showMenu = true },
                            size = 44.dp,
                            modifier = Modifier.testTag("clock_overflow_menu")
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
                                text = { Text("Add City", style = BodyMedium, color = PrimarySlate) },
                                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, tint = PrimarySlate) },
                                onClick = {
                                    showMenu = false
                                    viewModel.openAddCityDialog()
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

            // Analog Clock Face & Digital Readout
            item {
                Spacer(modifier = Modifier.height(16.dp))
                ClockFace(
                    hour = uiState.hour,
                    minute = uiState.minute,
                    second = uiState.second,
                    secondStyle = uiState.secondStyle
                )
                Spacer(modifier = Modifier.height(20.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = uiState.currentDateFormatted,
                        style = SecondaryText,
                        color = TextSecondary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format("%02d:%02d", if (uiState.is24HourFormat) uiState.hour else (if (uiState.hour % 12 == 0) 12 else uiState.hour % 12), uiState.minute) + if (!uiState.is24HourFormat) (if (uiState.hour < 12) " AM" else " PM") else "",
                        style = ClockDisplay,
                        color = PrimarySlate
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // World Cities List
            items(uiState.cities, key = { it.id }) { city ->
                WorldCityCard(
                    city = city,
                    onDelete = { viewModel.removeCity(city.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                )
            }
        }

        // Add City Dialog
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

        if (uiState.isAddCityDialogOpen) {
            AddCityDialog(
                availableCities = viewModel.availableCitiesList,
                existingCities = uiState.cities.map { it.cityName },
                onCitySelected = { viewModel.addCity(it) },
                onDismiss = { viewModel.closeAddCityDialog() }
            )
        }
    }
}

@Composable
fun WorldCityCard(
    city: WorldCityItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .neumorphicRaised(cornerRadius = 24.dp, blurRadius = 12.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(NeumorphicSurface)
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // City Name & GMT Offset
            Column {
                Text(
                    text = city.cityName,
                    style = BodyMedium,
                    color = PrimarySlate
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = city.gmtOffset,
                    style = MetadataText,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            }

            // Time & Day/Night Icon
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = city.timeFormatted,
                    style = ClockDisplay.copy(fontSize = 22.sp),
                    color = PrimarySlate
                )

                Icon(
                    imageVector = if (city.isDayTime) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (city.isDayTime) "Daytime" else "Nighttime",
                    tint = TextSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AddCityDialog(
    availableCities: List<AvailableCity>,
    existingCities: List<String>,
    onCitySelected: (AvailableCity) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredCities = remember(searchQuery, existingCities) {
        availableCities
            .filter { !existingCities.contains(it.name) }
            .filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neumorphicRaised(cornerRadius = 24.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(NeumorphicSurface)
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Add World Clock",
                    style = ScreenTitle.copy(fontSize = 20.sp),
                    color = PrimarySlate
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search city...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = PrimarySlate) },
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

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp)
                ) {
                    if (filteredCities.isEmpty()) {
                        item {
                            Text(
                                text = "No cities found",
                                style = SecondaryText,
                                color = TextMuted,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        items(filteredCities) { city ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NeumorphicSurfaceContainer)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = city.name,
                                    style = BodyMedium,
                                    color = PrimarySlate
                                )
                                Button(
                                    onClick = { onCitySelected(city) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PrimarySlate,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("Add", style = MetadataText)
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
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
