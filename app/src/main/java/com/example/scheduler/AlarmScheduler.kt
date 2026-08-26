package com.example.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.entity.AlarmEntity
import com.example.receiver.AlarmReceiver
import java.util.Calendar

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(alarm: AlarmEntity) {
        if (!alarm.isEnabled) return

        val triggerTimeMs = calculateNextTriggerTime(alarm.hour, alarm.minute, alarm.repeatDays)

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
            putExtra(AlarmReceiver.EXTRA_ALARM_ID, alarm.id)
            val timeFormatted = String.format("%02d:%02d", alarm.hour, alarm.minute)
            putExtra(AlarmReceiver.EXTRA_ALARM_TIME, timeFormatted)
            putExtra(AlarmReceiver.EXTRA_ALARM_LABEL, alarm.label)
            putExtra(AlarmReceiver.EXTRA_ALARM_VIBRATE, alarm.vibrate)
            putExtra(AlarmReceiver.EXTRA_CHALLENGE_TYPE, alarm.challengeType)
            putExtra(AlarmReceiver.EXTRA_CHALLENGE_REPS, alarm.challengeReps)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarm.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmClockInfo = AlarmManager.AlarmClockInfo(triggerTimeMs, pendingIntent)
        try {
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } catch (e: SecurityException) {
            // Fallback for missing exact alarm permission
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTimeMs, pendingIntent)
        }
    }

    fun cancelAlarm(alarmId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    private fun calculateNextTriggerTime(hour: Int, minute: Int, repeatDays: String): Long {
        val now = Calendar.getInstance()
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Days of week mapping: Calendar.MONDAY (2)..Calendar.SUNDAY (1)
        val validCalendarDays = when (repeatDays) {
            "ALL" -> setOf(
                Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
                Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
            )
            "WEEKDAY" -> setOf(
                Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY,
                Calendar.THURSDAY, Calendar.FRIDAY
            )
            "WEEKEND" -> setOf(Calendar.SATURDAY, Calendar.SUNDAY)
            else -> {
                // Comma separated numbers 1..7 where 1=Mon, 7=Sun
                val days = repeatDays.split(",").mapNotNull { it.trim().toIntOrNull() }
                if (days.isEmpty()) {
                    emptySet()
                } else {
                    days.map { dayNum ->
                        when (dayNum) {
                            1 -> Calendar.MONDAY
                            2 -> Calendar.TUESDAY
                            3 -> Calendar.WEDNESDAY
                            4 -> Calendar.THURSDAY
                            5 -> Calendar.FRIDAY
                            6 -> Calendar.SATURDAY
                            7 -> Calendar.SUNDAY
                            else -> Calendar.MONDAY
                        }
                    }.toSet()
                }
            }
        }

        if (validCalendarDays.isEmpty()) {
            // One-time alarm: if time has passed today, schedule for tomorrow
            if (calendar.timeInMillis <= now.timeInMillis) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            return calendar.timeInMillis
        }

        // Find the next matching day
        for (i in 0..7) {
            val candidate = (calendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, i)
            }
            val dayOfWeek = candidate.get(Calendar.DAY_OF_WEEK)
            if (validCalendarDays.contains(dayOfWeek) && candidate.timeInMillis > now.timeInMillis) {
                return candidate.timeInMillis
            }
        }

        // Default fallback: next week same day
        calendar.add(Calendar.DAY_OF_YEAR, 7)
        return calendar.timeInMillis
    }
}
