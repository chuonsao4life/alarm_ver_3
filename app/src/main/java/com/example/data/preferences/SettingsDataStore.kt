package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "clock_settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val KEY_IS_24_HOUR = booleanPreferencesKey("is_24_hour_format")
        val KEY_SECOND_STYLE = stringPreferencesKey("second_style")
        val KEY_THEME = stringPreferencesKey("app_theme")
        val KEY_SOUND = stringPreferencesKey("alarm_sound")
        val KEY_VIBRATION = booleanPreferencesKey("alarm_vibration")
        val KEY_TIMER_PRESET_SECONDS = intPreferencesKey("timer_preset_seconds")
    }

    val is24HourFormat: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_IS_24_HOUR] ?: true
    }

    val secondStyle: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_SECOND_STYLE] ?: "Sweep"
    }

    val theme: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_THEME] ?: "Light"
    }

    val sound: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_SOUND] ?: "Soft Bell"
    }

    val vibration: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_VIBRATION] ?: true
    }

    val timerPresetSeconds: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_TIMER_PRESET_SECONDS] ?: 600 // 10 minutes
    }

    suspend fun set24HourFormat(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_24_HOUR] = enabled
        }
    }

    suspend fun setSecondStyle(style: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SECOND_STYLE] = style
        }
    }

    suspend fun setTheme(theme: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_THEME] = theme
        }
    }

    suspend fun setSound(sound: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SOUND] = sound
        }
    }

    suspend fun setVibration(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_VIBRATION] = enabled
        }
    }

    suspend fun setTimerPresetSeconds(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_TIMER_PRESET_SECONDS] = seconds
        }
    }
}
