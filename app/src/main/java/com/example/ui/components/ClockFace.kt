package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockFace(
    hour: Int,
    minute: Int,
    second: Int,
    secondStyle: String = "Circle", // "Circle", "Sweep", "None"
    modifier: Modifier = Modifier
) {
    val outerDialSize = 256.dp
    val innerDialSize = 220.dp
    val cPrimarySlate = PrimarySlate
    val cPrimaryInk = PrimaryInk
    val cTextMuted = TextMuted
    val cNeumorphicSurface = NeumorphicSurface
    
    
    
    

    var currentMs by remember { mutableStateOf(System.currentTimeMillis() % 1000) }
    if (secondStyle == "Sweep") {
        LaunchedEffect(Unit) {
            while (true) {
                withFrameMillis { }
                currentMs = System.currentTimeMillis() % 1000
            }
        }
    }

    // Calculate hand angles in degrees
    val exactSecond = if (secondStyle == "Sweep") second + currentMs / 1000f else second.toFloat()
    val secondAngle = (exactSecond * 6f)
    val exactMinute = minute + (exactSecond / 60f)
    val minuteAngle = (exactMinute * 6f)
    val hourAngle = ((hour % 12) * 30f) + (exactMinute * 0.5f)

    // Outer raised circle
    Box(
        modifier = modifier
            .size(outerDialSize)
            .neumorphicRaised(cornerRadius = outerDialSize / 2, blurRadius = 14.dp)
            .clip(CircleShape)
            .background(NeumorphicSurface),
        contentAlignment = Alignment.Center
    ) {
        // Inner inset circle
        Box(
            modifier = Modifier
                .size(innerDialSize)
                .neumorphicInset(cornerRadius = innerDialSize / 2, blurRadius = 10.dp)
                .clip(CircleShape)
                .background(NeumorphicSurface),
            contentAlignment = Alignment.Center
        ) {
            // Clock Numbers: 12, 3, 6, 9
            Text(
                text = "12",
                style = MetadataText.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = cPrimaryInk,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 12.dp)
            )
            Text(
                text = "3",
                style = MetadataText.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = cPrimaryInk,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp)
            )
            Text(
                text = "6",
                style = MetadataText.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = cPrimaryInk,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
            )
            Text(
                text = "9",
                style = MetadataText.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = cPrimaryInk,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 14.dp)
            )

            // Hour Dots & Hands Canvas
            
            
            
            
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.width / 2f

                // Hour Dots for 1, 2, 4, 5, 7, 8, 10, 11
                val dotRadius = 2.5.dp.toPx()
                val dotDistance = radius - 18.dp.toPx()

                val dotHours = listOf(1, 2, 4, 5, 7, 8, 10, 11)
                for (h in dotHours) {
                    val angleRad = Math.toRadians((h * 30 - 90).toDouble())
                    val dotX = center.x + (dotDistance * cos(angleRad)).toFloat()
                    val dotY = center.y + (dotDistance * sin(angleRad)).toFloat()
                    drawCircle(
                        color = cPrimaryInk.copy(alpha = 0.4f),
                        radius = dotRadius,
                        center = Offset(dotX, dotY)
                    )
                }

                // Hour Hand (Shorter, thicker, #5A698F)
                val hourLength = radius * 0.48f
                val hourAngleRad = Math.toRadians((hourAngle - 90).toDouble())
                val hourEnd = Offset(
                    x = center.x + (hourLength * cos(hourAngleRad)).toFloat(),
                    y = center.y + (hourLength * sin(hourAngleRad)).toFloat()
                )
                drawLine(
                    color = cPrimarySlate,
                    start = center,
                    end = hourEnd,
                    strokeWidth = 5.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Minute Hand (Longer, sleeker, #7485A9)
                val minuteLength = radius * 0.70f
                val minuteAngleRad = Math.toRadians((minuteAngle - 90).toDouble())
                val minuteEnd = Offset(
                    x = center.x + (minuteLength * cos(minuteAngleRad)).toFloat(),
                    y = center.y + (minuteLength * sin(minuteAngleRad)).toFloat()
                )
                drawLine(
                    color = cPrimaryInk,
                    start = center,
                    end = minuteEnd,
                    strokeWidth = 3.5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Second Hand (Kim giây)
                if (secondStyle != "None") {
                    val secondLength = radius * 0.80f
                    val tailLength = radius * 0.18f
                    val secondAngleRad = Math.toRadians((secondAngle - 90).toDouble())
                    val tailAngleRad = Math.toRadians((secondAngle + 90).toDouble())

                    val secondTip = Offset(
                        x = center.x + (secondLength * cos(secondAngleRad)).toFloat(),
                        y = center.y + (secondLength * sin(secondAngleRad)).toFloat()
                    )
                    val tailEnd = Offset(
                        x = center.x + (tailLength * cos(tailAngleRad)).toFloat(),
                        y = center.y + (tailLength * sin(tailAngleRad)).toFloat()
                    )

                    // Draw main second hand needle line with counterbalance
                    drawLine(
                        color = cPrimarySlate,
                        start = tailEnd,
                        end = secondTip,
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )


                }
                // Center Pin (Trục kim đồng hồ)
                drawCircle(
                    color = cPrimarySlate,
                    radius = 6.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = cPrimaryInk,
                    radius = 4.dp.toPx(),
                    center = center
                )
                drawCircle(
                    color = cNeumorphicSurface,
                    radius = 2.dp.toPx(),
                    center = center
                )
            }
        }
    }
}
