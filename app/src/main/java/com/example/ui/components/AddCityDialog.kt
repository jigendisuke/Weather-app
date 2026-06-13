package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun AddCityDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        country: String,
        temp: Double,
        condition: String,
        humidity: Int,
        windSpeed: Double,
        windAngle: Int,
        uv: Int,
        aqi: Int,
        isFav: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var tempStr by remember { mutableStateOf("20") }
    var condition by remember { mutableStateOf("Sunny") }
    var humidityStr by remember { mutableStateOf("60") }
    var windSpeedStr by remember { mutableStateOf("12") }
    var windAngleStr by remember { mutableStateOf("180") }
    var uvStr by remember { mutableStateOf("5") }
    var aqiStr by remember { mutableStateOf("2") }
    var isFavorite by remember { mutableStateOf(false) }

    val conditions = listOf("Sunny", "Cloudy", "Rainy", "Stormy", "Snowy")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("add_city_dialog_card"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add Custom Location",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("City Name") },
                    modifier = Modifier.fillMaxWidth().testTag("dialog_city_name_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = tempStr,
                        onValueChange = { tempStr = it },
                        label = { Text("Temp (°C)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = humidityStr,
                        onValueChange = { humidityStr = it },
                        label = { Text("Humidity (%)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                // Condition selection dropdown simulation using a Row of modern Chip elements
                Column {
                    Text(
                        text = "Atmospheric Condition",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        conditions.forEach { cond ->
                            val selected = cond == condition
                            FilterChip(
                                selected = selected,
                                onClick = { condition = cond },
                                label = { Text(cond) },
                                modifier = Modifier.testTag("condition_chip_$cond")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = windSpeedStr,
                        onValueChange = { windSpeedStr = it },
                        label = { Text("Wind (km/h)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = windAngleStr,
                        onValueChange = { windAngleStr = it },
                        label = { Text("Wind Angle (0-359°)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uvStr,
                        onValueChange = { uvStr = it },
                        label = { Text("UV Index (0-11)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = aqiStr,
                        onValueChange = { aqiStr = it },
                        label = { Text("AQI (1-5)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Add to Favorites")
                    Switch(
                        checked = isFavorite,
                        onCheckedChange = { isFavorite = it },
                        modifier = Modifier.testTag("dialog_fav_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onConfirm(
                                    name,
                                    country.ifBlank { "Custom" },
                                    tempStr.toDoubleOrNull() ?: 20.0,
                                    condition,
                                    humidityStr.toIntOrNull() ?: 60,
                                    windSpeedStr.toDoubleOrNull() ?: 12.0,
                                    windAngleStr.toIntOrNull() ?: 180,
                                    uvStr.toIntOrNull() ?: 5,
                                    aqiStr.toIntOrNull() ?: 2,
                                    isFavorite
                                )
                            }
                        },
                        modifier = Modifier.testTag("dialog_submit_button")
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}
