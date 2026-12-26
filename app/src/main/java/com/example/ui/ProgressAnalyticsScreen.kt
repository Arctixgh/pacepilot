package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viewmodel.StaminaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressAnalyticsScreen(viewModel: StaminaViewModel, onBack: () -> Unit) {
    val workouts by viewModel.workouts.collectAsState()
    val completedWorkouts = workouts.filter { it.isCompleted }
    val totalDistance = completedWorkouts.sumOf { it.plannedDistanceKm }
    val totalCalories = completedWorkouts.sumOf { it.caloriesEstimate }

    // Calculate streak
    val streak = completedWorkouts.map { it.dayNumber }.distinct().size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics & Milestone Badges") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Active Streak", "$streak Days 🔥", Modifier.weight(1f))
                MetricCard("Total Distance", String.format("%.1f km", totalDistance), Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Est. Calories", "$totalCalories kcal", Modifier.weight(1f))
                MetricCard("Stamina Trend", "Improving 📈", Modifier.weight(1f))
            }

            // Milestone Badges Section
            Text("Endurance Milestone Badges", style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeItem(title = "Starter", unlocked = completedWorkouts.isNotEmpty(), modifier = Modifier.weight(1f))
                BadgeItem(title = "5km Club", unlocked = totalDistance >= 5.0, modifier = Modifier.weight(1f))
                BadgeItem(title = "Streak Master", unlocked = streak >= 3, modifier = Modifier.weight(1f))
                BadgeItem(title = "Loop Pro", unlocked = completedWorkouts.size >= 10, modifier = Modifier.weight(1f))
            }

            Text("21-Day Schedule Overview", style = MaterialTheme.typography.titleLarge)

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(workouts) { workout ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (workout.isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Day ${workout.dayNumber} - ${workout.sessionType}", style = MaterialTheme.typography.titleSmall)
                                Text("Route: ${workout.routeName} (${workout.plannedDistanceKm} km)", style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(if (workout.isCompleted) "Done" else "Pending", color = if (workout.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun BadgeItem(title: String, unlocked: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (unlocked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(if (unlocked) "🏅" else "🔒", style = MaterialTheme.typography.titleLarge)
            Text(title, style = MaterialTheme.typography.labelMedium)
        }
    }
}
