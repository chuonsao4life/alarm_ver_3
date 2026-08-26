package com.example.ui.challenge

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mediapipe.HighKneesCounter
import com.example.mediapipe.PoseLandmarkerHelper
import com.google.mediapipe.tasks.components.containers.NormalizedLandmark
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

enum class AnalysisStatus { IDLE, PROCESSING, SUCCESS, FAILED }

data class VideoAnalysisUiState(
    val targetReps: Int = 10,
    val currentReps: Int = 0,
    val totalFrames: Int = 0,
    val processedFrames: Int = 0,
    val status: AnalysisStatus = AnalysisStatus.IDLE,
    val landmarks: List<NormalizedLandmark>? = null,
    val currentFrameBitmap: Bitmap? = null
)

class VideoAnalysisViewModel(private val context: Context) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoAnalysisUiState())
    val uiState: StateFlow<VideoAnalysisUiState> = _uiState.asStateFlow()

    private val _availableVideos = MutableStateFlow<List<String>>(emptyList())
    val availableVideos: StateFlow<List<String>> = _availableVideos.asStateFlow()

    private var poseLandmarkerHelper: PoseLandmarkerHelper? = null
    private val highKneesCounter = HighKneesCounter()
    
    private var analysisJob: Job? = null
    private val frameBuffer = ConcurrentHashMap<Long, Bitmap>()
    private var processedCount = 0

    fun init(targetReps: Int) {
        _uiState.update { it.copy(targetReps = targetReps) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val listener = object : PoseLandmarkerHelper.PoseResultListener {
                    override fun onError(error: String) {
                        _uiState.update { it.copy(status = AnalysisStatus.FAILED) }
                    }

                    override fun onResults(result: PoseLandmarkerResult, timestampMs: Long) {
                        if (_uiState.value.status != AnalysisStatus.PROCESSING) return
                        
                        var reps = _uiState.value.currentReps
                        var currentLandmarks: List<NormalizedLandmark>? = null

                        if (result.landmarks().isNotEmpty()) {
                            reps = highKneesCounter.processLandmarks(result)
                            currentLandmarks = result.landmarks()[0]
                        }

                        val bitmap = frameBuffer.remove(timestampMs)
                        processedCount++

                        _uiState.update {
                            it.copy(
                                processedFrames = processedCount,
                                currentReps = reps,
                                landmarks = currentLandmarks,
                                currentFrameBitmap = bitmap ?: it.currentFrameBitmap
                            )
                        }

                        if (reps >= _uiState.value.targetReps) {
                            _uiState.update { it.copy(status = AnalysisStatus.SUCCESS) }
                        }
                    }
                }
                
                poseLandmarkerHelper = PoseLandmarkerHelper(context, listener)
                
                val videos = context.assets.list("sample_videos")?.filter { it.endsWith(".mp4") } ?: emptyList()
                _availableVideos.value = videos
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(status = AnalysisStatus.FAILED) }
            }
        }
    }

    fun startAnalysis(videoName: String) {
        if (_uiState.value.status == AnalysisStatus.PROCESSING) return

        processedCount = 0
        frameBuffer.clear()
        
        _uiState.update { 
            it.copy(
                status = AnalysisStatus.PROCESSING,
                currentReps = 0,
                processedFrames = 0,
                landmarks = null
            ) 
        }

        highKneesCounter.reset()

        analysisJob = viewModelScope.launch(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                val assetFd = context.assets.openFd("sample_videos/$videoName")
                retriever.setDataSource(assetFd.fileDescriptor, assetFd.startOffset, assetFd.length)
                
                val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                val durationMs = durationStr?.toLongOrNull() ?: 0L
                val stepMs = 150L // ~6 FPS
                val totalFrames = (durationMs / stepMs).toInt()
                
                _uiState.update { it.copy(totalFrames = totalFrames) }

                for (timeMs in 0 until durationMs step stepMs) {
                    if (_uiState.value.status == AnalysisStatus.SUCCESS) break
                    
                    val timeUs = timeMs * 1000
                    val frameBitmap = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)
                    
                    if (frameBitmap != null) {
                        val maxDim = 480f
                        val scale = maxDim / maxOf(frameBitmap.width, frameBitmap.height)
                        val scaledBitmap = if (scale < 1f) {
                            Bitmap.createScaledBitmap(frameBitmap, (frameBitmap.width * scale).toInt(), (frameBitmap.height * scale).toInt(), false)
                        } else {
                            frameBitmap
                        }
                        
                        val argbBitmap = scaledBitmap.copy(Bitmap.Config.ARGB_8888, false)
                        
                        // Buffer bitmap for when results callback arrives
                        frameBuffer[timeMs] = argbBitmap
                        
                        // Async detection - non-blocking
                        poseLandmarkerHelper?.detectAsync(argbBitmap, timeMs)
                    }
                    // Yield shortly to keep things flowing without OOM
                    delay(5)
                }

                // Wait a bit for pending callbacks
                delay(1000)
                
                if (_uiState.value.status != AnalysisStatus.SUCCESS) {
                    _uiState.update { it.copy(status = AnalysisStatus.FAILED) }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.update { it.copy(status = AnalysisStatus.FAILED) }
            } finally {
                try {
                    retriever.release()
                } catch (e: Exception) { }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        poseLandmarkerHelper?.close()
    }
}
