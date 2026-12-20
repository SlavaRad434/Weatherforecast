package com.example.weatherforecast.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.weatherforecast.domain.model.City
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private const val DATASTORE_NAME = "saved_cities"
private val Context.dataStore by preferencesDataStore(name = DATASTORE_NAME)

class SavedCityPreferencesDataSource(
    private val context: Context,
) {

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    val savedCities: Flow<List<City>> = context.dataStore.data.map { preferences ->
        preferences[SAVED_CITIES_KEY]
            ?.let(::decodeCities)
            .orEmpty()
    }

    suspend fun updateCities(transform: (List<City>) -> List<City>) {
        context.dataStore.edit { preferences ->
            val currentCities = preferences[SAVED_CITIES_KEY]
                ?.let(::decodeCities)
                .orEmpty()
            preferences[SAVED_CITIES_KEY] = json.encodeToString(transform(currentCities))
        }
    }

    private fun decodeCities(rawValue: String): List<City> {
        return runCatching {
            json.decodeFromString<List<City>>(rawValue)
        }.getOrDefault(emptyList())
    }

    private companion object {
        val SAVED_CITIES_KEY = stringPreferencesKey("saved_cities_json")
    }
}
