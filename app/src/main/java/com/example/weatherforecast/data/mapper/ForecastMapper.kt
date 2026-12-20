package com.example.weatherforecast.data.mapper

import com.example.weatherforecast.data.remote.dto.DailyForecastDto
import com.example.weatherforecast.data.remote.dto.HourlyForecastDto
import com.example.weatherforecast.data.remote.dto.WeatherForecastResponseDto
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast
import com.example.weatherforecast.domain.model.CurrentWeather
import com.example.weatherforecast.domain.model.DailyWeather
import com.example.weatherforecast.domain.model.ForecastUnits
import com.example.weatherforecast.domain.model.HourlyWeather
import com.example.weatherforecast.ui.format.toDisplayUnit

fun WeatherForecastResponseDto.toDomain(city: City): CityForecast = CityForecast(
    city = city,
    timezone = timezone,
    timezoneAbbreviation = timezoneAbbreviation,
    current = CurrentWeather(
        time = current.time,
        temperature = current.temperature,
        weatherCode = current.weatherCode,
        windSpeed = current.windSpeed,
        relativeHumidity = current.relativeHumidity,
        isDay = current.isDay == 1,
    ),
    daily = daily.toDailyWeather(),
    hourly = hourly.toHourlyWeather(),
    units = ForecastUnits(
        temperature = currentUnits.temperature,
        windSpeed = currentUnits.windSpeed.toDisplayUnit(),
        precipitationProbability = hourlyUnits.precipitationProbability,
        relativeHumidity = currentUnits.relativeHumidity,
    ),
)

private fun DailyForecastDto.toDailyWeather(): List<DailyWeather> {
    val count = listOf(
        time.size,
        weatherCode.size,
        temperatureMax.size,
        temperatureMin.size,
        precipitationProbabilityMax.size,
        windSpeedMax.size,
        sunrise.size,
        sunset.size,
    ).minOrNull() ?: 0

    return List(count) { index ->
        DailyWeather(
            date = time[index],
            weatherCode = weatherCode[index],
            maxTemperature = temperatureMax[index],
            minTemperature = temperatureMin[index],
            precipitationProbability = precipitationProbabilityMax[index],
            maxWindSpeed = windSpeedMax[index],
            sunrise = sunrise[index],
            sunset = sunset[index],
        )
    }
}

private fun HourlyForecastDto.toHourlyWeather(): List<HourlyWeather> {
    val count = listOf(
        time.size,
        temperature.size,
        weatherCode.size,
        precipitationProbability.size,
        windSpeed.size,
    ).minOrNull() ?: 0

    return List(count) { index ->
        HourlyWeather(
            time = time[index],
            temperature = temperature[index],
            weatherCode = weatherCode[index],
            precipitationProbability = precipitationProbability[index],
            windSpeed = windSpeed[index],
        )
    }
}
