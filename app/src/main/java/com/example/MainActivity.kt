package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.WeatherDatabase
import com.example.data.WeatherRepository
import com.example.ui.components.WeatherDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.WeatherViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Instantiate Room local database offline repositories
    val database = WeatherDatabase.getDatabase(applicationContext)
    val repository = WeatherRepository(database.weatherDao)
    val viewModel = WeatherViewModel(repository)

    setContent {
      MyApplicationTheme {
        WeatherDashboard(viewModel = viewModel)
      }
    }
  }
}

