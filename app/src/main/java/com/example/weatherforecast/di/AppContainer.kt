package com.example.weatherforecast.di

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.weatherforecast.BuildConfig
import com.example.weatherforecast.data.local.SavedCityPreferencesDataSource
import com.example.weatherforecast.data.remote.api.GeocodingApiService
import com.example.weatherforecast.data.remote.api.WeatherApiService
import com.example.weatherforecast.data.repository.DefaultForecastRepository
import com.example.weatherforecast.data.repository.DefaultSavedCityRepository
import com.example.weatherforecast.domain.repository.ForecastRepository
import com.example.weatherforecast.domain.repository.SavedCityRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

interface AppContainer {
    val geocodingApiService: GeocodingApiService
    val weatherApiService: WeatherApiService
    val forecastRepository: ForecastRepository
    val savedCityRepository: SavedCityRepository
}

class DefaultAppContainer(
    context: Context,
) : AppContainer {

    private val networkJson = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val weatherHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val geocodingHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor { chain ->
            val request = chain.request()
                .newBuilder()
                .addHeader("X-Api-Key", BuildConfig.API_NINJAS_KEY)
                .build()
            chain.proceed(request)
        }
        .build()

    private val converterFactory = networkJson.asConverterFactory("application/json".toMediaType())

    private val savedCityPreferencesDataSource = SavedCityPreferencesDataSource(
        context = context.applicationContext,
    )

    override val geocodingApiService: GeocodingApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.api-ninjas.com/" )
            .client(geocodingHttpClient)
            .addConverterFactory(converterFactory)
            .build()
            .create(GeocodingApiService::class.java)
    }

    override val weatherApiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.OPEN_METEO_BASE_URL)
            .client(weatherHttpClient)
            .addConverterFactory(converterFactory)
            .build()
            .create(WeatherApiService::class.java)
    }

    override val forecastRepository: ForecastRepository by lazy {
        DefaultForecastRepository(
            geocodingApiService = geocodingApiService,
            weatherApiService = weatherApiService,
        )
    }

    override val savedCityRepository: SavedCityRepository by lazy {
        DefaultSavedCityRepository(
            dataSource = savedCityPreferencesDataSource,
        )
    }
}

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer is not provided")
}
