package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StopwatchCircle(
    timeFormatted: String,
    currentLapText: String,
    modifier: Modifier = Modifier
) {
    val outerSize = 256.dp
    val innerSize = 216.dp

    Box(
        modifier = modifier
            .size(outerSize)
            .neumorphicRaised(cornerRadius = outerSize / 2, blurRadius = 14.dp)
            .clip(CircleShape)
            .background(NeumorphicSurface),
        contentAlignment = Alignment.Center
    ) {
        // Inset face
        Box(
            modifier = Modifier
                .size(innerSize)
                .neumorphicInset(cornerRadius = innerSize / 2, blurRadius = 8.dp)
                .clip(CircleShape)
                .background(NeumorphicSurface),
            contentAlignment = Alignment.Center
        ) {
            // Ticks Canvas
            val cPrimarySlate = PrimarySlate
            val cTextMuted = TextMuted
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f - 10.dp.toPx()

                for (i in 0 until 60) {
                    val angleRad = Math.toRadians((i * 6 - 90).toDouble())
                    val isMajor = i % 5 == 0
                    val tickLength = if (isMajor) 8.dp.toPx() else 4.dp.toPx()
                    val strokeW = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                    val tickColor = if (isMajor) cPrimarySlate.copy(alpha = 0.8f) else cTextMuted.copy(alpha = 0.5f)

                    val startX = center.x + ((radius - tickLength) * cos(angleRad)).toFloat()
                    val startY = center.y + ((radius - tickLength) * sin(angleRad)).toFloat()
                    val endX = center.x + (radius * cos(angleRad)).toFloat()
                    val endY = center.y + (radius * sin(angleRad)).toFloat()

                    drawLine(
                        color = tickColor,
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = strokeW
                    )
                }
            }

            // Center Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timeFormatted,
                    style = ClockDisplay,
                    color = PrimarySlate
                )
                if (currentLapText.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currentLapText.uppercase(),
                        style = MetadataText,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}
