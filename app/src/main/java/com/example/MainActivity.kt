package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.ClockApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val openTab = intent?.getStringExtra("OPEN_TAB") ?: "video_analysis"
        val alarmId = intent?.getLongExtra("ALARM_ID", -1L) ?: -1L
        val challengeReps = intent?.getIntExtra("CHALLENGE_REPS", 10) ?: 10
        setContent {
            ClockApp(initialTab = openTab, alarmId = alarmId, challengeReps = challengeReps)
        }
    }
}
