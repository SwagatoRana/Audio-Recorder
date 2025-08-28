package com.example.audiorecorder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.w3c.dom.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

@Composable
fun Timer(
    modifier: Modifier,
    isRecording: Boolean,
    isPaused: Boolean,
    onReset: Boolean = false
) {
    var elapsedTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(onReset) {
        if (onReset) {
            elapsedTime = 0L
        }
    }

    LaunchedEffect(isRecording, isPaused) {
        val startTime = System.currentTimeMillis() - elapsedTime
        if (isRecording && !isPaused) {
            while (true) {
                elapsedTime = System.currentTimeMillis() - startTime
                delay(1000)
            }
        }
    }

    val hours = TimeUnit.MILLISECONDS.toHours(elapsedTime)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(elapsedTime) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(elapsedTime) % 60
    val timeString = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    Box(
        modifier = Modifier
            .height(700.dp)
            .fillMaxWidth()
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = timeString, fontSize = 40.sp, color = Color.White)
    }
}