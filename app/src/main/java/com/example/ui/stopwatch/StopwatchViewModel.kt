package com.example.ui.stopwatch

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class StopwatchStatus {
    IDLE,
    RUNNING,
    PAUSED
}

data class LapItem(
    val lapNumber: Int,
    val lapTimeMs: Long,
    val totalTimeMs: Long,
    val formattedLapTime: String,
    val formattedTotalTime: String
)

data class StopwatchUiState(
    val status: StopwatchStatus = StopwatchStatus.IDLE,
    val elapsedTimeMs: Long = 0L,
    val formattedTime: String = "00:00.00",
    val currentLapText: String = "",
    val laps: List<LapItem> = emptyList()
)

class StopwatchViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(StopwatchUiState())
    val uiState: StateFlow<StopwatchUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var startTime: Long = 0L
    private var accumulatedTime: Long = 0L
    private var lastLapTimeMs: Long = 0L

    fun start() {
        if (_uiState.value.status == StopwatchStatus.RUNNING) return

        startTime = SystemClock.elapsedRealtime()
        _uiState.update {
            it.copy(
                status = StopwatchStatus.RUNNING,
                currentLapText = if (it.laps.isEmpty()) "Lap 01" else String.format("Lap %02d", it.laps.size + 1)
            )
        }

        timerJob = viewModelScope.launch {
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                val totalElapsed = accumulatedTime + (now - startTime)

                _uiState.update {
                    it.copy(
                        elapsedTimeMs = totalElapsed,
                        formattedTime = formatStopwatchTime(totalElapsed)
                    )
                }
                delay(16) // ~60fps
            }
        }
    }

    fun stop() {
        if (_uiState.value.status != StopwatchStatus.RUNNING) return

        timerJob?.cancel()
        timerJob = null
        val now = SystemClock.elapsedRealtime()
        accumulatedTime += (now - startTime)

        _uiState.update {
            it.copy(
                status = StopwatchStatus.PAUSED,
                elapsedTimeMs = accumulatedTime,
                formattedTime = formatStopwatchTime(accumulatedTime)
            )
        }
    }

    fun reset() {
        timerJob?.cancel()
        timerJob = null
        accumulatedTime = 0L
        startTime = 0L
        lastLapTimeMs = 0L

        _uiState.update {
            StopwatchUiState()
        }
    }

    fun lap() {
        if (_uiState.value.status != StopwatchStatus.RUNNING) return

        val now = SystemClock.elapsedRealtime()
        val totalElapsed = accumulatedTime + (now - startTime)
        val lapDuration = totalElapsed - lastLapTimeMs
        lastLapTimeMs = totalElapsed

        val currentLaps = _uiState.value.laps
        val newLapNumber = currentLaps.size + 1

        val newLapItem = LapItem(
            lapNumber = newLapNumber,
            lapTimeMs = lapDuration,
            totalTimeMs = totalElapsed,
            formattedLapTime = formatStopwatchTime(lapDuration),
            formattedTotalTime = formatStopwatchTime(totalElapsed)
        )

        val updatedLaps = listOf(newLapItem) + currentLaps

        _uiState.update {
            it.copy(
                laps = updatedLaps,
                currentLapText = String.format("Lap %02d", newLapNumber + 1)
            )
        }
    }

    private fun formatStopwatchTime(timeMs: Long): String {
        val minutes = (timeMs / 60000) % 60
        val seconds = (timeMs / 1000) % 60
        val millis = (timeMs % 1000) / 10 // 2 digits (centiseconds)
        return String.format("%02d:%02d.%02d", minutes, seconds, millis)
    }
}
