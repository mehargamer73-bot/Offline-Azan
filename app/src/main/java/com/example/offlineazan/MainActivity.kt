package com.example.offlineazan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AzanScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AzanScreen() {
    val context = LocalContext.current
    var hour by remember { mutableIntStateOf(AzanPrefs.getHour(context)) }
    var minute by remember { mutableIntStateOf(AzanPrefs.getMinute(context)) }
    var enabled by remember { mutableStateOf(AzanPrefs.isEnabled(context)) }
    var showPicker by remember { mutableStateOf(false) }

    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    fun applyEnabled(on: Boolean) {
        enabled = on
        AzanPrefs.setEnabled(context, on)
        if (on) {
            AzanScheduler.schedule(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            AzanScheduler.cancel(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Azan Alarm",
            fontSize = 28.sp,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(32.dp))
        Text(
            formatTime(hour, minute),
            fontSize = 56.sp
        )
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { showPicker = true }) {
            Text("Azan ka waqt select karein")
        }
        Spacer(Modifier.height(32.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (enabled) "Alarm ON" else "Alarm OFF",
                fontSize = 20.sp
            )
            Switch(checked = enabled, onCheckedChange = { applyEnabled(it) })
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Yeh app bina internet ke kaam karti hai.",
            style = MaterialTheme.typography.bodySmall
        )
    }

    if (showPicker) {
        val state = rememberTimePickerState(
            initialHour = hour,
            initialMinute = minute,
            is24Hour = false
        )
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Azan ka waqt") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    hour = state.hour
                    minute = state.minute
                    AzanPrefs.saveTime(context, hour, minute)
                    if (enabled) AzanScheduler.schedule(context)
                    showPicker = false
                }) {
                    Text("Theek hai")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private fun formatTime(hour: Int, minute: Int): String {
    val h12 = if (hour % 12 == 0) 12 else hour % 12
    val suffix = if (hour < 12) "AM" else "PM"
    return String.format(Locale.US, "%d:%02d %s", h12, minute, suffix)
}
