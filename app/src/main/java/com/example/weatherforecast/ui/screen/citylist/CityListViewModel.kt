package com.example.weatherforecast.ui.screen.citylist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast
import com.example.weatherforecast.domain.repository.ForecastRepository
import com.example.weatherforecast.domain.repository.SavedCityRepository
import com.example.weatherforecast.domain.result.AppResult
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

class CityListViewModel(
    private val savedCityRepository: SavedCityRepository,
    private val forecastRepository: ForecastRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CityListUiState())
    val uiState: StateFlow<CityListUiState> = _uiState.asStateFlow()

    init {
        observeSavedCities()
    }

    fun refresh() {
        loadForecasts(_uiState.value.cities)
    }

    fun removeCity(queryKey: String) {
        viewModelScope.launch {
            savedCityRepository.removeCity(queryKey)
        }
    }

    private fun observeSavedCities() {
        viewModelScope.launch {
            savedCityRepository.savedCities.collectLatest { cities ->
                _uiState.update { state ->
                    state.copy(
                        cities = cities,
                        isLoading = true,
                        errorMessageResId = null,
                    )
                }
                loadForecasts(cities)
            }
        }
    }

    private fun loadForecasts(cities: List<City>) {
        viewModelScope.launch {
            if (cities.isEmpty()) {
                _uiState.update {
                    it.copy(
                        forecasts = emptyMap(),
                        isLoading = false,
                        errorMessageResId = null,
                    )
                }
                return@launch
            }

            var firstErrorResId: Int? = null
            val forecasts = linkedMapOf<String, CityForecast>()

            supervisorScope {
                val tasks = cities.map { city ->
                    async { city.queryKey to forecastRepository.getForecast(city) }
                }

                tasks.forEach { task ->
                    val (queryKey, result) = task.await()
                    when (result) {
                        is AppResult.Success -> forecasts[queryKey] = result.value
                        is AppResult.Error -> if (firstErrorResId == null) {
                            firstErrorResId = R.string.city_list_refresh_failed_message
                        }
                    }
                }
            }

            _uiState.update { state ->
                state.copy(
                    forecasts = forecasts,
                    isLoading = false,
                    errorMessageResId = firstErrorResId,
                )
            }
        }
    }

    companion object {
        fun factory(
            savedCityRepository: SavedCityRepository,
            forecastRepository: ForecastRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CityListViewModel::class.java))
                return CityListViewModel(
                    savedCityRepository = savedCityRepository,
                    forecastRepository = forecastRepository,
                ) as T
            }
        }
    }
}
