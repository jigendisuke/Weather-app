package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_cities ORDER BY name ASC")
    fun getAllCities(): Flow<List<WeatherCity>>

    @Query("SELECT * FROM weather_cities WHERE isFavorite = 1 ORDER BY name ASC")
    fun getFavoriteCities(): Flow<List<WeatherCity>>

    @Query("SELECT * FROM weather_cities WHERE name = :name LIMIT 1")
    suspend fun getCityByName(name: String): WeatherCity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(city: WeatherCity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCities(cities: List<WeatherCity>)

    @Update
    suspend fun updateCity(city: WeatherCity)

    @Delete
    suspend fun deleteCity(city: WeatherCity)

    @Query("SELECT COUNT(*) FROM weather_cities")
    suspend fun getCityCount(): Int
}
