package com.example.ui.challenge

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker.PoseLandmarkerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun HighKneesTestScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var landmarks by remember { mutableStateOf<List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>?>(null) }

    var flagLeft by remember { mutableStateOf(false) }
    var flagRight by remember { mutableStateOf(false) }
    var reps by remember { mutableStateOf(0) }
    val targetReps = 10

    var isPlaying by remember { mutableStateOf(false) }
    var videoFiles by remember { mutableStateOf(emptyList<String>()) }
    var selectedVideo by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val files = context.assets.list("videos")?.toList() ?: emptyList()
            videoFiles = files.filter { it.endsWith(".mp4") }
            selectedVideo = videoFiles.firstOrNull()
        } catch (e: Exception) {
            errorMessage = "Lỗi đọc thư mục videos: ${e.message}"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onNavigateBack) {
            Text("Quay lại")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("High Knees Tracker Test", style = MaterialTheme.typography.headlineMedium)

        if (errorMessage != null) {
            Text(errorMessage!!, color = MaterialTheme.colorScheme.error)
        }

        Text("Số lượng video trong assets/videos/: ${videoFiles.size}")
        if (videoFiles.isEmpty()) {
            Text("Vui lòng upload file mp4 vào thư mục: \napp/src/main/assets/videos/\nsau đó khởi động lại app.", color = MaterialTheme.colorScheme.primary)
        } else {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                videoFiles.forEach { file ->
                    Button(
                        onClick = { selectedVideo = file },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedVideo == file) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text(file)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Tiến độ: $reps / $targetReps", style = MaterialTheme.typography.headlineLarge)
        Text("Cờ Trái (Gối trái lên): $flagLeft", style = MaterialTheme.typography.bodyLarge)
        Text("Cờ Phải (Gối phải lên): $flagRight", style = MaterialTheme.typography.bodyLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            if (!isPlaying && selectedVideo != null) {
                isPlaying = true
                reps = 0
                flagLeft = false
                flagRight = false
            }
        }, enabled = !isPlaying && selectedVideo != null) {
            Text(if (isPlaying) "Đang phân tích..." else "Bắt đầu phân tích")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .background(Color.Black, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            currentBitmap?.let { bmp ->
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                landmarks?.let { lm ->
                    if (lm.size > 28) { // Make sure indices exist
                        val leftHip = lm[23]
                        val rightHip = lm[24]
                        val leftKnee = lm[25]
                        val rightKnee = lm[26]
                        val leftAnkle = lm[27]
                        val rightAnkle = lm[28]

                        // Determine render size to match bitmap aspect ratio inside Box
                        // Since image scales to fit, we need exact rendering bounds, but for simplicity
                        // we assume the Canvas maps directly if the Box is aspect-ratio matched.
                        // Wait, Image by default uses ContentScale.Fit. We need the actual image rect.
                        // To keep it simple, we can just draw over the canvas sizes.
                        // This might be slightly offset if the aspect ratio doesn't match the Box exactly.
                        val w = size.width
                        val h = size.height

                        // Draw lines Left (Red)
                        drawLine(Color.Red, Offset(leftHip.x() * w, leftHip.y() * h), Offset(leftKnee.x() * w, leftKnee.y() * h), strokeWidth = 8f)
                        drawLine(Color.Red, Offset(leftKnee.x() * w, leftKnee.y() * h), Offset(leftAnkle.x() * w, leftAnkle.y() * h), strokeWidth = 8f)

                        // Draw lines Right (Blue)
                        drawLine(Color.Blue, Offset(rightHip.x() * w, rightHip.y() * h), Offset(rightKnee.x() * w, rightKnee.y() * h), strokeWidth = 8f)
                        drawLine(Color.Blue, Offset(rightKnee.x() * w, rightKnee.y() * h), Offset(rightAnkle.x() * w, rightAnkle.y() * h), strokeWidth = 8f)
                        
                        // Draw joints
                        drawCircle(Color.White, radius = 10f, center = Offset(leftHip.x() * w, leftHip.y() * h))
                        drawCircle(Color.White, radius = 10f, center = Offset(leftKnee.x() * w, leftKnee.y() * h))
                        drawCircle(Color.White, radius = 10f, center = Offset(leftAnkle.x() * w, leftAnkle.y() * h))
                        
                        drawCircle(Color.White, radius = 10f, center = Offset(rightHip.x() * w, rightHip.y() * h))
                        drawCircle(Color.White, radius = 10f, center = Offset(rightKnee.x() * w, rightKnee.y() * h))
                        drawCircle(Color.White, radius = 10f, center = Offset(rightAnkle.x() * w, rightAnkle.y() * h))
                    }
                }
            }
        }
    }

    LaunchedEffect(isPlaying) {
        if (isPlaying && selectedVideo != null) {
            withContext(Dispatchers.IO) {
                var landmarker: PoseLandmarker? = null
                var retriever: MediaMetadataRetriever? = null
                try {
                    val baseOptions = BaseOptions.builder().setModelAssetPath("models/pose_landmarker_lite.task").build()
                    val options = PoseLandmarkerOptions.builder()
                        .setBaseOptions(baseOptions)
                        .setRunningMode(RunningMode.VIDEO)
                        .build()
                    landmarker = PoseLandmarker.createFromOptions(context, options)

                    val afd = context.assets.openFd("videos/$selectedVideo")
                    retriever = MediaMetadataRetriever()
                    retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)

                    val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    val durationMs = durationStr?.toLongOrNull() ?: 0L

                    for (timeMs in 0 until durationMs step 100) { // 10 fps to prevent OOM
                        val bitmap = retriever.getFrameAtTime(timeMs * 1000, MediaMetadataRetriever.OPTION_CLOSEST)
                        if (bitmap != null) {
                            // Scale down for speed & memory
                            val scaleFactor = 0.5f 
                            val scaledWidth = (bitmap.width * scaleFactor).toInt()
                            val scaledHeight = (bitmap.height * scaleFactor).toInt()
                            val scaled = Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, false)
                            val mpImage = BitmapImageBuilder(scaled).build()
                            
                            val result = landmarker.detectForVideo(mpImage, timeMs)

                            withContext(Dispatchers.Main) {
                                currentBitmap = scaled
                                val newLandmarks = result.landmarks().firstOrNull()
                                landmarks = newLandmarks

                                if (newLandmarks != null && newLandmarks.size > 28) {
                                    val leftHip = newLandmarks[23]
                                    val rightHip = newLandmarks[24]
                                    val leftKnee = newLandmarks[25]
                                    val rightKnee = newLandmarks[26]

                                    val isLeftUp = leftKnee.y() < leftHip.y()
                                    val isRightUp = rightKnee.y() < rightHip.y()

                                    if (isLeftUp) flagLeft = true
                                    if (isRightUp) flagRight = true

                                    if (!isLeftUp && !isRightUp) {
                                        if (flagLeft && flagRight) {
                                            reps += 2
                                            flagLeft = false
                                            flagRight = false
                                        }
                                    }
                                }
                            }
                            bitmap.recycle() // free memory
                        }
                        delay(50) // simulate playback speed (~20fps)
                    }
                    afd.close()
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    landmarker?.close()
                    retriever?.release()
                    withContext(Dispatchers.Main) {
                        isPlaying = false
                    }
                }
            }
        }
    }
}
