package com.example.weatherforecast.ui.screen.addcity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.repository.ForecastRepository
import com.example.weatherforecast.domain.repository.SavedCityRepository
import com.example.weatherforecast.domain.result.AppResult
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class AddCityViewModel(
    private val forecastRepository: ForecastRepository,
    private val savedCityRepository: SavedCityRepository,
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")

    private val _uiState = MutableStateFlow(AddCityUiState())
    val uiState: StateFlow<AddCityUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(400)
                .distinctUntilChanged()
                .filter { it.length >= MIN_QUERY_LENGTH }
                .collect(::searchCities)
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQueryFlow.value = query
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                results = if (query.length < MIN_QUERY_LENGTH) emptyList() else state.results,
                isSearching = query.length >= MIN_QUERY_LENGTH,
                messageResId = null,
            )
        }
    }

    fun addCity(cityIndex: Int, onComplete: () -> Unit) {
        val city = _uiState.value.results.getOrNull(cityIndex) ?: return
        viewModelScope.launch {
            val added = savedCityRepository.addCity(city)
            _uiState.update { state ->
                state.copy(
                    messageResId = if (added) {
                        R.string.city_added_message
                    } else {
                        R.string.city_already_exists_message
                    },
                )
            }
            if (added) {
                onComplete()
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(messageResId = null) }
    }

    private suspend fun searchCities(query: String) {
        _uiState.update { it.copy(isSearching = true, messageResId = null) }
        when (val result = forecastRepository.searchCities(query)) {
            is AppResult.Success -> {
                _uiState.update {
                    it.copy(
                        results = result.value,
                        isSearching = false,
                    )
                }
            }

            is AppResult.Error -> {
                _uiState.update {
                    it.copy(
                        results = emptyList(),
                        isSearching = false,
                        messageResId = R.string.city_search_failed_message,
                    )
                }
            }
        }
    }

    companion object {
        private const val MIN_QUERY_LENGTH = 2

        fun factory(
            forecastRepository: ForecastRepository,
            savedCityRepository: SavedCityRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AddCityViewModel::class.java))
                return AddCityViewModel(
                    forecastRepository = forecastRepository,
                    savedCityRepository = savedCityRepository,
                ) as T
            }
        }
    }
}
