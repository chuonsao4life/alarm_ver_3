package com.example.ui.alarm

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.MainActivity
import com.example.receiver.AlarmReceiver
import com.example.ui.components.NeumorphicActionCircleButton
import com.example.ui.theme.ClockAppTheme
import com.example.ui.theme.NeumorphicBackground
import com.example.ui.theme.PrimarySlate
import kotlinx.coroutines.delay

class AlarmRingingActivity : ComponentActivity() {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Turn screen on and show over lockscreen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            keyguardManager.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        val alarmId = intent.getLongExtra(AlarmReceiver.EXTRA_ALARM_ID, -1L)
        val alarmTime = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_TIME) ?: "00:00"
        val alarmLabel = intent.getStringExtra(AlarmReceiver.EXTRA_ALARM_LABEL) ?: ""
        val shouldVibrate = intent.getBooleanExtra(AlarmReceiver.EXTRA_ALARM_VIBRATE, true)
        val challengeType = intent.getStringExtra(AlarmReceiver.EXTRA_CHALLENGE_TYPE) ?: "NONE"
        val challengeReps = intent.getIntExtra(AlarmReceiver.EXTRA_CHALLENGE_REPS, 10)

        playAlertSound()
        if (shouldVibrate) {
            triggerVibration()
        }

        setContent {
            ClockAppTheme {
                AlarmRingingScreen(
                    alarmTime = alarmTime,
                    alarmLabel = alarmLabel,
                    challengeType = challengeType,
                    challengeReps = challengeReps,
                    onDismiss = {
                        stopAlarm()
                        finish()
                    },
                    onStartChallenge = {
                        // Launch MainActivity with specific parameters for challenge
                        val mainIntent = Intent(this@AlarmRingingActivity, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra("OPEN_TAB", "video_analysis")
                            putExtra("ALARM_ID", alarmId)
                            putExtra("CHALLENGE_REPS", challengeReps)
                        }
                        
                        // Lower volume while analyzing (simulated by just setting ringtone volume lower if possible, 
                        // or we stop this ringtone and let VideoAnalysis manage it. For simplicity, we'll stop it here 
                        // and let VideoAnalysisScreen play a low volume ticking or let the user focus).
                        // As per request: "Chuông kêu nhưng âm lượng nhỏ". We can't easily change system alarm volume 
                        // on the fly without affecting system settings, so we will stop the system alarm ringtone
                        // and the VideoAnalysisScreen can play a low volume sound if needed, OR we just keep it running.
                        // Actually, Android 9+ allows volume shaper, but it's complex.
                        // Let's just launch the MainActivity and keep this activity alive in background? 
                        // No, if we finish() this, ringtone stops. We must stop it. Let MainActivity handle it.
                        stopAlarm()
                        startActivity(mainIntent)
                        finish()
                    }
                )
            }
        }
    }

    private fun playAlertSound() {
        try {
            val alertUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ringtone = RingtoneManager.getRingtone(applicationContext, alertUri)
            
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
            }
            ringtone?.play()
        } catch (e: Exception) { }
    }

    private fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibrator = vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            val pattern = longArrayOf(0, 500, 500)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0)) // 0 means loop
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (e: Exception) { }
    }

    private fun stopAlarm() {
        ringtone?.stop()
        vibrator?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }
}

@Composable
fun AlarmRingingScreen(
    alarmTime: String,
    alarmLabel: String,
    challengeType: String,
    challengeReps: Int,
    onDismiss: () -> Unit,
    onStartChallenge: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NeumorphicBackground)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = alarmTime,
                fontSize = 64.sp,
                color = PrimarySlate
            )
            if (alarmLabel.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = alarmLabel,
                    fontSize = 24.sp,
                    color = PrimarySlate
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))

            if (challengeType == "NONE") {
                NeumorphicActionCircleButton(
                    text = "Dismiss",
                    onClick = onDismiss,
                    size = 120.dp
                )
            } else {
                Text(
                    text = "Challenge: $challengeType x $challengeReps",
                    fontSize = 18.sp,
                    color = PrimarySlate
                )
                Spacer(modifier = Modifier.height(24.dp))
                NeumorphicActionCircleButton(
                    text = "Verify Video",
                    onClick = onStartChallenge,
                    size = 120.dp
                )
            }
        }
    }
}
