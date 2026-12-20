package com.example.weatherforecast.domain.repository

import com.example.weatherforecast.domain.model.City
import kotlinx.coroutines.flow.Flow

interface SavedCityRepository {

    val savedCities: Flow<List<City>>

    suspend fun addCity(city: City): Boolean

    suspend fun removeCity(queryKey: String)

    suspend fun getCity(queryKey: String): City?
}
