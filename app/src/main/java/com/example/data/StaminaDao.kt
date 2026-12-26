package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StaminaDao {
    @Query("SELECT * FROM workouts ORDER BY dayNumber ASC, sessionType DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE dayNumber = :dayNum")
    suspend fun getWorkoutsForDay(dayNum: Int): List<WorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkouts(workouts: List<WorkoutEntity>)

    @Query("UPDATE workouts SET actualDistanceKm = :distance, durationMinutes = :duration, isCompleted = :completed, perceivedDifficulty = :difficulty, notes = :notes WHERE id = :id")
    suspend fun updateWorkoutResult(id: Long, distance: Double, duration: Int, completed: Boolean, difficulty: Int, notes: String)

    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getUserProfileSync(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET currentDay = :day WHERE id = 1")
    suspend fun updateCurrentDay(day: Int)

    @Query("SELECT * FROM gpx_routes ORDER BY id DESC")
    fun getAllGpxRoutes(): Flow<List<GpxRouteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGpxRoute(route: GpxRouteEntity): Long
}
