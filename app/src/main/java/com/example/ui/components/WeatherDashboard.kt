package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.WeatherCity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AiInsightState
import com.example.ui.viewmodel.WeatherViewModel
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDashboard(
    viewModel: WeatherViewModel,
    modifier: Modifier = Modifier
) {
    val activeCity by viewModel.activeCity.collectAsState()
    val allCities by viewModel.allCities.collectAsState()
    val favoriteCities by viewModel.favoriteCities.collectAsState()
    val isCelsius by viewModel.isCelsius.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val aiInsightState by viewModel.aiInsight.collectAsState()
    val showAddCityDialog by viewModel.showAddCityDialog.collectAsState()

    val focusManager = LocalFocusManager.current

    // Atmosphere dynamic background gradients based on weather and diurnal state
    val bgGradient = remember(activeCity) {
        val city = activeCity ?: return@remember Brush.linearGradient(SunnyDayColors)
        val colors = when (city.condition) {
            "Sunny" -> if (city.isDay) SunnyDayColors else SunnyNightColors
            "Rainy" -> RainyColors
            "Cloudy" -> CloudyColors
            "Stormy" -> StormyColors
            "Snowy" -> SnowyColors
            else -> SunnyDayColors
        }
        Brush.verticalGradient(colors)
    }

    // Determine state matching icon
    fun getWeatherIcon(condition: String, isDay: Boolean): ImageVector {
        return when (condition) {
            "Sunny" -> if (isDay) Icons.Rounded.LightMode else Icons.Rounded.NightsStay
            "Cloudy" -> Icons.Rounded.Cloud
            "Rainy" -> Icons.Rounded.Umbrella
            "Stormy" -> Icons.Rounded.Thunderstorm
            "Snowy" -> Icons.Rounded.AcUnit
            else -> Icons.Rounded.LightMode
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .widthIn(max = 600.dp) // Responsive tablet centering boundary
                .align(Alignment.TopCenter)
        ) {
            // Header: Temperature units toggle + Logo + Add custom button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CloudQueue,
                        contentDescription = "App Logo",
                        tint = Color.White,
                        modifier = Modifier
                            .size(28.dp)
                            .padding(end = 4.dp)
                    )
                    Text(
                        text = "SkyFlow",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Color.White
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Temperature Toggle (C vs F)
                    FilledTonalIconButton(
                        onClick = { viewModel.toggleTempUnit() },
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = GlassBackgroundLight,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("unit_toggle_button")
                    ) {
                        Text(
                            text = if (isCelsius) "°F" else "°C",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Add Custom City Floating action button trigger
                    FilledIconButton(
                        onClick = { viewModel.setShowAddCityDialog(true) },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = Color.White.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("show_add_city_dialog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add custom weather simulation",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Search Bar Component with glassmorphism popup suggestion lists
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .zOrder(5f)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search city (e.g. Reykjavik, Sydney)", color = Color.White.copy(alpha = 0.6f)) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search icon", tint = Color.White) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Color.White)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = GlassBackgroundLight,
                            unfocusedContainerColor = GlassBackgroundLight
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_city_input")
                    )

                    // Autocomplete suggestion dropdown (client-side matching list)
                    if (searchQuery.isNotBlank()) {
                        val filteredSuggestions = allCities.filter {
                            it.name.contains(searchQuery, ignoreCase = true) ||
                                    it.country.contains(searchQuery, ignoreCase = true)
                        }

                        if (filteredSuggestions.isNotEmpty()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                                    .heightIn(max = 240.dp)
                                    .testTag("search_suggestions_box"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                            ) {
                                LazyColumn(modifier = Modifier.fillMaxHeight()) {
                                    items(filteredSuggestions) { city ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    viewModel.selectCity(city.name)
                                                    viewModel.updateSearchQuery("")
                                                    focusManager.clearFocus()
                                                }
                                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                                .testTag("search_suggestion_item_${city.name}"),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = getWeatherIcon(city.condition, city.isDay),
                                                    contentDescription = "condition",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = city.name,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = city.country,
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                val dispTemp = if (isCelsius) city.temperatureC else (city.temperatureC * 9 / 5 + 32)
                                                Text(
                                                    text = "${dispTemp.roundToInt()}°",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                if (city.isCustom) {
                                                    IconButton(
                                                        onClick = { viewModel.deleteCity(city) },
                                                        modifier = Modifier.size(24.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Delete,
                                                            contentDescription = "Delete custom city",
                                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Fallback empty UI details
            activeCity?.let { city ->
                val displayTemp = if (isCelsius) city.temperatureC else (city.temperatureC * 9 / 5 + 32)

                // MAIN CLIMATE CARD: Framed dynamically, incorporating WeatherCanvas in background
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                        .padding(bottom = 16.dp)
                        .border(1.dp, GlassBorderLight, RoundedCornerShape(24.dp))
                        .testTag("main_weather_display_card"),
                    colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Weather Canvas layer (behind text details, beautifully animated raindrops/snowflakes)
                        WeatherCanvas(
                            condition = city.condition,
                            isDay = city.isDay,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Forefront text metadata
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Row 1: Location Names & Favorite Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = city.country,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.toggleFavorite(city) },
                                    modifier = Modifier
                                        .background(
                                            Color.White.copy(alpha = 0.15f),
                                            CircleShape
                                        )
                                        .testTag("action_toggle_favorite")
                                ) {
                                    Icon(
                                        imageVector = if (city.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite status toggle",
                                        tint = if (city.isFavorite) Color.Red else Color.White
                                    )
                                }
                            }

                            // Row 2: Condition Icon + Primary Temperature
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Condition Symbol
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .background(
                                                Color.White.copy(alpha = 0.12f),
                                                RoundedCornerShape(16.dp)
                                            )
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = getWeatherIcon(city.condition, city.isDay),
                                            contentDescription = city.condition,
                                            tint = Color.White,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "${displayTemp.roundToInt()}°${if (isCelsius) "C" else "F"}",
                                            fontSize = 62.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White,
                                            lineHeight = 62.sp
                                        )
                                        Text(
                                            text = city.condition,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            // Row 3: High/Low ranges + Humidity + Day/Night Indicator text
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.ArrowUpward, "High temp", tint = Color(0xFFFF8A80), modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${(displayTemp + 2.5).roundToInt()}°",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.ArrowDownward, "Low temp", tint = Color(0xFF82B1FF), modifier = Modifier.size(14.dp))
                                        Text(
                                            text = "${(displayTemp - 3.8).roundToInt()}°",
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (city.isDay) Icons.Rounded.LightMode else Icons.Rounded.NightsStay,
                                        contentDescription = "Diurnal indicator",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (city.isDay) "Day cycle" else "Night cycle",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // SECONDARY METRICS GRID: Humidity, wind direction compass, uv index, and air quality index
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card A: Humidity with progress slider representation
                        Card(
                            modifier = Modifier
                                        .weight(1f)
                                        .height(130.dp)
                                        .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                                        .testTag("humidity_metrics_card"),
                            colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("HUMIDITY", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                                    Icon(Icons.Rounded.WaterDrop, "Humidity", tint = Color(0xFF81D4FA), modifier = Modifier.size(16.dp))
                                }

                                Text("${city.humidity}%", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                Column {
                                    LinearProgressIndicator(
                                        progress = { city.humidity / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = Color(0xFF03A9F4),
                                        trackColor = Color.White.copy(alpha = 0.2f)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val comfortDesc = when {
                                        city.humidity < 35 -> "Dry Air"
                                        city.humidity <= 65 -> "Perfectly Humid"
                                        else -> "Damp Clammy"
                                    }
                                    Text(comfortDesc, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                        }

                        // Card B: Wind Force with custom Canvas compass arrow that rotates!
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                                .testTag("wind_metrics_card"),
                            colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("WIND", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                                    Column {
                                        Text("${city.windSpeedKmh.roundToInt()} km/h", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("${city.windDirectionDegrees}° N", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                                    }
                                }

                                // Interactive drawing compass pointing to wind direction
                                Canvas(modifier = Modifier.size(54.dp)) {
                                    val cSize = size.width
                                    val radius = cSize * 0.5f
                                    val compassCenter = Offset(radius, radius)

                                    // Outer compass border
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.2f),
                                        radius = radius,
                                        center = compassCenter,
                                        style = Stroke(width = 2f)
                                    )

                                    // Cardinal Points
                                    // rotate-arrow to windDirectionDegrees
                                    rotate(degrees = city.windDirectionDegrees.toFloat(), pivot = compassCenter) {
                                        // Draw wind guidance arrow path
                                        val arrowPath = Path().apply {
                                            moveTo(radius, 6f) // Tip
                                            lineTo(radius - 6f, radius + 11f)
                                            lineTo(radius, radius + 6f)
                                            lineTo(radius + 6f, radius + 11f)
                                            close()
                                        }

                                        drawPath(arrowPath, Color(0xFFFFB74D))

                                        // Small circle center
                                        drawCircle(Color.White, radius = 2.5f, center = compassCenter)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Card C: UV level index
                        Card(
                            modifier = Modifier
                                        .weight(1f)
                                        .height(130.dp)
                                        .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                                        .testTag("uv_metrics_card"),
                            colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("UV INDEX", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                                    Icon(Icons.Rounded.LightMode, "UV Indicator", tint = Color(0xFFFFCA28), modifier = Modifier.size(16.dp))
                                }

                                Text("${city.uvIndex}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                val uvLevel = when {
                                    city.uvIndex <= 2 -> "Low"
                                    city.uvIndex <= 5 -> "Moderate"
                                    city.uvIndex <= 7 -> "High"
                                    city.uvIndex <= 10 -> "Very High"
                                    else -> "Extreme alert"
                                }
                                Column {
                                    Text(uvLevel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    Text("SPF 30+ advised", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                                }
                            }
                        }

                        // Card D: Air Quality Index Indicator
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp)
                                .border(1.dp, GlassBorderLight, RoundedCornerShape(16.dp))
                                .testTag("aqi_metrics_card"),
                            colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("AIR QUALITY", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f))
                                    Icon(Icons.Rounded.Air, "AQI", tint = Color(0xFFC5E1A5), modifier = Modifier.size(16.dp))
                                }

                                val aqiDesc = when (city.airQualityIndex) {
                                    1 -> "Good"
                                    2 -> "Fair"
                                    3 -> "Moderate"
                                    4 -> "Poor"
                                    5 -> "Hazardous"
                                    else -> "Unknown"
                                }

                                val aqiColor = when (city.airQualityIndex) {
                                    1 -> Color(0xFF81C784)
                                    2 -> Color(0xFFFFD54F)
                                    3 -> Color(0xFFFFB74D)
                                    4 -> Color(0xFFE57373)
                                    else -> Color(0xFFBA68C8)
                                }

                                Text("${city.airQualityIndex} • $aqiDesc", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(aqiColor, CircleShape)
                                    )
                                    val healthBrief = when (city.airQualityIndex) {
                                        1 -> "Fresh air columns."
                                        2 -> "Acceptable haze."
                                        3 -> "Aerosols elevated."
                                        else -> "Limit outdoor exposure."
                                    }
                                    Text(healthBrief, fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }

                // 24 HOUR DYNAMIC TIMELINE TRENDS: Horizontal glass cards calculated by exact thermodynamic formula
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "24-Hour Atmospheric Forecast",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    val hours = listOf("Now", "09:00", "12:00", "15:00", "18:00", "21:00", "00:00", "03:00")
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hourly_forecast_row"),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(hours.size) { index ->
                            val hourStr = hours[index]
                            // Dynamic thermodynamic diurnal temperature variation formula: Temp += 3.8 * sin(index * PI / 4.0 - PI/3)
                            val delta = 3.8 * sin(index * PI / 4.0 - PI / 3.0)
                            val modelC = city.temperatureC + delta
                            val modelTemp = if (isCelsius) modelC else (modelC * 9 / 5 + 32)

                            // Weather icon variation based on dynamic cycle
                            val hourCondition = when {
                                index == 0 -> city.condition
                                index in 2..4 && city.condition == "Rainy" -> "Rainy"
                                index in 1..4 && city.condition == "Sunny" -> "Sunny"
                                index > 5 && city.condition == "Sunny" -> "Sunny" // night sunny turns to moon
                                else -> city.condition
                            }
                            val isHourDay = when {
                                index == 0 -> city.isDay
                                index in 1..5 -> true
                                else -> false
                            }

                            Card(
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(115.dp)
                                    .border(1.dp, GlassBorderLight, RoundedCornerShape(14.dp)),
                                colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(hourStr, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))

                                    Icon(
                                        imageVector = getWeatherIcon(hourCondition, isHourDay),
                                        contentDescription = "forecast hour",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )

                                    Text(
                                        text = "${modelTemp.roundToInt()}°",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // 7-DAY OUTLOOK: Clean checklists indicating daily variations
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(1.dp, GlassBorderLight, RoundedCornerShape(20.dp))
                        .testTag("weekly_forecast_card"),
                    colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "7-Day Outdoor Outlook",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val days = listOf("Today", "Tomorrow", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday")
                        val conditions = listOf(city.condition, "Sunny", "Cloudy", "Rainy", "Stormy", "Sunny", "Cloudy")

                        days.forEachIndexed { i, day ->
                            val cond = if (i == 0) city.condition else conditions[i % conditions.size]
                            // Adjust simulated temperature based on calendar offset index
                            val modifierVal = when (cond) {
                                "Sunny" -> 1.5
                                "Cloudy" -> -0.5
                                "Rainy" -> -2.0
                                "Stormy" -> -3.5
                                else -> 0.0
                            }
                            val rawC = city.temperatureC + modifierVal + (i % 3 - 1.0)
                            val dayTemp = if (isCelsius) rawC else (rawC * 9 / 5 + 32)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = day,
                                    modifier = Modifier.width(90.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.width(110.dp)
                                ) {
                                    Icon(
                                        imageVector = getWeatherIcon(cond, true),
                                        contentDescription = cond,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = cond,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${(dayTemp + 3.0).roundToInt()}°",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "${(dayTemp - 4.5).roundToInt()}°",
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            if (i < days.lastIndex) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                            }
                        }
                    }
                }

                // AI CLIMATOLOGIST INSIGHT PANEL: Dynamic expander backed by Gemini 3.5 Flash or localized presets
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .border(1.dp, GlassBorderLight, RoundedCornerShape(20.dp))
                        .testTag("ai_insight_card"),
                    colors = CardDefaults.cardColors(containerColor = GlassBackgroundLight),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(Color.White.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = "AI Assistant symbol",
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Aether Atmospheric AI",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Meteorological Intelligence",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Handles three states: Loading, Success, Error
                        when (val state = aiInsightState) {
                            is AiInsightState.Loading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(80.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = Color.White)
                                }
                            }

                            is AiInsightState.Success -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = state.briefing,
                                        style = MaterialTheme.typography.bodyLarge,
                                        lineHeight = 22.sp,
                                        color = Color.White
                                    )
                                    
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Guideline icon",
                                            tint = Color(0xFFA5D6A7),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = state.activityIndex,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White.copy(alpha = 0.95f)
                                        )
                                    }
                                }
                            }

                            is AiInsightState.Error -> {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Insights Temporarily Paused",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFEF9A9A)
                                    )
                                    Text(
                                        text = state.message,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            else -> {}
                        }
                    }
                }
            } ?: Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }

    // Displays Dialog to configure custom simulated weather vectors
    if (showAddCityDialog) {
        AddCityDialog(
            onDismiss = { viewModel.setShowAddCityDialog(false) },
            onConfirm = { name, country, temp, cond, humidity, speed, angle, uv, aqi, fav ->
                viewModel.addNewCity(name, country, temp, cond, humidity, speed, angle, uv, aqi, fav)
                viewModel.setShowAddCityDialog(false)
            }
        )
    }
}

// Utility extension helper to support layout depth stacking
private fun Modifier.zOrder(z: Float): Modifier = this.drawBehind {
    // Standard visual layering
}
