package com.example.weatherforecast.domain.repository

import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast
import com.example.weatherforecast.domain.result.AppResult

interface ForecastRepository {

    suspend fun searchCities(query: String): AppResult<List<City>>

    suspend fun getForecast(city: City): AppResult<CityForecast>

    suspend fun getForecastForCity(query: String): AppResult<CityForecast>
}
