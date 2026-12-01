package com.breathewise.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import com.breathewise.app.ui.icons.BlurOn
import com.breathewise.app.ui.icons.Grain
import com.breathewise.app.ui.icons.Science
import com.breathewise.app.ui.icons.Speed
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.breathewise.app.data.model.AqiClassifier
import com.breathewise.app.data.model.MainUiState
import com.breathewise.app.ui.components.CachedWarningBanner
import com.breathewise.app.repository.TimeFormatting
import com.breathewise.app.ui.components.BreatheCard
import com.breathewise.app.ui.components.ChartPoint
import com.breathewise.app.ui.components.ErrorStateView
import com.breathewise.app.ui.components.HourlyLineChartCard
import com.breathewise.app.ui.components.LoadingStateView
import com.breathewise.app.ui.components.MetricTile
import com.breathewise.app.ui.components.ModelSourceBanner
import com.breathewise.app.ui.components.ResponsiveContentContainer
import com.breathewise.app.ui.components.SectionHeader
import com.breathewise.app.ui.components.StatusPill
import com.breathewise.app.ui.components.aqiCategoryColor
import com.breathewise.app.ui.components.formatMetric

private enum class PollutantChartOption(val label: String, val unit: String) {
    PM25("PM2.5", " μg/m³"),
    PM10("PM10", " μg/m³"),
    OZONE("Ozone (O₃)", " μg/m³"),
    US_AQI("US AQI", "")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AirQualityScreen(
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
            val aq = snapshot.currentAirQuality
            val usCategory = AqiClassifier.fromUsAqi(aq.usAqi)
            var selectedChart by rememberSaveable { mutableStateOf(PollutantChartOption.PM25) }

            ResponsiveContentContainer(modifier = modifier) { _ ->
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    item { com.breathewise.app.ui.components.ScreenIntro("The air around you", "Know what you breathe.", "Pollutants, explained. Explore the model-estimated air around you.") }
                    item { com.breathewise.app.ui.components.DataStatusCard(uiState, onRefresh) }

                    if (snapshot.sourceWarnings.isNotEmpty()) {
                        item {
                            BreatheCard {
                                Text("Partial data notice", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.error)
                                snapshot.sourceWarnings.forEach { warning -> Text(warning, style = MaterialTheme.typography.bodySmall) }
                            }
                        }
                    }


                    item {
                        BreatheCard {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "US AQI: ${aq.usAqi?.toString() ?: "Unavailable"}",
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                    Text(
                                        text = "European AQI: ${aq.europeanAqi?.toString() ?: "Unavailable"} (${AqiClassifier.europeanLabel(aq.europeanAqi)})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = usCategory.label,
                                    accentColor = aqiCategoryColor(usCategory)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = usCategory.guidance,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Individual pollutant cards
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricTile(
                                label = "PM2.5",
                                value = formatMetric(aq.pm25, aq.pm25Unit),
                                detail = "Fine particulate matter",
                                icon = Icons.Outlined.BlurOn,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                            MetricTile(
                                label = "PM10",
                                value = formatMetric(aq.pm10, aq.pm10Unit),
                                detail = "Coarse particulate matter",
                                icon = Icons.Outlined.Grain,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MetricTile(
                                label = "Ozone (O₃)",
                                value = formatMetric(aq.ozone, aq.ozoneUnit),
                                detail = "Surface-level ozone",
                                icon = Icons.Outlined.Science,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.tertiary
                            )
                            MetricTile(
                                label = "European AQI",
                                value = aq.europeanAqi?.toString() ?: "Unavailable",
                                detail = AqiClassifier.europeanLabel(aq.europeanAqi),
                                icon = Icons.Outlined.Speed,
                                modifier = Modifier.weight(1f),
                                accentColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Interactive Hourly Pollutant Chart
                    item {
                        SectionHeader(
                            title = "24-Hour Pollutant Trend",
                            subtitle = "Select a pollutant or index to inspect hourly forecasts"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PollutantChartOption.entries.forEach { option ->
                                FilterChip(
                                    selected = selectedChart == option,
                                    onClick = { selectedChart = option },
                                    label = { Text(option.label) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        val chartPoints = snapshot.hourlyAirQuality.map { pt ->
                            val value = when (selectedChart) {
                                PollutantChartOption.PM25 -> pt.pm25
                                PollutantChartOption.PM10 -> pt.pm10
                                PollutantChartOption.OZONE -> pt.ozone
                                PollutantChartOption.US_AQI -> pt.usAqi?.toDouble()
                            }
                            ChartPoint(isoTime = pt.isoTime, value = value)
                        }

                        HourlyLineChartCard(
                            title = "${selectedChart.label} Forecast",
                            subtitle = "Next ${chartPoints.size} hours (${snapshot.timezone})",
                            unit = if (selectedChart == PollutantChartOption.US_AQI) "" else " ",
                            points = chartPoints,
                            lineColor = MaterialTheme.colorScheme.primary
                        )
                    }

                    // AQI Explanation Reference
                    item {
                        BreatheCard {
                            Text(
                                text = "Understanding AQI & Pollutants",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            PollutantExplanationRow(
                                name = "US AQI (0–500)",
                                description = "0–50 Good • 51–100 Moderate • 101–150 Sensitive Groups • 151–200 Unhealthy • 201+ Very Unhealthy / Hazardous."
                            )
                            HorizontalDivider(modifier = Modifier.height(14.dp))
                            PollutantExplanationRow(
                                name = "European AQI (EAQI)",
                                description = "0–20 Good • 21–40 Fair • 41–60 Moderate • 61–80 Poor • 81–100 Very Poor • 100+ Extremely Poor."
                            )
                            HorizontalDivider(modifier = Modifier.height(14.dp))
                            PollutantExplanationRow(
                                name = "PM2.5 & PM10",
                                description = "Suspended microscopic particles. PM2.5 (≤ 2.5 μm) penetrates deeper into airways than coarser PM10 (≤ 10 μm)."
                            )
                            HorizontalDivider(modifier = Modifier.height(14.dp))
                            PollutantExplanationRow(
                                name = "Ozone (O₃)",
                                description = "Photochemical gas formed in sunlight from vehicle/industrial emissions; often peaks in afternoon hours."
                            )
                        }
                    }

                    item {
                        ModelSourceBanner()
                    }
                }
            }
        }
    }
}

@Composable
private fun PollutantExplanationRow(
    name: String,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
