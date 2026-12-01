package com.breathewise.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import com.breathewise.app.ui.icons.Air
import com.breathewise.app.ui.icons.Umbrella
import com.breathewise.app.ui.icons.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breathewise.app.data.model.MainUiState
import com.breathewise.app.data.model.WmoWeatherMapper
import com.breathewise.app.ui.components.CachedWarningBanner
import com.breathewise.app.repository.ForecastAnalytics
import com.breathewise.app.repository.TimeFormatting
import com.breathewise.app.ui.components.BreatheCard
import com.breathewise.app.ui.components.ChartPoint
import com.breathewise.app.ui.components.ErrorStateView
import com.breathewise.app.ui.components.HourlyColumnChartCard
import com.breathewise.app.ui.components.HourlyLineChartCard
import com.breathewise.app.ui.components.LoadingStateView
import com.breathewise.app.ui.components.MetricTile
import com.breathewise.app.ui.components.ModelSourceBanner
import com.breathewise.app.ui.components.ResponsiveContentContainer
import com.breathewise.app.ui.components.SectionHeader
import com.breathewise.app.ui.components.formatIntMetric
import com.breathewise.app.ui.components.formatMetric
import com.breathewise.app.ui.components.weatherConditionIcon

@Composable
fun WeatherScreen(
    uiState: MainUiState,
    onRefresh: () -> Unit,
    onOpenLocations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.snapshot
    when {
        uiState.isInitialLoading && snapshot == null -> {
            LoadingStateView(locationName = uiState.selectedLocation.name, modifier = modifier)
        }
        snapshot == null && uiState.errorMessage != null -> {
            ErrorStateView(
                message = uiState.errorMessage,
                isOffline = uiState.isOfflineError,
                onRetry = onRefresh,
                onOpenLocations = onOpenLocations,
                modifier = modifier
            )
        }
        snapshot != null -> {
            val current = snapshot.currentWeather
            val condition = WmoWeatherMapper.describe(current.weatherCode)

            ResponsiveContentContainer(modifier = modifier) { _ ->
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item { com.breathewise.app.ui.components.ScreenIntro("Beyond the window", "A forecast for your day.", "Look ahead before you head out.") }
                    item { com.breathewise.app.ui.components.DataStatusCard(uiState, onRefresh) }

                    if (snapshot.sourceWarnings.isNotEmpty()) {
                        item {
                            BreatheCard {
                                Text("Partial data notice", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                snapshot.sourceWarnings.forEach { warning -> Text(warning, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }


                    // Current Weather Hero
                    item {
                        BreatheCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = formatMetric(current.temperatureC, current.temperatureUnit),
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = condition.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = snapshot.weatherReferenceTime?.let {
                                            "Model slot: ${TimeFormatting.formatDayHourLabel(it)}"
                                        } ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = weatherConditionIcon(condition.kind),
                                    contentDescription = condition.label,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                    }

                    // Key Current Weather Metrics
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricTile(
                                label = "Wind Speed",
                                value = formatMetric(current.windSpeedKmh, current.windSpeedUnit),
                                detail = "10m height",
                                icon = Icons.Outlined.Air,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            MetricTile(
                                label = "Humidity",
                                value = formatIntMetric(current.humidityPercent, current.humidityUnit),
                                detail = "Relative humidity",
                                icon = Icons.Outlined.WaterDrop,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val nextRainProb = snapshot.hourlyWeather.firstOrNull()?.precipitationProbabilityPercent
                        MetricTile(
                            label = "Rain Probability (Forecast Hour)",
                            value = formatIntMetric(nextRainProb, "%"),
                            detail = "Current precipitation: ${formatMetric(current.precipitationMm, current.precipitationUnit)}",
                            icon = Icons.Outlined.Umbrella,
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    val dailySummaries = ForecastAnalytics.summarizeByDay(snapshot.hourlyWeather)
                    if (dailySummaries.isNotEmpty()) {
                        item {
                            BreatheCard {
                                Text("Forecast at a glance", style = MaterialTheme.typography.titleMedium)
                                dailySummaries.forEach { day ->
                                    Text("${day.date}: average ${formatMetric(day.averageTemperatureC, "°C")} " +
                                        "(${day.temperatureSampleCount} reported hours). Rain chance ≥60% in " +
                                        "${day.rainLikelyHours} of ${day.rainSampleCount} reported hours.",
                                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }

                    // Hourly Temperature Chart
                    item {
                        HourlyLineChartCard(
                            title = "Hourly Temperature",
                            subtitle = "24-hour temperature outlook (${current.temperatureUnit})",
                            unit = "°",
                            points = snapshot.hourlyWeather.map {
                                ChartPoint(isoTime = it.isoTime, value = it.temperatureC)
                            },
                            lineColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Hourly Precipitation Probability Chart
                    item {
                        HourlyColumnChartCard(
                            title = "Precipitation Probability",
                            subtitle = "Hourly chance of rain/snow (%)",
                            unit = "%",
                            points = snapshot.hourlyWeather.map {
                                ChartPoint(
                                    isoTime = it.isoTime,
                                    value = it.precipitationProbabilityPercent?.toDouble()
                                )
                            },
                            barColor = MaterialTheme.colorScheme.secondary
                        )
                    }

                    // Hourly Table
                    item {
                        SectionHeader(
                            title = "Hourly Breakdown",
                            subtitle = "Next ${snapshot.hourlyWeather.size.coerceAtMost(12)} forecast intervals"
                        )
                    }

                    items(snapshot.hourlyWeather.take(12)) { hour ->
                        val hourCond = WmoWeatherMapper.describe(hour.weatherCode)
                        BreatheCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1.2f)
                                ) {
                                    Icon(
                                        imageVector = weatherConditionIcon(hourCond.kind),
                                        contentDescription = hourCond.label,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = TimeFormatting.formatDayHourLabel(hour.isoTime),
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = hourCond.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatMetric(hour.temperatureC, current.temperatureUnit),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Rain ${formatIntMetric(hour.precipitationProbabilityPercent, "%")} • Wind ${formatMetric(hour.windSpeedKmh, current.windSpeedUnit, 0)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))
                        ModelSourceBanner()
                    }
                }
            }
        }
    }
}
