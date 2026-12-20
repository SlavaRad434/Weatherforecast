package com.example.weatherforecast.domain.model

data class CityForecast(
    val city: City,
    val timezone: String,
    val timezoneAbbreviation: String,
    val current: CurrentWeather,
    val daily: List<DailyWeather>,
    val hourly: List<HourlyWeather>,
    val units: ForecastUnits,
)

data class CurrentWeather(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val windSpeed: Double,
    val relativeHumidity: Int,
    val isDay: Boolean,
)

data class DailyWeather(
    val date: String,
    val weatherCode: Int,
    val maxTemperature: Double,
    val minTemperature: Double,
    val precipitationProbability: Int,
    val maxWindSpeed: Double,
    val sunrise: String,
    val sunset: String,
)

data class HourlyWeather(
    val time: String,
    val temperature: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val windSpeed: Double,
)

data class ForecastUnits(
    val temperature: String,
    val windSpeed: String,
    val precipitationProbability: String,
    val relativeHumidity: String,
)
