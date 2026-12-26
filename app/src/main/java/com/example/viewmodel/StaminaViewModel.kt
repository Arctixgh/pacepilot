package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiCoachRepository
import com.example.data.StaminaDatabase
import com.example.data.UserProfileEntity
import com.example.data.WorkoutEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StaminaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = StaminaDatabase.getDatabase(application).staminaDao()
    private val aiRepository = AiCoachRepository()

    val workouts: StateFlow<List<WorkoutEntity>> = dao.getAllWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfileEntity?> = dao.getUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun completeAssessment(
        continuousJogMinutes: Int,
        targetStaminaMinutes: Int,
        walkingPace: String,
        experienceLevel: String,
        injuries: String,
        heightCm: Int,
        weightKg: Int
    ) {
        viewModelScope.launch {
            dao.saveUserProfile(
                UserProfileEntity(
                    id = 1,
                    continuousJogMinutes = continuousJogMinutes,
                    targetStaminaMinutes = targetStaminaMinutes,
                    walkingPace = walkingPace,
                    experienceLevel = experienceLevel,
                    injuries = injuries,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    assessmentCompleted = true,
                    currentDay = 1
                )
            )
        }
    }

    fun updateWorkoutResult(id: Long, distance: Double, duration: Int, completed: Boolean, difficulty: Int, notes: String) {
        viewModelScope.launch {
            dao.updateWorkoutResult(id, distance, duration, completed, difficulty, notes)
        }
    }

    suspend fun fetchAiCoachAdvice(prompt: String): String {
        return aiRepository.getCoachingAdvice(prompt)
    }

    fun advanceDay() {
        viewModelScope.launch {
            userProfile.value?.let { profile ->
                val nextDay = if (profile.currentDay < 21) profile.currentDay + 1 else 21
                dao.updateCurrentDay(nextDay)
            }
        }
    }
}
