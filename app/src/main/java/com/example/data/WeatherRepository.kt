package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull

class WeatherRepository(private val weatherDao: WeatherDao) {

    val allCities: Flow<List<WeatherCity>> = weatherDao.getAllCities()
    val favoriteCities: Flow<List<WeatherCity>> = weatherDao.getFavoriteCities()

    suspend fun initializeWithDefaults() {
        if (weatherDao.getCityCount() == 0) {
            val defaults = listOf(
                WeatherCity(
                    name = "London",
                    country = "United Kingdom",
                    temperatureC = 14.5,
                    condition = "Rainy",
                    humidity = 88,
                    windSpeedKmh = 18.2,
                    windDirectionDegrees = 220,
                    uvIndex = 2,
                    airQualityIndex = 1,
                    pressureHpa = 1008,
                    precipitationProbability = 90,
                    isFavorite = true,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "05:01 AM",
                    sunsetTime = "09:12 PM"
                ),
                WeatherCity(
                    name = "Sydney",
                    country = "Australia",
                    temperatureC = 22.0,
                    condition = "Sunny",
                    humidity = 55,
                    windSpeedKmh = 15.0,
                    windDirectionDegrees = 180,
                    uvIndex = 8,
                    airQualityIndex = 1,
                    pressureHpa = 1018,
                    precipitationProbability = 5,
                    isFavorite = true,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "06:45 AM",
                    sunsetTime = "05:00 PM"
                ),
                WeatherCity(
                    name = "Tokyo",
                    country = "Japan",
                    temperatureC = 21.4,
                    condition = "Cloudy",
                    humidity = 68,
                    windSpeedKmh = 12.5,
                    windDirectionDegrees = 90,
                    uvIndex = 4,
                    airQualityIndex = 2,
                    pressureHpa = 1014,
                    precipitationProbability = 20,
                    isFavorite = true,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "04:25 AM",
                    sunsetTime = "06:55 PM"
                ),
                WeatherCity(
                    name = "Reykjavik",
                    country = "Iceland",
                    temperatureC = -2.5,
                    condition = "Snowy",
                    humidity = 82,
                    windSpeedKmh = 29.4,
                    windDirectionDegrees = 340,
                    uvIndex = 0,
                    airQualityIndex = 1,
                    pressureHpa = 1001,
                    precipitationProbability = 80,
                    isFavorite = false,
                    isCustom = false,
                    isDay = false,
                    sunriseTime = "10:15 AM",
                    sunsetTime = "03:45 PM"
                ),
                WeatherCity(
                    name = "Paris",
                    country = "France",
                    temperatureC = 16.0,
                    condition = "Stormy",
                    humidity = 90,
                    windSpeedKmh = 38.0,
                    windDirectionDegrees = 250,
                    uvIndex = 1,
                    airQualityIndex = 2,
                    pressureHpa = 1004,
                    precipitationProbability = 95,
                    isFavorite = false,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "05:45 AM",
                    sunsetTime = "09:50 PM"
                ),
                WeatherCity(
                    name = "Cairo",
                    country = "Egypt",
                    temperatureC = 36.8,
                    condition = "Sunny",
                    humidity = 28,
                    windSpeedKmh = 10.2,
                    windDirectionDegrees = 45,
                    uvIndex = 11,
                    airQualityIndex = 4,
                    pressureHpa = 1012,
                    precipitationProbability = 0,
                    isFavorite = false,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "04:55 AM",
                    sunsetTime = "06:58 PM"
                ),
                WeatherCity(
                    name = "New York",
                    country = "United States",
                    temperatureC = 26.5,
                    condition = "Sunny",
                    humidity = 60,
                    windSpeedKmh = 11.0,
                    windDirectionDegrees = 200,
                    uvIndex = 7,
                    airQualityIndex = 3,
                    pressureHpa = 1015,
                    precipitationProbability = 10,
                    isFavorite = true,
                    isCustom = false,
                    isDay = true,
                    sunriseTime = "05:24 AM",
                    sunsetTime = "08:30 PM"
                )
            )
            weatherDao.insertCities(defaults)
        }
    }

    suspend fun insertCity(city: WeatherCity) {
        weatherDao.insertCity(city)
    }

    suspend fun updateCity(city: WeatherCity) {
        weatherDao.updateCity(city)
    }

    suspend fun deleteCity(city: WeatherCity) {
        weatherDao.deleteCity(city)
    }

    suspend fun toggleFavorite(city: WeatherCity) {
        weatherDao.updateCity(city.copy(isFavorite = !city.isFavorite))
    }
}
