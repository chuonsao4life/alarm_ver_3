package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.ClockDatabase
import com.example.scheduler.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == "android.intent.action.MY_PACKAGE_REPLACED") {
            val scope = CoroutineScope(Dispatchers.IO)
            val database = ClockDatabase.getDatabase(context, scope)
            val scheduler = AlarmScheduler(context)

            scope.launch {
                val enabledAlarms = database.alarmDao().getEnabledAlarms()
                for (alarm in enabledAlarms) {
                    scheduler.scheduleAlarm(alarm)
                }
            }
        }
    }
}
