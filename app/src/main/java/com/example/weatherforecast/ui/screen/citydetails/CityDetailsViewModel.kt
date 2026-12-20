package com.example.weatherforecast.ui.screen.citydetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.repository.ForecastRepository
import com.example.weatherforecast.domain.repository.SavedCityRepository
import com.example.weatherforecast.domain.result.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CityDetailsViewModel(
    private val queryKey: String,
    private val savedCityRepository: SavedCityRepository,
    private val forecastRepository: ForecastRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CityDetailsUiState>(CityDetailsUiState.Loading)
    val uiState: StateFlow<CityDetailsUiState> = _uiState.asStateFlow()

    init {
        loadWeather()
    }

    fun loadWeather() {
        viewModelScope.launch {
            _uiState.value = CityDetailsUiState.Loading
            val city = savedCityRepository.getCity(queryKey)
            if (city == null) {
                _uiState.value = CityDetailsUiState.Error(R.string.city_not_found_message)
                return@launch
            }

            when (val result = forecastRepository.getForecast(city)) {
                is AppResult.Success -> {
                    _uiState.value = CityDetailsUiState.Success(
                        city = city,
                        forecast = result.value,
                    )
                }

                is AppResult.Error -> {
                    _uiState.value = CityDetailsUiState.Error(R.string.forecast_load_failed_message)
                }
            }
        }
    }

    companion object {
        fun factory(
            queryKey: String,
            savedCityRepository: SavedCityRepository,
            forecastRepository: ForecastRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CityDetailsViewModel::class.java))
                return CityDetailsViewModel(
                    queryKey = queryKey,
                    savedCityRepository = savedCityRepository,
                    forecastRepository = forecastRepository,
                ) as T
            }
        }
    }
}
