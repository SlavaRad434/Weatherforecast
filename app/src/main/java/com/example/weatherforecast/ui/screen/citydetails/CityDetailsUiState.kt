package com.example.weatherforecast.ui.screen.citydetails

import androidx.annotation.StringRes
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast

sealed interface CityDetailsUiState {
    data object Loading : CityDetailsUiState

    data class Success(
        val city: City,
        val forecast: CityForecast,
    ) : CityDetailsUiState

    data class Error(
        @param:StringRes val messageResId: Int,
    ) : CityDetailsUiState
}
