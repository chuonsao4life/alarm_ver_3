package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun TimerCircle(
    timeFormatted: String,
    progress: Float, // 0.0f to 1.0f (remaining / total)
    modifier: Modifier = Modifier,
    circleSize: Dp = 270.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 250),
        label = "timerProgress"
    )

    Box(
        modifier = modifier
            .size(circleSize)
            .neumorphicRaised(cornerRadius = circleSize / 2, blurRadius = 14.dp)
            .clip(CircleShape)
            .background(NeumorphicSurface),
        contentAlignment = Alignment.Center
    ) {
        // Inner inset groove & Progress Arc Canvas
        val cNeumorphicSurfaceVariant = NeumorphicSurfaceVariant
        val cPrimarySlate = PrimarySlate
        Canvas(modifier = Modifier.fillMaxSize().padding(22.dp)) {
            val strokeWidth = 14.dp.toPx()
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

            // Background Track
            drawArc(
                color = cNeumorphicSurfaceVariant.copy(alpha = 0.6f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Active Progress Arc
            if (animatedProgress > 0.001f) {
                drawArc(
                    color = cPrimarySlate,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Center Time Text
        Text(
            text = timeFormatted,
            style = TimerDisplay,
            color = cPrimarySlate,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}
