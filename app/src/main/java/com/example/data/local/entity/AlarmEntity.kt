package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val repeatDays: String = "ALL", // "ALL", "WEEKDAY", "WEEKEND", "ONCE", or comma-separated days "1,2,3,4,5" (1=Mon..7=Sun)
    val label: String = "",
    val isEnabled: Boolean = true,
    val vibrate: Boolean = true,
    val sound: String = "Soft Bell",
    val challengeType: String = "NONE",     // "NONE" | "HIGH_KNEES"
    val challengeReps: Int = 10             // Số lần cần thực hiện
)
