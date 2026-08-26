package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class NavTab(val title: String, val testTag: String) {
    WORLD_CLOCK("Clock", "nav_world_clock"),
    ALARM("Alarm", "nav_alarm"),
    TIMER("Timer", "nav_timer"),
    STOPWATCH("Stopwatch", "nav_stopwatch")
}

@Composable
fun ClockBottomNavBar(
    selectedTab: NavTab,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val icon: ImageVector = when (tab) {
                    NavTab.WORLD_CLOCK -> Icons.Rounded.Public
                    NavTab.ALARM -> Icons.Rounded.Alarm
                    NavTab.TIMER -> Icons.Rounded.Timer
                    NavTab.STOPWATCH -> Icons.Rounded.HistoryToggleOff
                }

                val interactionSource = remember { MutableInteractionSource() }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .testTag(tab.testTag)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onTabSelected(tab) }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.neumorphicInset(
                                        cornerRadius = 16.dp,
                                        insetDarkColor = ShadowInsetDark,
                                        insetLightColor = ShadowInsetLight,
                                        blurRadius = 6.dp
                                    )
                                } else {
                                    Modifier.neumorphicRaised(
                                        cornerRadius = 16.dp,
                                        blurRadius = 8.dp
                                    )
                                }
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .background(NeumorphicSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) PrimarySlate else TextSecondary.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = tab.title.uppercase(),
                        style = NavLabel,
                        color = if (isSelected) PrimarySlate else TextSecondary.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

