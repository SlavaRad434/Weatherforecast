package com.example.weatherforecast.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class City(
    val name: String,
    val displayName: String,
    val queryKey: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
)
