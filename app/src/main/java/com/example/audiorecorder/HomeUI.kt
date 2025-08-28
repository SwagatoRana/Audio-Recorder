package com.example.audiorecorder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.audiorecorder.ui.theme.gray
import com.example.audiorecorder.ui.theme.orange

@Composable
fun Home(
    isRecording: Boolean,
    isPaused: Boolean,
    resetTimer: Boolean,
    showSaveDialog: Boolean,
    editableFileName: String,
    onFileNameChange: (String) -> Unit,
    onPlayPauseClick: () -> Unit = {},
    onDiscardClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    onConfirmSaveClick: () -> Unit = {},
    onConfirmCancelClick: () -> Unit = {},
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Timer(
                modifier = Modifier,
                isRecording = isRecording,
                isPaused = isPaused,
                onReset = resetTimer
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(45.dp)
            ) {
                Button(
                    image = painterResource(id = R.drawable.clear),
                    contentDescription = "Clear",
                    backgroundColor = gray,
                    onClick = onDiscardClick
                )
                Button(
                    image = painterResource(id = if(!isRecording) R.drawable.play else R.drawable.pause),
                    contentDescription = "Play/Pause",
                    backgroundColor = orange,
                    onClick = onPlayPauseClick
                )
                Button(
                    image = painterResource(id = if(isRecording || isPaused) R.drawable.done else R.drawable.menu),
                    contentDescription = "Done",
                    backgroundColor = gray,
                    onClick = if(isRecording || isPaused) onSaveClick else onMenuClick
                )
            }
        }
    }
    if (showSaveDialog) {
        SaveConfirmation(
            fileName = editableFileName,
            onFileNameChange = onFileNameChange,
            onConfirm = onConfirmSaveClick,
            onCancel = onConfirmCancelClick
        )
    }

}