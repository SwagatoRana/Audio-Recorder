package com.example.audiorecorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.input.pointer.pointerInput


@Composable
fun SaveConfirmation(
    fileName: String,
    onFileNameChange: (String) -> Unit,
    onConfirm : () -> Unit,
    onCancel : () -> Unit
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .height(300.dp)
                .fillMaxWidth(.9f)
                .background(color = Color.Gray, shape = RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(30.dp)
            ) {
                Text(
                    text = "Save Recording?",
                    fontSize = 35.sp,
                    color = Color.Black
                )
                OutlinedTextField(
                    value = fileName,
                    onValueChange = { onFileNameChange(it) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(45.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(120.dp)
                            .height(45.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = .8f))
                            .clickable { onCancel() }
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 25.sp,
                            color = Color.White.copy(alpha = .8f)
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .width(120.dp)
                            .height(45.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = .8f))
                            .clickable { onConfirm() }
                    ) {
                        Text(
                            text = "Yes",
                            fontSize = 25.sp,
                            color = Color.White.copy(alpha = .8f)
                        )
                    }
                }
            }
        }
    }
}