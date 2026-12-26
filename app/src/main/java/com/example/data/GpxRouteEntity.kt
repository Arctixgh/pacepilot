package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "gpx_routes")
data class GpxRouteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routeName: String,
    val date: String,
    val distanceKm: Double,
    val durationSeconds: Long,
    val waypointsJson: String, // JSON list of lat,lng points
    val gpxXmlContent: String
)
