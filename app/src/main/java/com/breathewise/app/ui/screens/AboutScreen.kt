package com.breathewise.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import com.breathewise.app.ui.icons.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.breathewise.app.ui.components.BreatheCard
import com.breathewise.app.ui.components.ResponsiveContentContainer
import com.breathewise.app.ui.components.SectionHeader

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    ResponsiveContentContainer(modifier = modifier) { _ ->
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                BreatheCard {
                    Text("Korea-wide location catalog", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("69,437 places across all 17 regions. English/Korean name search and province filtering work offline. Coordinates and names © GeoNames, CC BY 4.0 (geonames.org). Extract retrieved 1 December 2026. Community data may contain alternative names, duplicate features or omissions; it is not an official municipal register.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                SectionHeader(
                    title = "About BreatheWise",
                    subtitle = "Smart Air Quality & Outdoor Activity Assistant"
                )
            }

            item {
                BreatheCard {
                    Text(
                        text = "Application Purpose",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "BreatheWise helps users understand current and upcoming environmental conditions by combining live air quality metrics (US AQI, European AQI, PM2.5, PM10, Ozone) with local weather forecasts (temperature, humidity, wind speed, precipitation). It translates those real API numbers into transparent, non-medical guidance for walking, jogging, cycling, and outdoor time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                BreatheCard {
                    Text(
                        text = "Live APIs Used",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ApiEndpointBlock(
                        title = "Open-Meteo Air Quality API",
                        endpoint = "https://air-quality-api.open-meteo.com/v1/air-quality",
                        description = "Provides hourly and current US AQI, European AQI, PM2.5, PM10, and surface Ozone (O₃) in JSON format based on Copernicus Atmosphere Monitoring Service (CAMS) models."
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ApiEndpointBlock(
                        title = "Open-Meteo Weather Forecast API",
                        endpoint = "https://api.open-meteo.com/v1/forecast",
                        description = "Provides hourly and current temperature, relative humidity, 10m wind speed, precipitation, precipitation probability, and WMO weather codes in JSON format."
                    )
                }
            }

            item {
                BreatheCard {
                    Text(
                        text = "Model Forecasts vs. Station Sensors",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Values displayed in BreatheWise come from gridded atmospheric and meteorological forecast models (such as ECMWF, NOAA, and CAMS) served by Open-Meteo. They are not direct physical readings from a local street-level air monitoring station, and localized micro-conditions may vary.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                BreatheCard {
                    Text(
                        text = "Attribution & License (CC BY 4.0)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Weather and air quality data provided by Open-Meteo.com under the Creative Commons Attribution 4.0 International (CC BY 4.0) license for eligible non-commercial use.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { uriHandler.openUri("https://open-meteo.com/") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Visit Open-Meteo.com")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { uriHandler.openUri("https://creativecommons.org/licenses/by/4.0/") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("View CC BY 4.0 License")
                    }
                }
            }
        }
    }
}

@Composable
private fun ApiEndpointBlock(
    title: String,
    endpoint: String,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = endpoint,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
