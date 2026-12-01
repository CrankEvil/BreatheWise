package com.breathewise.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breathewise.app.data.model.*
import com.breathewise.app.ui.components.*
import com.breathewise.app.ui.icons.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    uiState: MainUiState, onRefresh: () -> Unit, onOpenLocations: () -> Unit,
    onOpenAirQuality: () -> Unit, onOpenWeather: () -> Unit, onOpenAdvisor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snapshot = uiState.snapshot
    when {
        snapshot == null && uiState.errorMessage != null -> ErrorStateView(uiState.errorMessage, uiState.isOfflineError, onRefresh, onOpenLocations, modifier)
        snapshot == null -> LoadingStateView(uiState.selectedLocation.name, modifier)
        else -> {
            val air = snapshot.currentAirQuality
            val weather = snapshot.currentWeather
            val category = AqiClassifier.fromUsAqi(air.usAqi)
            val condition = WmoWeatherMapper.describe(weather.weatherCode)
            ResponsiveContentContainer(modifier) { wide ->
                LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    item { ScreenIntro("A little awareness. A better day.", "Your daily outlook.", "Air, weather and a clearer plan for time outside.") }
                    item { DataStatusCard(uiState, onRefresh) }
                    item {
                        Surface(shape = MaterialTheme.shapes.large, color = Color(0xFF123F36),
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenAirQuality)) {
                            Box {
                                OrbitArtwork(Modifier.align(Alignment.TopEnd).size(180.dp).offset(x = 38.dp, y = (-35).dp), Color(0xFFB8EDC8))
                                Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text("AIR QUALITY · US INDEX", style = MaterialTheme.typography.labelMedium,
                                        letterSpacing = 1.7.sp, color = Color(0xFFBDD8CD))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
                                        itemVerticalAlignment = Alignment.CenterVertically) {
                                        Text(air.usAqi?.toString() ?: "—", fontSize = 72.sp, lineHeight = 80.sp,
                                            fontWeight = FontWeight.Light, letterSpacing = (-3).sp, color = Color.White)
                                        Surface(color = Color.White.copy(alpha = .12f), shape = RoundedCornerShape(50)) {
                                            Text(category.label, color = Color(0xFFD7F5DD), style = MaterialTheme.typography.labelLarge,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                                        }
                                    }
                                    Text(category.guidance, style = MaterialTheme.typography.bodyLarge, color = Color(0xFFE1EDE7))
                                    // Segments explain the scale, never simulate an unprovided reading.
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(AqiCategory.GOOD, AqiCategory.MODERATE, AqiCategory.SENSITIVE, AqiCategory.UNHEALTHY, AqiCategory.VERY_UNHEALTHY, AqiCategory.HAZARDOUS).forEach { level ->
                                            Box(Modifier.weight(1f).height(if (category == level) 7.dp else 4.dp)
                                                .background(aqiCategoryColor(level), RoundedCornerShape(4.dp)))
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text("European AQI ${air.europeanAqi ?: "—"} · ${AqiClassifier.europeanLabel(air.europeanAqi)}",
                                                style = MaterialTheme.typography.bodySmall, color = Color(0xFFBDD8CD))
                                            Text("Explore pollutants & trends", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                        }
                                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, "Open air quality", tint = Color.White)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        SectionHeader("In the air", subtitle = "Model-estimated particle concentrations")
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricTile("PM2.5", formatMetric(air.pm25, air.pm25Unit), "Fine particles", Icons.Outlined.BlurOn, Modifier.weight(1f))
                            MetricTile("PM10", formatMetric(air.pm10, air.pm10Unit), "Coarse particles", Icons.Outlined.Grain, Modifier.weight(1f), MaterialTheme.colorScheme.secondary)
                        }
                    }
                    item {
                        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenWeather)) {
                            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        Text("THE WEATHER", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.5.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Text(formatMetric(weather.temperatureC, weather.temperatureUnit), style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Text(condition.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                    Icon(weatherConditionIcon(condition.kind), null, Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .12f))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
                                    maxItemsInEachRow = if (wide) 3 else 2) {
                                    WeatherFact("Humidity", formatIntMetric(weather.humidityPercent, weather.humidityUnit))
                                    WeatherFact("Wind", formatMetric(weather.windSpeedKmh, weather.windSpeedUnit))
                                    WeatherFact("Rain", formatMetric(weather.precipitationMm, weather.precipitationUnit))
                                }
                                Text("See the hourly forecast →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                    uiState.advisorReport?.let { report -> item {
                        BreatheCard(Modifier.clickable(onClick = onOpenAdvisor)) {
                            Text("MAKE TIME FOR OUTSIDE", style = MaterialTheme.typography.labelMedium, letterSpacing = 1.4.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(12.dp))
                            Text("Your activity outlook", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.height(12.dp))
                            StatusPill(report.overallSuitability.label, suitabilityColor(report.overallSuitability))
                            Spacer(Modifier.height(12.dp))
                            Text(report.headline, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(14.dp))
                            Text(report.bestWindow?.let { "Better hour · ${it.displayRange}" } ?: "No qualifying hour in the available forecast.",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(14.dp))
                            Text("Walking, running & cycling →", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    } }
                    item { SourceNotes(uiState) }
                    item { ModelSourceBanner() }
                }
            }
        }
    }
}

@Composable
private fun WeatherFact(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
    }
}
