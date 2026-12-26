package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.util.InAppUpdateManager
import com.example.util.UpdateInfo
import com.example.viewmodel.StaminaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: StaminaViewModel,
    onNavigateTracker: () -> Unit,
    onNavigateRoutes: () -> Unit,
    onNavigateCoach: () -> Unit,
    onNavigateAnalytics: () -> Unit,
    onNavigateHistory: () -> Unit
) {
    val workouts by viewModel.workouts.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val currentDay = profile?.currentDay ?: 1
    val scope = rememberCoroutineScope()
    var aiAdvice by remember { mutableStateOf("Loading AI Stamina Coach insight...") }

    val context = LocalContext.current
    val updateManager = remember { InAppUpdateManager(context) }
    var showUpdateDialog by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf(UpdateInfo(false, BuildConfig.VERSION_NAME, "", "")) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(showUpdateDialog) {
        if (showUpdateDialog) {
            updateInfo = updateManager.checkForUpdates()
        }
    }

    if (showUpdateDialog) {
        UpdateDialog(
            updateInfo = updateInfo,
            statusMessage = statusMessage,
            onDismiss = { showUpdateDialog = false },
            onUpdate = {
                if (updateInfo.downloadUrl.isNotBlank()) {
                    updateManager.downloadAndInstall(updateInfo.downloadUrl) { status ->
                        statusMessage = status
                    }
                }
            }
        )
    }

    val todayWorkouts = workouts.filter { it.dayNumber == currentDay }
    val morningWorkout = todayWorkouts.find { it.sessionType == "Morning" }
    val eveningWorkout = todayWorkouts.find { it.sessionType == "Evening" }

    LaunchedEffect(currentDay) {
        aiAdvice = viewModel.fetchAiCoachAdvice("Give me a motivational running tip for Day $currentDay of my 21-day stamina endurance plan in Gothapatna/Nuagan Bhubaneswar.")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PacePilot Dashboard (Day $currentDay/21)") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                actions = {
                    IconButton(onClick = { showUpdateDialog = true }) {
                        Icon(Icons.Default.SystemUpdate, contentDescription = "Check for Updates")
                    }
                    IconButton(onClick = { viewModel.advanceDay() }) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next Day")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // AI Coach Banner Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("AI Stamina Coach Insight", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(aiAdvice, style = MaterialTheme.typography.bodyMedium)
                }
            }

            // Quick Actions
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onNavigateTracker, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("GPS Tracker")
                }
                OutlinedButton(onClick = onNavigateRoutes, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Map, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Routes")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onNavigateCoach, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI Coach")
                }
                OutlinedButton(onClick = onNavigateAnalytics, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Analytics, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Analytics")
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showUpdateDialog = true }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Check Update")
                }
                OutlinedButton(onClick = onNavigateHistory, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.History, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("History")
                }
            }

            // Today's Workouts Section
            Text("Today's Schedule (Day $currentDay)", style = MaterialTheme.typography.titleLarge)

            morningWorkout?.let { workout ->
                WorkoutCard(workout = workout, onUpdate = { completed, diff, notes ->
                    viewModel.updateWorkoutResult(workout.id, workout.plannedDistanceKm, workout.durationMinutes, completed, diff, notes)
                })
            }

            eveningWorkout?.let { workout ->
                WorkoutCard(workout = workout, onUpdate = { completed, diff, notes ->
                    viewModel.updateWorkoutResult(workout.id, workout.plannedDistanceKm, workout.durationMinutes, completed, diff, notes)
                })
            }
        }
    }
}

@Composable
fun WorkoutCard(workout: com.example.data.WorkoutEntity, onUpdate: (Boolean, Int, String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var completed by remember { mutableStateOf(workout.isCompleted) }
    var difficulty by remember { mutableStateOf(workout.perceivedDifficulty) }
    var notes by remember { mutableStateOf(workout.notes) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = if (workout.isCompleted) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${workout.sessionType} Session", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(if (workout.isCompleted) "Completed" else "Scheduled", color = if (workout.isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error)
            }
            Text("Route: ${workout.routeName}", style = MaterialTheme.typography.titleMedium)
            Text("Distance: ${workout.plannedDistanceKm} km | Duration: ${workout.durationMinutes} mins", style = MaterialTheme.typography.bodyMedium)
            Text("Plan: ${workout.notes}", style = MaterialTheme.typography.bodySmall)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) "Hide Log" else "Log Results")
                }
            }

            if (expanded) {
                HorizontalDivider()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = completed, onCheckedChange = { completed = it })
                    Text("Mark as Completed")
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Workout Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        onUpdate(completed, difficulty, notes)
                        expanded = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Results")
                }
            }
        }
    }
}
