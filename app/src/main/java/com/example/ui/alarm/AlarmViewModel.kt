package com.example.ui.alarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.AlarmEntity
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.AlarmRepository
import com.example.scheduler.AlarmScheduler
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AlarmUiState(
    val alarms: List<AlarmEntity> = emptyList(),
    val is24HourFormat: Boolean = true,
    val isAddEditDialogOpen: Boolean = false,
    val selectedAlarmToEdit: AlarmEntity? = null
)

class AlarmViewModel(
    private val alarmRepository: AlarmRepository,
    private val alarmScheduler: AlarmScheduler,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(AlarmUiState())
    val uiState: StateFlow<AlarmUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                alarmRepository.allAlarms,
                settingsDataStore.is24HourFormat
            ) { alarms, is24h ->
                Pair(alarms, is24h)
            }.collect { (alarms, is24h) ->
                _uiState.update {
                    it.copy(
                        alarms = alarms,
                        is24HourFormat = is24h
                    )
                }
            }
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, isEnabled: Boolean) {
        val updated = alarm.copy(isEnabled = isEnabled)
        viewModelScope.launch {
            alarmRepository.updateAlarm(updated)
            if (isEnabled) {
                alarmScheduler.scheduleAlarm(updated)
            } else {
                alarmScheduler.cancelAlarm(alarm.id)
            }
        }
    }

    fun openAddAlarmDialog() {
        _uiState.update {
            it.copy(
                isAddEditDialogOpen = true,
                selectedAlarmToEdit = null
            )
        }
    }

    fun openEditAlarmDialog(alarm: AlarmEntity) {
        _uiState.update {
            it.copy(
                isAddEditDialogOpen = true,
                selectedAlarmToEdit = alarm
            )
        }
    }

    fun closeAddEditDialog() {
        _uiState.update {
            it.copy(
                isAddEditDialogOpen = false,
                selectedAlarmToEdit = null
            )
        }
    }

    fun saveAlarm(
        id: Long,
        hour: Int,
        minute: Int,
        repeatDays: String,
        label: String,
        vibrate: Boolean,
        challengeType: String,
        challengeReps: Int
    ) {
        viewModelScope.launch {
            val alarm = AlarmEntity(
                id = if (id > 0) id else 0,
                hour = hour,
                minute = minute,
                repeatDays = repeatDays,
                label = label,
                isEnabled = true,
                vibrate = vibrate,
                challengeType = challengeType,
                challengeReps = challengeReps
            )
            if (id > 0) {
                alarmRepository.updateAlarm(alarm)
                alarmScheduler.scheduleAlarm(alarm)
            } else {
                val newId = alarmRepository.insertAlarm(alarm)
                alarmScheduler.scheduleAlarm(alarm.copy(id = newId))
            }
            closeAddEditDialog()
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            alarmScheduler.cancelAlarm(alarm.id)
            alarmRepository.deleteAlarm(alarm)
            closeAddEditDialog()
        }
    }
}
