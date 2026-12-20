package com.example.weatherforecast.data.remote.api

import com.example.weatherforecast.data.remote.dto.GeocodingResultDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {

    @GET("v1/city")
    suspend fun searchCities(
        @Query("name") name: String,
    ): List<GeocodingResultDto>
}
