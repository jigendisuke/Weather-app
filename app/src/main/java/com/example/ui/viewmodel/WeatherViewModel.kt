package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.WeatherCity
import com.example.data.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed interface AiInsightState {
    object Idle : AiInsightState
    object Loading : AiInsightState
    data class Success(val briefing: String, val activityIndex: String) : AiInsightState
    data class Error(val message: String) : AiInsightState
}

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _isCelsius = MutableStateFlow(true)
    val isCelsius: StateFlow<Boolean> = _isCelsius.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeCityName = MutableStateFlow("London")
    val activeCityName: StateFlow<String> = _activeCityName.asStateFlow()

    val allCities: StateFlow<List<WeatherCity>> = repository.allCities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteCities: StateFlow<List<WeatherCity>> = repository.favoriteCities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Derived active city state
    val activeCity: StateFlow<WeatherCity?> = combine(allCities, _activeCityName) { cities, activeName ->
        cities.firstOrNull { it.name.equals(activeName, ignoreCase = true) } ?: cities.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    private val _aiInsight = MutableStateFlow<AiInsightState>(AiInsightState.Idle)
    val aiInsight: StateFlow<AiInsightState> = _aiInsight.asStateFlow()

    private val _showAddCityDialog = MutableStateFlow(false)
    val showAddCityDialog: StateFlow<Boolean> = _showAddCityDialog.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed the database with high-quality presets
            repository.initializeWithDefaults()
            // Make default active city New York or the first seeded one
            _activeCityName.value = "London"
        }

        // Whenever active city changes, automatically fetch AI meteorological insights
        viewModelScope.launch {
            activeCity.collect { city ->
                if (city != null) {
                    fetchAiInsightForCity(city)
                }
            }
        }
    }

    fun selectCity(name: String) {
        _activeCityName.value = name
    }

    fun toggleTempUnit() {
        _isCelsius.value = !_isCelsius.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(city: WeatherCity) {
        viewModelScope.launch {
            repository.toggleFavorite(city)
        }
    }

    fun deleteCity(city: WeatherCity) {
        viewModelScope.launch {
            if (city.name == _activeCityName.value) {
                // If deleting active city, fallback to another city
                val remaining = allCities.value.firstOrNull { it.name != city.name }
                _activeCityName.value = remaining?.name ?: "London"
            }
            repository.deleteCity(city)
        }
    }

    fun setShowAddCityDialog(show: Boolean) {
        _showAddCityDialog.value = show
    }

    fun addNewCity(
        name: String,
        country: String,
        temperatureC: Double,
        condition: String,
        humidity: Int,
        windSpeedKmh: Double,
        windDirectionDegrees: Int,
        uvIndex: Int,
        airQualityIndex: Int,
        isFavorite: Boolean
    ) {
        viewModelScope.launch {
            val newCity = WeatherCity(
                name = name.trim(),
                country = country.trim(),
                temperatureC = temperatureC,
                condition = condition,
                humidity = humidity.coerceIn(0, 100),
                windSpeedKmh = windSpeedKmh,
                windDirectionDegrees = windDirectionDegrees.coerceIn(0, 359),
                uvIndex = uvIndex.coerceIn(0, 11),
                airQualityIndex = airQualityIndex.coerceIn(1, 5),
                pressureHpa = 1013,
                precipitationProbability = when (condition) {
                    "Sunny" -> 5
                    "Cloudy" -> 25
                    "Rainy" -> 90
                    "Stormy" -> 95
                    "Snowy" -> 75
                    else -> 10
                },
                isFavorite = isFavorite,
                isCustom = true,
                isDay = true,
                sunriseTime = "06:00 AM",
                sunsetTime = "08:15 PM"
            )
            repository.insertCity(newCity)
            _activeCityName.value = newCity.name
        }
    }

    // Direct REST API Call to Gemini with 60-second timeouts
    private suspend fun fetchAiInsightForCity(city: WeatherCity) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val isPlaceholder = apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY"

        if (isPlaceholder) {
            // Generate elegant offline insight recommendation client-side
            val offlineBriefing = when (city.condition) {
                "Sunny" -> "The golden skies display absolute stability today. Perfect conditions for outdoor ventures, sporting events, or capturing photographs under optimal illumination."
                "Cloudy" -> "Moderate barometric pressure maintains gentle sky coverage. A peaceful overcast layout offers soft lighting, making it pleasant for walking without heavy sun rays."
                "Rainy" -> "Precipitation zones are fully active. Keep fully protected with water-repellents and consider focusing today's pipeline on indoor creative operations and reading."
                "Stormy" -> "Atmospheric thermal currents are highly unstable, producing electric discharges and high-momentum gusts. Plan safety procedures inside shielded structures."
                "Snowy" -> "Flashed crystal flakes drift with quiet thermal insulation. A stunning frost layout invites thermal clothing and cautious transit over white glazed trails."
                else -> "Favorable pressure systems indicate standard seasonal patterns. Prepare for typical diurnal microclimate fluctuation."
            }

            val offlineIndex = when (city.condition) {
                "Sunny" -> "Outdoor Sport Compatibility: Excellent (95%). UV protection fully advised."
                "Cloudy" -> "Atmospheric Comfort: High (80%). Pleasant run index."
                "Rainy" -> "Transit Risk: Moderate (50%). Umbrella and warm boots recommended."
                "Stormy" -> "Indoor Focus Required. High lightning risk (5%)."
                "Snowy" -> "Thermal Wardrobe Mandated. Slower transit speed (15km/h)."
                else -> "Outdoor index: Balanced (70%)."
            }

            _aiInsight.value = AiInsightState.Success(offlineBriefing, offlineIndex)
            return
        }

        _aiInsight.value = AiInsightState.Loading

        withContext(Dispatchers.IO) {
            try {
                // Client with 30s timeouts
                val client = OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()

                val prompt = """
                    You are a professional meteorological AI assistant. 
                    Generate a premium and precise weather briefing of exactly 2 sentences and an outdoor activity/packing suggestion for ${city.name} (${city.country}). 
                    Current data: Temperature ${city.temperatureC}°C, condition is ${city.condition}, humidity ${city.humidity}%, wind speed ${city.windSpeedKmh} km/h.
                    Format your response strictly as a JSON object with two fields:
                    1. "briefing": short attractive atmospheric briefing about high pressure/low pressure visual beauty.
                    2. "activity_index": suggestions for outfits or outdoor activity compatibility.
                    Do not return any markdown characters or backticks like ```json.
                """.trimIndent()

                // Prepare request body
                val partsArray = JSONArray().put(JSONObject().put("text", prompt))
                val contentsArray = JSONArray().put(JSONObject().put("parts", partsArray))
                
                // Set response format to application/json
                val responseFormatJson = JSONObject().put("type", "OBJECT")
                val responseFormatText = JSONObject()
                    .put("mimeType", "application/json")
                    .put("schema", responseFormatJson)
                val generationConfig = JSONObject().put("responseFormat", responseFormatText)

                val requestBodyJson = JSONObject()
                    .put("contents", contentsArray)
                    .put("generationConfig", generationConfig)

                val requestMediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = requestBodyJson.toString().toRequestBody(requestMediaType)

                // Request using gemini-3.5-flash
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                    .post(requestBody)
                    .build()

                val response = client.newCall(request).execute()
                val responseStr = response.body?.string() ?: ""

                if (response.isSuccessful && responseStr.isNotEmpty()) {
                    val rootJson = JSONObject(responseStr)
                    val candidates = rootJson.getJSONArray("candidates")
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.getJSONObject("content")
                    val parts = content.getJSONArray("parts")
                    val textOutput = parts.getJSONObject(0).getString("text")

                    // Parse textOutput as JSON
                    val insightJson = JSONObject(textOutput.trim())
                    val briefing = insightJson.optString("briefing", "Stabilized meteorological patterns observed.")
                    val activityIndex = insightJson.optString("activity_index", "Comfort conditions: High.")

                    _aiInsight.value = AiInsightState.Success(briefing, activityIndex)
                } else {
                    _aiInsight.value = AiInsightState.Error("API returned error code ${response.code}")
                }
            } catch (e: Exception) {
                Log.e("WeatherViewModel", "Failed to fetch Gemini insights", e)
                _aiInsight.value = AiInsightState.Error(e.localizedMessage ?: "Unknown connection error")
            }
        }
    }
}

class WeatherViewModelFactory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WeatherViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
