package com.example.ui.timer

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.SettingsDataStore
import com.example.notification.ClockNotificationHelper
import com.example.receiver.AlarmReceiver
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    FINISHED
}

data class TimerUiState(
    val totalSeconds: Int = 600, // 10:00
    val remainingSeconds: Int = 600,
    val progress: Float = 1.0f,
    val formattedTime: String = "10:00",
    val status: TimerStatus = TimerStatus.IDLE,
    val selectedPresetSeconds: Int = 600
)

class TimerViewModel(
    private val context: Context,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var targetEndTimeMs: Long = 0L

    init {
        viewModelScope.launch {
            settingsDataStore.timerPresetSeconds.collect { presetSec ->
                if (_uiState.value.status == TimerStatus.IDLE) {
                    setDuration(presetSec)
                }
            }
        }
    }

    fun setDuration(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = null
        val validSec = seconds.coerceAtLeast(1)

        _uiState.update {
            it.copy(
                totalSeconds = validSec,
                remainingSeconds = validSec,
                progress = 1.0f,
                formattedTime = formatTimerTime(validSec),
                status = TimerStatus.IDLE,
                selectedPresetSeconds = validSec
            )
        }

        viewModelScope.launch {
            settingsDataStore.setTimerPresetSeconds(validSec)
        }
    }

    fun start() {
        if (_uiState.value.status == TimerStatus.RUNNING) return

        val remaining = _uiState.value.remainingSeconds
        if (remaining <= 0) return

        targetEndTimeMs = SystemClock.elapsedRealtime() + (remaining * 1000L)

        _uiState.update {
            it.copy(status = TimerStatus.RUNNING)
        }

        scheduleSystemTimerAlarm(remaining)

        countdownJob = viewModelScope.launch {
            while (isActive) {
                val now = SystemClock.elapsedRealtime()
                val leftMs = targetEndTimeMs - now
                val leftSec = (leftMs / 1000).toInt() + if (leftMs % 1000 > 0) 1 else 0

                if (leftMs <= 0) {
                    onTimerFinished()
                    break
                } else {
                    val progressVal = leftMs.toFloat() / (_uiState.value.totalSeconds * 1000f)
                    _uiState.update {
                        it.copy(
                            remainingSeconds = leftSec,
                            progress = progressVal,
                            formattedTime = formatTimerTime(leftSec)
                        )
                    }
                }
                delay(100) // smooth ring animation
            }
        }
    }

    fun pause() {
        if (_uiState.value.status != TimerStatus.RUNNING) return

        countdownJob?.cancel()
        countdownJob = null
        cancelSystemTimerAlarm()

        val now = SystemClock.elapsedRealtime()
        val leftMs = (targetEndTimeMs - now).coerceAtLeast(0)
        val leftSec = (leftMs / 1000).toInt()

        _uiState.update {
            it.copy(
                status = TimerStatus.PAUSED,
                remainingSeconds = leftSec,
                formattedTime = formatTimerTime(leftSec)
            )
        }
    }

    fun reset() {
        countdownJob?.cancel()
        countdownJob = null
        cancelSystemTimerAlarm()

        val total = _uiState.value.totalSeconds
        _uiState.update {
            it.copy(
                remainingSeconds = total,
                progress = 1.0f,
                formattedTime = formatTimerTime(total),
                status = TimerStatus.IDLE
            )
        }
    }

    private fun onTimerFinished() {
        countdownJob?.cancel()
        countdownJob = null

        _uiState.update {
            it.copy(
                remainingSeconds = 0,
                progress = 0f,
                formattedTime = "00:00",
                status = TimerStatus.FINISHED
            )
        }

        // Trigger alarm receiver broadcast
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TIMER_EXPIRED
            putExtra(AlarmReceiver.EXTRA_TIMER_LABEL, "Timer finished")
        }
        context.sendBroadcast(intent)
    }

    private fun scheduleSystemTimerAlarm(secondsLeft: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TIMER_EXPIRED
            putExtra(AlarmReceiver.EXTRA_TIMER_LABEL, "Timer finished")
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ClockNotificationHelper.NOTIFICATION_ID_TIMER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + (secondsLeft * 1000L)
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } catch (e: Exception) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun cancelSystemTimerAlarm() {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_TIMER_EXPIRED
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ClockNotificationHelper.NOTIFICATION_ID_TIMER,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun formatTimerTime(totalSeconds: Int): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return if (hours > 0) {
            String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format("%02d:%02d", minutes, seconds)
        }
    }
}
