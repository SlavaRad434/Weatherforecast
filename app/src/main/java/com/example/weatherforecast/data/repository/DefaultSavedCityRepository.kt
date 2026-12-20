package com.example.weatherforecast.data.repository

import com.example.weatherforecast.data.local.SavedCityPreferencesDataSource
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.repository.SavedCityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class DefaultSavedCityRepository(
    private val dataSource: SavedCityPreferencesDataSource,
) : SavedCityRepository {

    override val savedCities: Flow<List<City>> = dataSource.savedCities

    override suspend fun addCity(city: City): Boolean {
        val currentCities = savedCities.first()
        if (currentCities.any { it.queryKey.equals(city.queryKey, ignoreCase = true) }) {
            return false
        }

        dataSource.updateCities { cities -> cities + city }
        return true
    }

    override suspend fun removeCity(queryKey: String) {
        dataSource.updateCities { cities ->
            cities.filterNot { it.queryKey.equals(queryKey, ignoreCase = true) }
        }
    }

    override suspend fun getCity(queryKey: String): City? {
        return savedCities.first().firstOrNull {
            it.queryKey.equals(queryKey, ignoreCase = true)
        }
    }
}
