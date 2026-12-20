package com.example.weatherforecast

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import com.example.WeatherForecast.WeatherForecast
import com.example.weatherforecast.di.LocalAppContainer
import com.example.weatherforecast.ui.app.WeatherApp
import com.example.weatherforecast.ui.theme.WeatherApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as WeatherForecast).appContainer

        enableEdgeToEdge()
        setContent {
            WeatherApplicationTheme {
                CompositionLocalProvider(LocalAppContainer provides appContainer) {
                    WeatherApp()
                }
            }
        }
    }
}
