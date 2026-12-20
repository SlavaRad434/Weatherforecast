package com.example.weatherforecast.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GeocodingResultDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val population: Long? = null,
    val region: String? = null,
    @SerialName("is_capital")
    val isCapital: Boolean? = null,
)
