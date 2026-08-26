package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.local.ClockDatabase
import com.example.notification.ClockNotificationHelper
import com.example.scheduler.AlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_ALARM_TRIGGER = "com.aistudio.clock.ALARM_TRIGGER"
        const val ACTION_TIMER_EXPIRED = "com.aistudio.clock.TIMER_EXPIRED"

        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_ALARM_TIME = "extra_alarm_time"
        const val EXTRA_ALARM_LABEL = "extra_alarm_label"
        const val EXTRA_ALARM_VIBRATE = "extra_alarm_vibrate"
        const val EXTRA_CHALLENGE_TYPE = "extra_challenge_type"
        const val EXTRA_CHALLENGE_REPS = "extra_challenge_reps"
        const val EXTRA_TIMER_LABEL = "extra_timer_label"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val notificationHelper = ClockNotificationHelper(context)

        when (intent.action) {
            ACTION_ALARM_TRIGGER -> {
                val alarmId = intent.getLongExtra(EXTRA_ALARM_ID, -1L)
                val alarmTime = intent.getStringExtra(EXTRA_ALARM_TIME) ?: "00:00"
                val alarmLabel = intent.getStringExtra(EXTRA_ALARM_LABEL) ?: ""
                val shouldVibrate = intent.getBooleanExtra(EXTRA_ALARM_VIBRATE, true)
                val challengeType = intent.getStringExtra(EXTRA_CHALLENGE_TYPE) ?: "NONE"
                val challengeReps = intent.getIntExtra(EXTRA_CHALLENGE_REPS, 10)

                // Trigger Notification
                notificationHelper.showAlarmNotification(alarmId, alarmTime, alarmLabel)

                // Launch Full Screen Activity
                val activityIntent = Intent(context, com.example.ui.alarm.AlarmRingingActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(EXTRA_ALARM_ID, alarmId)
                    putExtra(EXTRA_ALARM_TIME, alarmTime)
                    putExtra(EXTRA_ALARM_LABEL, alarmLabel)
                    putExtra(EXTRA_ALARM_VIBRATE, shouldVibrate)
                    putExtra(EXTRA_CHALLENGE_TYPE, challengeType)
                    putExtra(EXTRA_CHALLENGE_REPS, challengeReps)
                }
                context.startActivity(activityIntent)

                // Re-schedule recurring alarm
                if (alarmId != -1L) {
                    val scope = CoroutineScope(Dispatchers.IO)
                    val db = ClockDatabase.getDatabase(context, scope)
                    scope.launch {
                        val alarm = db.alarmDao().getAlarmById(alarmId)
                        if (alarm != null && alarm.isEnabled) {
                            val scheduler = AlarmScheduler(context)
                            scheduler.scheduleAlarm(alarm)
                        }
                    }
                }
            }

            ACTION_TIMER_EXPIRED -> {
                val timerLabel = intent.getStringExtra(EXTRA_TIMER_LABEL) ?: "Timer finished"
                notificationHelper.showTimerFinishedNotification(timerLabel)
                playAlertSound(context)
                triggerVibration(context)
            }
        }
    }

    private fun playAlertSound(context: Context) {
        try {
            val alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(context, alertUri)
            ringtone?.play()
        } catch (e: Exception) {
            // Ignore if audio is unavailable
        }
    }

    private fun triggerVibration(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                val vibrator = vibratorManager.defaultVibrator
                val pattern = longArrayOf(0, 500, 200, 500)
                vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                val pattern = longArrayOf(0, 500, 200, 500)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(pattern, -1)
                }
            }
        } catch (e: Exception) {
            // Ignore if vibration fails
        }
    }
}
