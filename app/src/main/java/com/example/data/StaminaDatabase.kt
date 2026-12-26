package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WorkoutEntity::class, UserProfileEntity::class, GpxRouteEntity::class], version = 2, exportSchema = false)
abstract class StaminaDatabase : RoomDatabase() {
    abstract fun staminaDao(): StaminaDao

    companion object {
        @Volatile
        private var INSTANCE: StaminaDatabase? = nil()

        private fun nil(): StaminaDatabase? = null

        fun getDatabase(context: Context): StaminaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StaminaDatabase::class.java,
                    "stamina_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.staminaDao())
                    }
                }
            }

            suspend fun populateInitialData(dao: StaminaDao) {
                // Insert initial user profile
                dao.saveUserProfile(UserProfileEntity(id = 1, assessmentCompleted = false, currentDay = 1))

                // Insert 21-day framework initial schedule
                val initialWorkouts = listOf(
                    WorkoutEntity(dayNumber = 1, date = "Day 1", sessionType = "Morning", routeName = "Chanakya College", plannedDistanceKm = 2.65, actualDistanceKm = 0.0, durationMinutes = 35, runningMinutes = 15, walkingMinutes = 20, avgPace = "7:30 min/km", notes = "3 min jog / 2 min walk intervals", perceivedDifficulty = 5, isCompleted = false, caloriesEstimate = 220),
                    WorkoutEntity(dayNumber = 1, date = "Day 1", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Gothapatna easy recovery walk", perceivedDifficulty = 3, isCompleted = false, caloriesEstimate = 140),

                    WorkoutEntity(dayNumber = 2, date = "Day 2", sessionType = "Morning", routeName = "IIIT Bhubaneswar", plannedDistanceKm = 2.91, actualDistanceKm = 0.0, durationMinutes = 40, runningMinutes = 18, walkingMinutes = 22, avgPace = "7:15 min/km", notes = "3 min jog / 2 min walk", perceivedDifficulty = 5, isCompleted = false, caloriesEstimate = 250),
                    WorkoutEntity(dayNumber = 2, date = "Day 2", sessionType = "Evening", routeName = "Gurukul College", plannedDistanceKm = 1.82, actualDistanceKm = 0.0, durationMinutes = 20, runningMinutes = 0, walkingMinutes = 20, avgPace = "10:00 min/km", notes = "Gurukul comfortable walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 110),

                    WorkoutEntity(dayNumber = 3, date = "Day 3", sessionType = "Morning", routeName = "Pattanik Hardware", plannedDistanceKm = 3.40, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 20, walkingMinutes = 25, avgPace = "7:00 min/km", notes = "3 min jog / 2 min walk", perceivedDifficulty = 6, isCompleted = false, caloriesEstimate = 300),
                    WorkoutEntity(dayNumber = 3, date = "Day 3", sessionType = "Evening", routeName = "Government School", plannedDistanceKm = 2.29, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "9:30 min/km", notes = "Brisk walking session", perceivedDifficulty = 4, isCompleted = false, caloriesEstimate = 170),

                    WorkoutEntity(dayNumber = 4, date = "Day 4", sessionType = "Morning", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "10:00 min/km", notes = "Recovery walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 150),
                    WorkoutEntity(dayNumber = 4, date = "Day 4", sessionType = "Evening", routeName = "Home / Rest", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 15, runningMinutes = 0, walkingMinutes = 15, avgPace = "N/A", notes = "Rest and stretching", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 50),

                    WorkoutEntity(dayNumber = 5, date = "Day 5", sessionType = "Morning", routeName = "Nuagan Main Square", plannedDistanceKm = 4.78, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 20, walkingMinutes = 25, avgPace = "7:30 min/km", notes = "3 min jog / 2 min walk", perceivedDifficulty = 6, isCompleted = false, caloriesEstimate = 350),
                    WorkoutEntity(dayNumber = 5, date = "Day 5", sessionType = "Evening", routeName = "Gurukul College", plannedDistanceKm = 1.82, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Gurukul easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 130),

                    WorkoutEntity(dayNumber = 6, date = "Day 6", sessionType = "Morning", routeName = "Chanakya College", plannedDistanceKm = 2.65, actualDistanceKm = 0.0, durationMinutes = 40, runningMinutes = 22, walkingMinutes = 18, avgPace = "7:00 min/km", notes = "4 min jog / 2 min walk", perceivedDifficulty = 6, isCompleted = false, caloriesEstimate = 280),
                    WorkoutEntity(dayNumber = 6, date = "Day 6", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 140),

                    WorkoutEntity(dayNumber = 7, date = "Day 7", sessionType = "Morning", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest and recovery", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),
                    WorkoutEntity(dayNumber = 7, date = "Day 7", sessionType = "Evening", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest and recovery", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),

                    WorkoutEntity(dayNumber = 8, date = "Day 8", sessionType = "Morning", routeName = "IIIT Bhubaneswar", plannedDistanceKm = 2.91, actualDistanceKm = 0.0, durationMinutes = 40, runningMinutes = 22, walkingMinutes = 18, avgPace = "7:00 min/km", notes = "4 min jog / 2 min walk", perceivedDifficulty = 6, isCompleted = false, caloriesEstimate = 270),
                    WorkoutEntity(dayNumber = 8, date = "Day 8", sessionType = "Evening", routeName = "Government School", plannedDistanceKm = 2.29, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "9:30 min/km", notes = "Brisk walk", perceivedDifficulty = 3, isCompleted = false, caloriesEstimate = 170),

                    WorkoutEntity(dayNumber = 9, date = "Day 9", sessionType = "Morning", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "10:00 min/km", notes = "Recovery walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 150),
                    WorkoutEntity(dayNumber = 9, date = "Day 9", sessionType = "Evening", routeName = "Gurukul College", plannedDistanceKm = 1.82, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Gurukul easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 130),

                    WorkoutEntity(dayNumber = 10, date = "Day 10", sessionType = "Morning", routeName = "Pattanik Hardware", plannedDistanceKm = 3.40, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 25, walkingMinutes = 20, avgPace = "6:45 min/km", notes = "5 min jog / 2 min walk", perceivedDifficulty = 7, isCompleted = false, caloriesEstimate = 320),
                    WorkoutEntity(dayNumber = 10, date = "Day 10", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 140),

                    WorkoutEntity(dayNumber = 11, date = "Day 11", sessionType = "Morning", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),
                    WorkoutEntity(dayNumber = 11, date = "Day 11", sessionType = "Evening", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),

                    WorkoutEntity(dayNumber = 12, date = "Day 12", sessionType = "Morning", routeName = "Nuagan Main Square", plannedDistanceKm = 4.78, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 28, walkingMinutes = 17, avgPace = "6:30 min/km", notes = "4 min jog / 1 min walk", perceivedDifficulty = 7, isCompleted = false, caloriesEstimate = 360),
                    WorkoutEntity(dayNumber = 12, date = "Day 12", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Recovery walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 140),

                    WorkoutEntity(dayNumber = 13, date = "Day 13", sessionType = "Morning", routeName = "IIIT Bhubaneswar", plannedDistanceKm = 2.91, actualDistanceKm = 0.0, durationMinutes = 40, runningMinutes = 28, walkingMinutes = 12, avgPace = "6:30 min/km", notes = "5 min jog / 2 min walk", perceivedDifficulty = 7, isCompleted = false, caloriesEstimate = 290),
                    WorkoutEntity(dayNumber = 13, date = "Day 13", sessionType = "Evening", routeName = "Government School", plannedDistanceKm = 2.29, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "9:30 min/km", notes = "Comfortable walk", perceivedDifficulty = 3, isCompleted = false, caloriesEstimate = 170),

                    WorkoutEntity(dayNumber = 14, date = "Day 14", sessionType = "Morning", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),
                    WorkoutEntity(dayNumber = 14, date = "Day 14", sessionType = "Evening", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),

                    WorkoutEntity(dayNumber = 15, date = "Day 15", sessionType = "Morning", routeName = "Pattanik Hardware", plannedDistanceKm = 3.40, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 33, walkingMinutes = 12, avgPace = "6:15 min/km", notes = "6 min jog / 2 min walk", perceivedDifficulty = 7, isCompleted = false, caloriesEstimate = 340),
                    WorkoutEntity(dayNumber = 15, date = "Day 15", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 140),

                    WorkoutEntity(dayNumber = 16, date = "Day 16", sessionType = "Morning", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "10:00 min/km", notes = "Recovery walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 150),
                    WorkoutEntity(dayNumber = 16, date = "Day 16", sessionType = "Evening", routeName = "Gurukul College", plannedDistanceKm = 1.82, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Comfortable walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 130),

                    WorkoutEntity(dayNumber = 17, date = "Day 17", sessionType = "Morning", routeName = "Nuagan Main Square", plannedDistanceKm = 4.78, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 35, walkingMinutes = 10, avgPace = "6:00 min/km", notes = "5 min jog / 1 min walk", perceivedDifficulty = 8, isCompleted = false, caloriesEstimate = 380),
                    WorkoutEntity(dayNumber = 17, date = "Day 17", sessionType = "Evening", routeName = "Rest / Stretch", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 15, runningMinutes = 0, walkingMinutes = 15, avgPace = "N/A", notes = "Rest and light stretching", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 40),

                    WorkoutEntity(dayNumber = 18, date = "Day 18", sessionType = "Morning", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),
                    WorkoutEntity(dayNumber = 18, date = "Day 18", sessionType = "Evening", routeName = "Rest Day", plannedDistanceKm = 0.0, actualDistanceKm = 0.0, durationMinutes = 0, runningMinutes = 0, walkingMinutes = 0, avgPace = "N/A", notes = "Full rest", perceivedDifficulty = 1, isCompleted = false, caloriesEstimate = 0),

                    WorkoutEntity(dayNumber = 19, date = "Day 19", sessionType = "Morning", routeName = "Roti Square", plannedDistanceKm = 4.84, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 30, walkingMinutes = 15, avgPace = "6:30 min/km", notes = "4 min jog / 2 min walk", perceivedDifficulty = 7, isCompleted = false, caloriesEstimate = 370),
                    WorkoutEntity(dayNumber = 19, date = "Day 19", sessionType = "Evening", routeName = "Gurukul College", plannedDistanceKm = 1.82, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Easy walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 130),

                    WorkoutEntity(dayNumber = 20, date = "Day 20", sessionType = "Morning", routeName = "IIIT Bhubaneswar", plannedDistanceKm = 2.91, actualDistanceKm = 0.0, durationMinutes = 40, runningMinutes = 32, walkingMinutes = 8, avgPace = "6:00 min/km", notes = "6 min jog / 2 min walk", perceivedDifficulty = 8, isCompleted = false, caloriesEstimate = 310),
                    WorkoutEntity(dayNumber = 20, date = "Day 20", sessionType = "Evening", routeName = "Chanakya College", plannedDistanceKm = 2.65, actualDistanceKm = 0.0, durationMinutes = 30, runningMinutes = 0, walkingMinutes = 30, avgPace = "9:00 min/km", notes = "Brisk walk", perceivedDifficulty = 4, isCompleted = false, caloriesEstimate = 200),

                    WorkoutEntity(dayNumber = 21, date = "Day 21", sessionType = "Morning", routeName = "IIIT Bhubaneswar", plannedDistanceKm = 2.91, actualDistanceKm = 0.0, durationMinutes = 45, runningMinutes = 40, walkingMinutes = 5, avgPace = "5:45 min/km", notes = "Endurance Test: 15-20 min continuous jog", perceivedDifficulty = 9, isCompleted = false, caloriesEstimate = 350),
                    WorkoutEntity(dayNumber = 21, date = "Day 21", sessionType = "Evening", routeName = "Gothapatna Square", plannedDistanceKm = 2.14, actualDistanceKm = 0.0, durationMinutes = 25, runningMinutes = 0, walkingMinutes = 25, avgPace = "10:00 min/km", notes = "Gentle recovery walk", perceivedDifficulty = 2, isCompleted = false, caloriesEstimate = 140)
                )
                dao.insertWorkouts(initialWorkouts)
            }
        }
    }
}
