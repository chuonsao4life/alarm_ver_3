package com.example.ui.challenge

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NeumorphicBackground
import com.example.ui.theme.NeumorphicSurface
import com.example.ui.theme.PrimarySlate
import com.example.ui.components.NeumorphicActionCircleButton
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun VideoAnalysisScreen(
    alarmId: Long,
    targetReps: Int,
    viewModel: VideoAnalysisViewModel,
    onSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val availableVideos by viewModel.availableVideos.collectAsState()
    var selectedVideo by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.init(targetReps)
    }

    LaunchedEffect(availableVideos) {
        if (availableVideos.isNotEmpty() && selectedVideo == null) {
            selectedVideo = availableVideos.first()
        }
    }

    LaunchedEffect(uiState.status) {
        if (uiState.status == AnalysisStatus.SUCCESS) {
            onSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeumorphicBackground)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimarySlate)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text("High Knees Challenge", style = MaterialTheme.typography.titleLarge, color = PrimarySlate)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Video Selection Dropdown
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeumorphicSurface)
                ) {
                    Text(text = selectedVideo ?: "Select Video", color = PrimarySlate)
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    availableVideos.forEach { video ->
                        DropdownMenuItem(
                            text = { Text(video) },
                            onClick = {
                                selectedVideo = video
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Video Preview & Skeleton Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 4f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
            ) {
                if (uiState.currentFrameBitmap != null) {
                    Image(
                        bitmap = uiState.currentFrameBitmap!!.asImageBitmap(),
                        contentDescription = "Video Frame",
                        modifier = Modifier.fillMaxSize()
                    )

                    // Draw Skeleton
                    if (uiState.landmarks != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val landmarks = uiState.landmarks!!
                            
                            val w = size.width
                            val h = size.height

                            fun drawLineLandmarks(startIdx: Int, endIdx: Int, color: Color) {
                                val start = landmarks[startIdx]
                                val end = landmarks[endIdx]
                                drawLine(
                                    color = color,
                                    start = Offset(start.x() * w, start.y() * h),
                                    end = Offset(end.x() * w, end.y() * h),
                                    strokeWidth = 6.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 4.dp.toPx(),
                                    center = Offset(start.x() * w, start.y() * h)
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 4.dp.toPx(),
                                    center = Offset(end.x() * w, end.y() * h)
                                )
                            }

                            // Left Leg (Green)
                            drawLineLandmarks(23, 25, Color.Green) // Hip to Knee
                            drawLineLandmarks(25, 27, Color.Green) // Knee to Ankle

                            // Right Leg (Red/Orange)
                            drawLineLandmarks(24, 26, Color(0xFFFF5722)) // Hip to Knee
                            drawLineLandmarks(26, 28, Color(0xFFFF5722)) // Knee to Ankle
                        }
                    }
                } else {
                    Text(
                        text = "Video preview...",
                        color = Color.White,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Progress Text
            Text(
                text = "🏃 ${uiState.currentReps} / ${uiState.targetReps} High Knees",
                fontSize = 24.sp,
                color = PrimarySlate,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { 
                    if (uiState.targetReps == 0) 0f else uiState.currentReps.toFloat() / uiState.targetReps 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimarySlate,
                trackColor = NeumorphicSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = when (uiState.status) {
                    AnalysisStatus.IDLE -> "Ready to analyze video"
                    AnalysisStatus.PROCESSING -> "Processing frame ${uiState.processedFrames} / ${uiState.totalFrames}"
                    AnalysisStatus.SUCCESS -> "Challenge Complete!"
                    AnalysisStatus.FAILED -> "Analysis failed or not enough reps."
                },
                color = PrimarySlate,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (uiState.status != AnalysisStatus.PROCESSING) {
                NeumorphicActionCircleButton(
                    text = "Analyze",
                    onClick = { 
                        selectedVideo?.let { viewModel.startAnalysis(it) } 
                    },
                    size = 100.dp,
                    textColor = PrimarySlate
                )
            }
        }
    }
}
