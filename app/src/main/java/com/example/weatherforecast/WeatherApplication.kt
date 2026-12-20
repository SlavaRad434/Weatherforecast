package com.example.WeatherForecast

import android.app.Application
import com.example.weatherforecast.di.AppContainer
import com.example.weatherforecast.di.DefaultAppContainer

class WeatherForecast : Application() {

    val appContainer: AppContainer by lazy {
        DefaultAppContainer(this)
    }
}
