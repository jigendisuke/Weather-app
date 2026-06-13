package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_cities")
data class WeatherCity(
    @PrimaryKey val name: String,
    val country: String,
    val temperatureC: Double,
    val condition: String, // "Sunny", "Rainy", "Cloudy", "Stormy", "Snowy"
    val humidity: Int, // 0-100
    val windSpeedKmh: Double,
    val windDirectionDegrees: Int, // 0-359
    val uvIndex: Int, // 0-11
    val airQualityIndex: Int, // 1-5 (1=Good, 2=Fair, 3=Moderate, 4=Poor, 5=Hazardous)
    val pressureHpa: Int, // e.g. 1013
    val precipitationProbability: Int, // 0-100
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false,
    val isDay: Boolean = true,
    val sunriseTime: String = "06:12 AM",
    val sunsetTime: String = "08:34 PM",
    val addedTimestamp: Long = System.currentTimeMillis()
)
