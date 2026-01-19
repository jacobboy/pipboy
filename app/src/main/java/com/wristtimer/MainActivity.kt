package com.wristtimer

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.wristtimer.presentation.theme.PipBoyTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            PipBoyTheme {
                TimerScreen(
                    isRunning = { TimerService.isRunning(this) },
                    getNextAlarmTime = { TimerService.getNextAlarmTime(this) },
                    onStart = { startTimerService() },
                    onStop = { stopTimerService() }
                )
            }
        }
    }

    private fun startTimerService() {
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_START
        }
        startForegroundService(intent)
    }

    private fun stopTimerService() {
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        startService(intent)
    }
}

@Composable
fun TimerScreen(
    isRunning: () -> Boolean,
    getNextAlarmTime: () -> Long,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    var running by remember { mutableStateOf(isRunning()) }
    var nextAlarmTime by remember { mutableLongStateOf(getNextAlarmTime()) }
    var timeRemaining by remember { mutableLongStateOf(0L) }

    // Refresh state periodically
    LaunchedEffect(Unit) {
        while (true) {
            running = isRunning()
            nextAlarmTime = getNextAlarmTime()
            if (running && nextAlarmTime > 0) {
                val remaining = nextAlarmTime - SystemClock.elapsedRealtime()
                timeRemaining = if (remaining > 0) remaining else 0
            } else {
                timeRemaining = 0
            }
            delay(1000)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Status text
        Text(
            text = if (running) "Timer Running" else "Timer Stopped",
            style = MaterialTheme.typography.title3,
            color = if (running) MaterialTheme.colors.primary else MaterialTheme.colors.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Time until next buzz
        if (running && timeRemaining > 0) {
            val minutes = (timeRemaining / 1000 / 60).toInt()
            val seconds = ((timeRemaining / 1000) % 60).toInt()
            Text(
                text = "Next buzz in\n${String.format("%02d:%02d", minutes, seconds)}",
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        } else if (!running) {
            Text(
                text = "Every 20 min",
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onBackground.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Start/Stop button
        Button(
            onClick = {
                if (running) {
                    onStop()
                    running = false
                } else {
                    onStart()
                    running = true
                }
            },
            modifier = Modifier.size(80.dp),
            colors = ButtonDefaults.buttonColors(
                backgroundColor = if (running) MaterialTheme.colors.secondary else MaterialTheme.colors.primary
            )
        ) {
            Text(
                text = if (running) "Stop" else "Start",
                style = MaterialTheme.typography.button
            )
        }
    }
}
