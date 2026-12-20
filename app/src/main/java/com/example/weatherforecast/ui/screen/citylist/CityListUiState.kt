package com.example.weatherforecast.ui.screen.citylist

import androidx.annotation.StringRes
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast

data class CityListUiState(
    val cities: List<City> = emptyList(),
    val forecasts: Map<String, CityForecast> = emptyMap(),
    val isLoading: Boolean = true,
    @param:StringRes val errorMessageResId: Int? = null,
)
