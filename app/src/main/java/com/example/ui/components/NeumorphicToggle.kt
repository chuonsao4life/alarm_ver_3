package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun NeumorphicToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val thumbSize = 24.dp
    val thumbPadding = 4.dp

    val trackColor by animateColorAsState(
        targetValue = if (checked) PrimarySlate else NeumorphicSurfaceVariant,
        animationSpec = tween(durationMillis = 200),
        label = "trackColor"
    )

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) trackWidth - thumbSize - thumbPadding else thumbPadding,
        animationSpec = tween(durationMillis = 200),
        label = "thumbOffset"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .neumorphicInset(
                cornerRadius = 16.dp,
                insetDarkColor = if (checked) Color(0x33000000) else ShadowInsetDark,
                insetLightColor = if (checked) Color(0x1AFFFFFF) else ShadowInsetLight,
                blurRadius = 4.dp
            )
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(thumbSize)
                .neumorphicRaised(
                    cornerRadius = 12.dp,
                    lightShadowColor = Color(0x40FFFFFF),
                    darkShadowColor = Color(0x33000000),
                    lightOffset = 1.dp,
                    darkOffset = 2.dp,
                    blurRadius = 3.dp
                )
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}
