package com.example.weatherforecast.ui.screen.citydetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.example.weatherforecast.ui.format.toDisplayDate
import com.example.weatherforecast.ui.format.weatherCodeDescriptionRes
import com.example.weatherforecast.ui.theme.WeatherCardSurface
import com.example.weatherforecast.ui.theme.WeatherCardSurfaceMuted
import com.example.weatherforecast.ui.theme.WeatherDimens
import com.example.weatherforecast.ui.theme.WeatherInfoSurface
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDetailsScreen(
    viewModel: CityDetailsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.city_details_title)) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(text = stringResource(R.string.back_action))
                    }
                },
            )
        },
        modifier = modifier,
    ) { innerPadding ->
        when (val state = uiState) {
            CityDetailsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is CityDetailsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = stringResource(state.messageResId))
                        Button(onClick = viewModel::loadWeather) {
                            Text(text = stringResource(R.string.retry_action))
                        }
                    }
                }
            }

            is CityDetailsUiState.Success -> {
                val forecast = state.forecast
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(WeatherDimens.spacing16),
                    verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing12),
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(WeatherDimens.corner24),
                            colors = CardDefaults.cardColors(containerColor = WeatherCardSurface),
                        ) {
                            Column(
                                modifier = Modifier.padding(WeatherDimens.spacing20),
                                verticalArrangement = Arrangement.spacedBy(WeatherDimens.spacing10),
                            ) {
                                Text(
                                    text = state.city.displayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = state.city.country,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "${forecast.current.temperature.roundToInt()}${forecast.units.temperature}",
                                    style = MaterialTheme.typography.displayLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stringResource(weatherCodeDescriptionRes(forecast.current.weatherCode)),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(WeatherDimens.spacing8),
                                ) {
                                    MetricChip(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.metric_humidity),
                                        value = "${forecast.current.relativeHumidity}${forecast.units.relativeHumidity}",
                                    )
                                    MetricChip(
                                        modifier = Modifier.weight(1f),
                                        label = stringResource(R.string.metric_wind),
                                        value = "${forecast.current.windSpeed.roundToInt()} ${forecast.units.windSpeed}",
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = stringResource(R.string.daily_forecast_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    items(forecast.daily) { day ->
                        Card(
                            shape = RoundedCornerShape(WeatherDimens.corner20),
                            colors = CardDefaults.cardColors(containerColor = WeatherCardSurfaceMuted),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(WeatherDimens.spacing16),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = day.date.toDisplayDate(),
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = stringResource(weatherCodeDescriptionRes(day.weatherCode)),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = "${day.maxTemperature.roundToInt()} / ${day.minTemperature.roundToInt()} ${forecast.units.temperature}",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(WeatherDimens.corner18),
        color = WeatherInfoSurface,
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = WeatherDimens.spacing12,
                vertical = WeatherDimens.spacing10,
            ),
        ) {
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
