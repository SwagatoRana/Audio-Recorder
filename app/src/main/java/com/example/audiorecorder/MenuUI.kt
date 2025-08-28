package com.example.audiorecorder

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuUI(
    audioFiles: List<File>,
    onBackClick: () -> Unit = {}
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Black)
    ) {
       Column {
           TopAppBar(
               title = {
                   Text(
                   text = "Recording",
                   color = Color.White,
                   fontSize = 30.sp
                   )
               },
               navigationIcon = {
                   IconButton(onClick = { onBackClick() }) {
                       Icon(
                           imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                           contentDescription = "Back",
                           tint = Color.White
                       )
                   }
               }
           )
           LazyColumn(
               modifier = Modifier.fillMaxSize()
           ) {
               items(audioFiles) { file ->
                   Text(
                       text = file.name,
                       modifier = Modifier
                           .padding(8.dp)
                           .background(Color.DarkGray)
                           .fillMaxWidth()
                           .padding(12.dp)
                   )
               }
           }
       }
    }
}