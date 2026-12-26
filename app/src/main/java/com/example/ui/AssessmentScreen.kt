package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viewmodel.StaminaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentScreen(viewModel: StaminaViewModel, onAssessmentComplete: () -> Unit) {
    var jogMinutes by remember { mutableStateOf("3") }
    var targetMinutes by remember { mutableStateOf("20") }
    var walkingPace by remember { mutableStateOf("Moderate") }
    var experience by remember { mutableStateOf("Beginner / Intermediate") }
    var injuries by remember { mutableStateOf("None") }
    var height by remember { mutableStateOf("170") }
    var weight by remember { mutableStateOf("70") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Initial Fitness Assessment") },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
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
            Text(
                "Welcome to PacePilot! Let's assess your fitness level to tailor your 21-day endurance plan.",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = jogMinutes,
                onValueChange = { jogMinutes = it },
                label = { Text("How many minutes can you continuously jog? (e.g. 3)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = targetMinutes,
                onValueChange = { targetMinutes = it },
                label = { Text("Target continuous running duration in 21 days (e.g. 20)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = walkingPace,
                onValueChange = { walkingPace = it },
                label = { Text("Normal walking pace (Slow / Moderate / Brisk)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = experience,
                onValueChange = { experience = it },
                label = { Text("Previous running experience") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = injuries,
                onValueChange = { injuries = it },
                label = { Text("Any current injuries or limitations (e.g. None)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height (cm)") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight (kg)") },
                    modifier = Modifier.weight(1f)
                )
            }

            Button(
                onClick = {
                    viewModel.completeAssessment(
                        continuousJogMinutes = jogMinutes.toIntOrNull() ?: 3,
                        targetStaminaMinutes = targetMinutes.toIntOrNull() ?: 20,
                        walkingPace = walkingPace,
                        experienceLevel = experience,
                        injuries = injuries,
                        heightCm = height.toIntOrNull() ?: 170,
                        weightKg = weight.toIntOrNull() ?: 70
                    )
                    onAssessmentComplete()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Start 21-Day Stamina Journey", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}
