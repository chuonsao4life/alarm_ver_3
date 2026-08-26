package com.example

import android.app.Application
import com.example.data.local.ClockDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.AlarmRepository
import com.example.data.repository.CityRepository
import com.example.notification.ClockNotificationHelper
import com.example.scheduler.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class ClockApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database by lazy { ClockDatabase.getDatabase(this, applicationScope) }
    val alarmRepository by lazy { AlarmRepository(database.alarmDao()) }
    val cityRepository by lazy { CityRepository(database.cityDao()) }
    val settingsDataStore by lazy { SettingsDataStore(this) }
    val alarmScheduler by lazy { AlarmScheduler(this) }

    override fun onCreate() {
        super.onCreate()
        ClockNotificationHelper(this).createNotificationChannels()
    }
}
