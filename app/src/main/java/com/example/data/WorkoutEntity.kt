package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val dayNumber: Int,
    val sessionType: String, // "Morning" or "Evening"
    val routeName: String,
    val plannedDistanceKm: Double,
    val actualDistanceKm: Double,
    val durationMinutes: Int,
    val runningMinutes: Int,
    val walkingMinutes: Int,
    val avgPace: String,
    val notes: String,
    val perceivedDifficulty: Int, // 1 to 10
    val isCompleted: Boolean,
    val caloriesEstimate: Int
)
