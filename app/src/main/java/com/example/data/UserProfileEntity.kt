package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val continuousJogMinutes: Int = 3,
    val targetStaminaMinutes: Int = 20,
    val walkingPace: String = "Moderate",
    val experienceLevel: String = "Beginner/Intermediate",
    val injuries: String = "None",
    val heightCm: Int = 170,
    val weightKg: Int = 70,
    val assessmentCompleted: Boolean = false,
    val currentDay: Int = 1
)
