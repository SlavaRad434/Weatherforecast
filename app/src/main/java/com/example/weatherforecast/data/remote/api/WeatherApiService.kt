package com.example.weatherforecast.data.remote.api

import com.example.weatherforecast.data.remote.dto.WeatherForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
    ): WeatherForecastResponseDto

    companion object {
        const val CURRENT_FIELDS =
            "temperature_2m,weather_code,wind_speed_10m,relative_humidity_2m,is_day"
        const val HOURLY_FIELDS =
            "temperature_2m,weather_code,precipitation_probability,wind_speed_10m"
        const val DAILY_FIELDS =
            "weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,sunrise,sunset"
    }
}
