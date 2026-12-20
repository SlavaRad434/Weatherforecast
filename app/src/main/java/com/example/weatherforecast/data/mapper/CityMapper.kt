package com.example.weatherforecast.data.mapper

import com.example.weatherforecast.data.remote.dto.GeocodingResultDto
import com.example.weatherforecast.domain.model.City

fun GeocodingResultDto.toDomain(queryKey: String): City = City(
    name = name.trim(),
    displayName = name.trim(),
    queryKey = queryKey,
    country = country.trim(),
    latitude = latitude,
    longitude = longitude,
)
