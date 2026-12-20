package com.example.weatherforecast.data.repository

import com.example.weatherforecast.data.mapper.toDomain
import com.example.weatherforecast.data.remote.api.GeocodingApiService
import com.example.weatherforecast.data.remote.api.WeatherApiService
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast
import com.example.weatherforecast.domain.repository.ForecastRepository
import com.example.weatherforecast.domain.result.AppError
import com.example.weatherforecast.domain.result.AppResult
import java.io.IOException
import retrofit2.HttpException

class DefaultForecastRepository(
    private val geocodingApiService: GeocodingApiService,
    private val weatherApiService: WeatherApiService,
) : ForecastRepository {

    override suspend fun searchCities(query: String): AppResult<List<City>> {
        val normalizedQuery = query.trim()
        if (normalizedQuery.isEmpty()) {
            return AppResult.Error(AppError.EmptyQuery)
        }

        return runRequest {
            val cities = geocodingApiService.searchCities(name = normalizedQuery)
                .map { it.toDomain(queryKey = normalizedQuery) }
                .distinctBy { city ->
                    listOf(
                        city.name.lowercase(),
                        city.country.lowercase(),
                        city.latitude.toString(),
                        city.longitude.toString(),
                    )
                }

            AppResult.Success(cities)
        }
    }

    override suspend fun getForecast(city: City): AppResult<CityForecast> = runRequest {
        val response = weatherApiService.getForecast(
            latitude = city.latitude,
            longitude = city.longitude,
        )

        val forecast = response.toDomain(city)
        if (forecast.daily.isEmpty() || forecast.hourly.isEmpty()) {
            AppResult.Error(AppError.InvalidRemoteData)
        } else {
            AppResult.Success(forecast)
        }
    }

    override suspend fun getForecastForCity(query: String): AppResult<CityForecast> {
        return when (val citySearchResult = searchCities(query)) {
            is AppResult.Error -> citySearchResult
            is AppResult.Success -> {
                val city = citySearchResult.value.firstOrNull()
                    ?: return AppResult.Error(AppError.CityNotFound)

                getForecast(city)
            }
        }
    }

    private suspend fun <T> runRequest(block: suspend () -> AppResult<T>): AppResult<T> {
        return try {
            block()
        } catch (exception: IOException) {
            AppResult.Error(AppError.Network(exception.message))
        } catch (exception: HttpException) {
            AppResult.Error(AppError.Network(exception.message()))
        } catch (exception: IllegalStateException) {
            AppResult.Error(AppError.InvalidRemoteData)
        } catch (exception: Exception) {
            AppResult.Error(AppError.Unknown(exception))
        }
    }
}
