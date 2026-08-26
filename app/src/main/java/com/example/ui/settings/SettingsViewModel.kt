package com.example.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.SettingsDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val is24HourFormat: Boolean = true,
    val secondStyle: String = "Sweep",
    val theme: String = "Light",
    val sound: String = "Soft Bell",
    val vibration: Boolean = true
)

class SettingsViewModel(
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsDataStore.is24HourFormat.collect { is24h ->
                _uiState.update { it.copy(is24HourFormat = is24h) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.secondStyle.collect { secStyle ->
                _uiState.update { it.copy(secondStyle = secStyle) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.theme.collect { themeVal ->
                _uiState.update { it.copy(theme = themeVal) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.sound.collect { soundVal ->
                _uiState.update { it.copy(sound = soundVal) }
            }
        }
        viewModelScope.launch {
            settingsDataStore.vibration.collect { vib ->
                _uiState.update { it.copy(vibration = vib) }
            }
        }
    }

    fun set24HourFormat(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.set24HourFormat(enabled)
        }
    }

    fun setSecondStyle(style: String) {
        viewModelScope.launch {
            settingsDataStore.setSecondStyle(style)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch {
            settingsDataStore.setTheme(theme)
        }
    }

    fun setSound(sound: String) {
        viewModelScope.launch {
            settingsDataStore.setSound(sound)
        }
    }

    fun setVibration(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setVibration(enabled)
        }
    }
}
