package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class RouteItem(val name: String, val loopKm: Double, val totalWithHomeKm: Double, val estMinutes: Int, val description: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutePlannerScreen(onBack: () -> Unit) {
    val routes = listOf(
        RouteItem("Gurukul College", 0.396, 1.82, 20, "Short comfortable walk/jog loop near My Square."),
        RouteItem("Gothapatna Square", 0.716, 2.14, 25, "Standard light warm-up route."),
        RouteItem("Government School", 0.860, 2.29, 30, "Brisk walking & jogging route."),
        RouteItem("Chanakya College", 1.225, 2.65, 35, "Moderate endurance loop with 3-4 min jog intervals."),
        RouteItem("IIIT Bhubaneswar", 1.486, 2.91, 40, "Great campus-adjacent endurance loop."),
        RouteItem("Pattanik Hardware", 1.975, 3.40, 45, "Challenging intermediate distance route."),
        RouteItem("Nuagan Main Square", 3.350, 4.78, 45, "Long distance progression loop (keep pace steady)."),
        RouteItem("Roti Square", 3.410, 4.84, 45, "Advanced endurance route for later in the 21-day plan.")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Route Planner (Bhubaneswar)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "All routes start from House -> My Square (714m) -> Loop -> My Square -> House. K7 is excluded per preferences.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(routes) { route ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(route.name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text("Total: ${route.totalWithHomeKm} km", style = MaterialTheme.typography.titleSmall)
                        }
                        Text("Loop: ${route.loopKm} km | Est. Time: ~${route.estMinutes} mins", style = MaterialTheme.typography.bodyMedium)
                        Text(route.description, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
