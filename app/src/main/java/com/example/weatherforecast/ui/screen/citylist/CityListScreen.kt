package com.example.weatherforecast.ui.screen.citylist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.weatherforecast.R
import com.example.weatherforecast.domain.model.City
import com.example.weatherforecast.domain.model.CityForecast
import com.example.weatherforecast.ui.format.toDisplayDate
import com.example.weatherforecast.ui.format.weatherCodeDescriptionRes
import com.example.weatherforecast.ui.theme.WeatherDimens
import com.example.weatherforecast.ui.theme.WeatherCardSurface
import com.example.weatherforecast.ui.theme.WeatherCardSurfaceMuted
import com.example.weatherforecast.ui.theme.WeatherErrorContainer
import com.example.weatherforecast.ui.theme.WeatherErrorContent
import com.example.weatherforecast.ui.theme.WeatherInfoSurface
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityListScreen(
    viewModel: CityListViewModel,
    onAddCity: () -> Unit,
    onOpenCity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.city_list_title)) },
                actions = {
                    TextButton(onClick = viewModel::refresh) {
                        Text(text = stringResource(R.string.refresh_action))
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.cities.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.cities.isEmpty() -> {
                EmptyCityList(
                    paddingValues = innerPadding,
                    onAddCity = onAddCity,
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = WeatherDimens.spacing16),
                    contentPadding = PaddingValues(vertical = WeatherDimens.spacing16),
                    verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing12),
                ) {
                    item {
                        uiState.errorMessageResId?.let { messageResId ->
                            ErrorBanner(message = stringResource(messageResId))
                        }
                    }
                    items(
                        items = uiState.cities,
                        key = { city -> city.queryKey },
                    ) { city ->
                        CityForecastCard(
                            city = city,
                            forecast = uiState.forecasts[city.queryKey],
                            onOpenCity = { onOpenCity(city.queryKey) },
                            onDelete = { viewModel.removeCity(city.queryKey) },
                        )
                    }
                    item {
                        Button(
                            onClick = onAddCity,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(WeatherDimens.corner18),
                        ) {
                            Text(text = stringResource(R.string.add_city_action))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCityList(
    paddingValues: PaddingValues,
    onAddCity: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(WeatherDimens.spacing24),
        contentAlignment = Alignment.Center,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = WeatherCardSurfaceMuted),
            shape = RoundedCornerShape(WeatherDimens.corner28),
        ) {
            Column(
                modifier = Modifier.padding(WeatherDimens.spacing24),
                verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing12),
            ) {
                Text(
                    text = stringResource(R.string.empty_state_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.city_list_empty_message),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = onAddCity,
                    shape = RoundedCornerShape(WeatherDimens.corner18),
                ) {
                    Text(text = stringResource(R.string.add_first_city_action))
                }
            }
        }
    }
}

@Composable
private fun CityForecastCard(
    city: City,
    forecast: CityForecast?,
    onOpenCity: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.clickable(onClick = onOpenCity),
        shape = RoundedCornerShape(WeatherDimens.corner24),
        colors = CardDefaults.cardColors(containerColor = WeatherCardSurface),
    ) {
        Column(
            modifier = Modifier.padding(WeatherDimens.spacing18),
            verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing12),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = city.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = city.country,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onDelete) {
                    Text(text = stringResource(R.string.remove_city_action))
                }
            }

            if (forecast == null) {
                Text(
                    text = stringResource(R.string.city_card_loading),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "${forecast.current.temperature.roundToInt()}${forecast.units.temperature}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = stringResource(weatherCodeDescriptionRes(forecast.current.weatherCode)),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        color = WeatherInfoSurface,
                        shape = RoundedCornerShape(WeatherDimens.corner18),
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = WeatherDimens.spacing12,
                                vertical = WeatherDimens.spacing8,
                            ),
                        ) {
                            Text(text = stringResource(R.string.metric_humidity))
                            Text(text = "${forecast.current.relativeHumidity}${forecast.units.relativeHumidity}")
                        }
                    }
                }

                forecast.daily.firstOrNull()?.let { today ->
                    Spacer(modifier = Modifier.height(WeatherDimens.spacing2))
                    Column(verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing2)) {
                        Text(
                            text = today.date.toDisplayDate(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(
                                R.string.temperature_range,
                                today.maxTemperature.roundToInt().toString(),
                                today.minTemperature.roundToInt().toString(),
                                forecast.units.temperature,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String) {
    Surface(
        color = WeatherErrorContainer,
        contentColor = WeatherErrorContent,
        shape = RoundedCornerShape(WeatherDimens.corner18),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(
                horizontal = WeatherDimens.spacing16,
                vertical = WeatherDimens.spacing14,
            ),
        )
    }
}
