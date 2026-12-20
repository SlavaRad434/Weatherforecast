package com.example.weatherforecast.ui.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.weatherforecast.ui.navigation.WeatherNavGraph

@Composable
fun WeatherApp() {
    WeatherNavGraph(
        modifier = Modifier.fillMaxSize(),
    )
}
