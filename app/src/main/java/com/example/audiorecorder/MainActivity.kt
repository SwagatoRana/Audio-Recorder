package com.example.audiorecorder

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audiorecorder.ui.theme.AudioRecorderTheme
import com.example.audiorecorder.ui.theme.gray
import com.example.audiorecorder.ui.theme.orange
import java.io.File
import java.io.FileDescriptor
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Timer


class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    private lateinit var recorder: MediaRecorder
    private var fileName = ""
    private var isRecording by mutableStateOf(false)
    private var isPaused by mutableStateOf(false)
    private var resetTimer by mutableStateOf(false)
    private var audioUri: Uri? = null
    private var editableFileName by mutableStateOf("")

    private var showSaveDialog by mutableStateOf(false)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            AudioRecorderTheme {

                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = Screen.Home.route) {
                    composable(Screen.Home.route) {
                        Home(
                            isRecording = isRecording,
                            isPaused = isPaused,
                            resetTimer = resetTimer,
                            showSaveDialog = showSaveDialog,
                            editableFileName = editableFileName,
                            onFileNameChange = { editableFileName = it },
                            onPlayPauseClick = {
                                if(!isRecording && !isPaused){
                                    startRecording()
                                }
                                else if (isRecording && !isPaused){
                                    pauseRecording()
                                }
                                else{
                                    resumeRecording()
                                }
                            },
                            onDiscardClick = {
                                discardRecording()
                            },
                            onSaveClick = {
                                pauseRecording()
                                showSaveDialog = true
                            },
                            onMenuClick = {
                                navController.navigate(Screen.Menu.route)
                            },
                            onConfirmSaveClick = {
                                confirmSave()
                            },
                            onConfirmCancelClick = {
                                confirmCancel()
                            }
                        )
                    }
                    composable(Screen.Menu.route) {
                        MenuUI(
                            audioFiles = getAudioFiles(),
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        requestAudioPermissions()

    }
    private fun requestAudioPermissions() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_AUDIO)
        }

        permissions.forEach {
            if (checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(it)
            }
        }
    }

    private var pfd: ParcelFileDescriptor? = null

    private fun startRecording(){
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Please grant Microphone permission from App Settings", Toast.LENGTH_SHORT).show()
            return
        }

        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(this)
        } else {
            MediaRecorder()
        }

        var simpleDateFormat = SimpleDateFormat("yyyy.MM.DD.hh.mm.ss")
        var date = simpleDateFormat.format(Date())
        val prefs = getSharedPreferences("audio_prefs", MODE_PRIVATE)
        var index = prefs.getInt("record_index", 0) + 1
        prefs.edit().putInt("record_index", index).apply()
        fileName = "audio_record_$index"
        editableFileName = fileName

        val resolver = contentResolver
        val audioCollection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val audioDetails = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val relativePath = "Music/MyAudioRecorder"
                val musicDir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
                    "MyAudioRecorder"
                )
                if (!musicDir.exists()) {
                    musicDir.mkdirs()
                }

                put(MediaStore.Audio.Media.RELATIVE_PATH, relativePath)
            }
        }

        audioUri = resolver.insert(audioCollection, audioDetails)
        if (audioUri == null) {
            Toast.makeText(this, "Error creating audio file", Toast.LENGTH_SHORT).show()
            return
        }
        
        recorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            pfd = contentResolver.openFileDescriptor(audioUri!!, "w")
            if (pfd == null) throw IOException("Can't open file descriptor")
            recorder.setOutputFile(pfd!!.fileDescriptor)

            try {
                prepare()
                isRecording = true
                isPaused = false
                resetTimer = false
                start()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity, "${e.message}", Toast.LENGTH_LONG).show()
                discardRecordingInternal()
            }
        }
    }
    private fun pauseRecording(){
        recorder.pause()
        isPaused = true
        isRecording  = false
    }
    private fun resumeRecording(){
        recorder.resume()
        isPaused = false
        isRecording = true
    }
    private fun discardRecording(){
        discardRecordingInternal()
        isRecording = false
        isPaused = false
        resetTimer = true
    }
    private fun discardRecordingInternal() {
        if (isRecording || isPaused) {
            try {
                recorder.stop()
                recorder.release()
                Toast.makeText(this, "Recording discarded", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            try {
                pfd?.close()
            } catch (e: IOException) {
                e.printStackTrace()
            }

            audioUri?.let {
                contentResolver.delete(it, null, null)
            }
            audioUri = null
        }
    }
    private fun saveRecording(){
        try {
            recorder.stop()
            recorder.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            pfd?.close()
        } catch (e: IOException) {
            e.printStackTrace()
        }

        isRecording = false
        isPaused = false
        resetTimer = true
    }
    private fun confirmCancel(){
        discardRecording()
        showSaveDialog = false
    }
    private fun confirmSave(){
        audioUri?.let { uri ->
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, editableFileName)
            }
            contentResolver.update(uri, values, null, null)
        }
        saveRecording()
        Toast.makeText(this, "Recording saved", Toast.LENGTH_SHORT).show()
        showSaveDialog = false
    }

    private fun getAudioFiles(): List<File> {
        val musicDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC),
            "MyAudioRecorder"
        )
        return musicDir.listFiles()?.filter { it.extension == "mp3" } ?: emptyList()
    }


}