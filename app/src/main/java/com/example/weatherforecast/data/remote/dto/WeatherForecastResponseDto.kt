package com.example.weatherforecast.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherForecastResponseDto(
    @SerialName("latitude")
    val latitude: Double,
    @SerialName("longitude")
    val longitude: Double,
    @SerialName("timezone")
    val timezone: String,
    @SerialName("timezone_abbreviation")
    val timezoneAbbreviation: String,
    @SerialName("utc_offset_seconds")
    val utcOffsetSeconds: Int,
    @SerialName("current")
    val current: CurrentWeatherDto,
    @SerialName("current_units")
    val currentUnits: CurrentWeatherUnitsDto,
    @SerialName("hourly")
    val hourly: HourlyForecastDto,
    @SerialName("hourly_units")
    val hourlyUnits: HourlyForecastUnitsDto,
    @SerialName("daily")
    val daily: DailyForecastDto,
    @SerialName("daily_units")
    val dailyUnits: DailyForecastUnitsDto,
)

@Serializable
data class CurrentWeatherDto(
    @SerialName("time")
    val time: String,
    @SerialName("temperature_2m")
    val temperature: Double,
    @SerialName("weather_code")
    val weatherCode: Int,
    @SerialName("wind_speed_10m")
    val windSpeed: Double,
    @SerialName("relative_humidity_2m")
    val relativeHumidity: Int,
    @SerialName("is_day")
    val isDay: Int,
)

@Serializable
data class CurrentWeatherUnitsDto(
    @SerialName("time")
    val time: String,
    @SerialName("temperature_2m")
    val temperature: String,
    @SerialName("weather_code")
    val weatherCode: String,
    @SerialName("wind_speed_10m")
    val windSpeed: String,
    @SerialName("relative_humidity_2m")
    val relativeHumidity: String,
    @SerialName("is_day")
    val isDay: String,
)

@Serializable
data class HourlyForecastDto(
    @SerialName("time")
    val time: List<String>,
    @SerialName("temperature_2m")
    val temperature: List<Double>,
    @SerialName("weather_code")
    val weatherCode: List<Int>,
    @SerialName("precipitation_probability")
    val precipitationProbability: List<Int>,
    @SerialName("wind_speed_10m")
    val windSpeed: List<Double>,
)

@Serializable
data class HourlyForecastUnitsDto(
    @SerialName("time")
    val time: String,
    @SerialName("temperature_2m")
    val temperature: String,
    @SerialName("weather_code")
    val weatherCode: String,
    @SerialName("precipitation_probability")
    val precipitationProbability: String,
    @SerialName("wind_speed_10m")
    val windSpeed: String,
)

@Serializable
data class DailyForecastDto(
    @SerialName("time")
    val time: List<String>,
    @SerialName("weather_code")
    val weatherCode: List<Int>,
    @SerialName("temperature_2m_max")
    val temperatureMax: List<Double>,
    @SerialName("temperature_2m_min")
    val temperatureMin: List<Double>,
    @SerialName("precipitation_probability_max")
    val precipitationProbabilityMax: List<Int>,
    @SerialName("wind_speed_10m_max")
    val windSpeedMax: List<Double>,
    @SerialName("sunrise")
    val sunrise: List<String>,
    @SerialName("sunset")
    val sunset: List<String>,
)

@Serializable
data class DailyForecastUnitsDto(
    @SerialName("time")
    val time: String,
    @SerialName("weather_code")
    val weatherCode: String,
    @SerialName("temperature_2m_max")
    val temperatureMax: String,
    @SerialName("temperature_2m_min")
    val temperatureMin: String,
    @SerialName("precipitation_probability_max")
    val precipitationProbabilityMax: String,
    @SerialName("wind_speed_10m_max")
    val windSpeedMax: String,
    @SerialName("sunrise")
    val sunrise: String,
    @SerialName("sunset")
    val sunset: String,
)
