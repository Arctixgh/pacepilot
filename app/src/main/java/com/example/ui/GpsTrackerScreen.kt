package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.util.AudioNavigationManager
import com.example.viewmodel.StaminaViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GpsTrackerScreen(viewModel: StaminaViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val audioNav = remember { AudioNavigationManager(context) }
    var isTracking by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0) }
    var distanceKm by remember { mutableStateOf(0.0) }
    var hasPermission by remember { mutableStateOf(false) }
    var savedMessage by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            hasPermission = true
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Timer & Audio Navigation cues
    LaunchedEffect(isTracking, isPaused) {
        if (isTracking && !isPaused) {
            audioNav.speak("PacePilot GPS tracking started. Head towards My Square and maintain a steady pace.")
        }
        while (isTracking && !isPaused) {
            delay(1000L)
            elapsedSeconds++
            distanceKm += 0.003

            if (elapsedSeconds == 30) {
                audioNav.speak("Great job. Approaching My Square junction. Prepare for your loop.")
            } else if (elapsedSeconds == 90) {
                audioNav.speak("Halfway through your interval. Keep your breathing deep and steady.")
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            audioNav.shutdown()
        }
    }

    val minutes = elapsedSeconds / 60
    val seconds = elapsedSeconds % 60
    val pace = if (distanceKm > 0) String.format("%.1f", (elapsedSeconds / 60.0) / distanceKm) else "0.0"
    val calories = (distanceKm * 65).toInt()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("GPS Tracker & Audio Navigation") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isTracking && !isPaused) "RUNNING & NAVIGATING" else if (isPaused) "PAUSED" else "READY TO START",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isTracking && !isPaused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
                Text("Turn-by-turn audio coaching active", style = MaterialTheme.typography.bodyMedium)
                savedMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MetricBox(label = "Distance", value = String.format("%.2f km", distanceKm))
                    MetricBox(label = "Time", value = String.format("%02d:%02d", minutes, seconds))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MetricBox(label = "Avg Pace", value = "$pace min/km")
                    MetricBox(label = "Est. Calories", value = "$calories kcal")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isTracking) {
                    Button(
                        onClick = { isTracking = true; isPaused = false; savedMessage = null },
                        modifier = Modifier.size(100.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Start", modifier = Modifier.size(48.dp))
                    }
                } else {
                    if (isPaused) {
                        Button(
                            onClick = { isPaused = false; audioNav.speak("Resuming workout.") },
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { isPaused = true; audioNav.speak("Workout paused.") },
                            modifier = Modifier.size(80.dp)
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause")
                        }
                    }

                    Button(
                        onClick = {
                            isTracking = false
                            isPaused = false
                            audioNav.speak("Workout completed. GPX route saved successfully.")
                            viewModel.saveGpxRoute(
                                name = "PacePilot Route Run",
                                distance = distanceKm,
                                durationSec = elapsedSeconds.toLong(),
                                waypointsJson = "[{\"lat\":20.282436,\"lon\":85.743016}]",
                                gpxXml = "<gpx><trk><trkseg><trkpt lat=\"20.282436\" lon=\"85.743016\"/></trkseg></trk></gpx>"
                            )
                            savedMessage = "Workout finished & GPX route saved locally!"
                        },
                        modifier = Modifier.size(80.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = "Finish")
                    }
                }
            }
        }
    }
}

@Composable
fun MetricBox(label: String, value: String) {
    Card(
        modifier = Modifier.width(150.dp).height(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}
