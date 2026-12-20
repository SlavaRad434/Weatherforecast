package com.example.weatherforecast.ui.screen.addcity

import androidx.annotation.StringRes
import com.example.weatherforecast.domain.model.City

data class AddCityUiState(
    val searchQuery: String = "",
    val results: List<City> = emptyList(),
    val isSearching: Boolean = false,
    @param:StringRes val messageResId: Int? = null,
)
