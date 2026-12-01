package com.breathewise.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.breathewise.app.ui.icons.AcUnit
import com.breathewise.app.ui.icons.Cloud
import com.breathewise.app.ui.icons.CloudOff
import com.breathewise.app.ui.icons.Dehaze
import com.breathewise.app.ui.icons.ErrorOutline
import com.breathewise.app.ui.icons.Grain
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Refresh
import com.breathewise.app.ui.icons.Thunderstorm
import com.breathewise.app.ui.icons.WaterDrop
import com.breathewise.app.ui.icons.WbCloudy
import com.breathewise.app.ui.icons.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.breathewise.app.data.model.AqiCategory
import com.breathewise.app.data.model.SuitabilityLevel
import com.breathewise.app.data.model.WeatherConditionKind
import com.breathewise.app.ui.theme.StatusGood
import com.breathewise.app.ui.theme.StatusModerate
import com.breathewise.app.ui.theme.StatusSensitive
import com.breathewise.app.ui.theme.StatusUnavailable
import com.breathewise.app.ui.theme.StatusUnhealthy
import com.breathewise.app.ui.theme.StatusVeryUnhealthy
import java.util.Locale

fun aqiCategoryColor(category: AqiCategory): Color = when (category) {
    AqiCategory.GOOD -> StatusGood
    AqiCategory.MODERATE -> StatusModerate
    AqiCategory.SENSITIVE -> StatusSensitive
    AqiCategory.UNHEALTHY -> StatusUnhealthy
    AqiCategory.VERY_UNHEALTHY, AqiCategory.HAZARDOUS -> StatusVeryUnhealthy
    AqiCategory.UNAVAILABLE -> StatusUnavailable
}

fun suitabilityColor(level: SuitabilityLevel): Color = when (level) {
    SuitabilityLevel.RECOMMENDED -> StatusGood
    SuitabilityLevel.CAUTION -> StatusModerate
    SuitabilityLevel.LIMIT -> StatusUnhealthy
    SuitabilityLevel.UNAVAILABLE -> StatusUnavailable
}

fun weatherConditionIcon(kind: WeatherConditionKind): ImageVector = when (kind) {
    WeatherConditionKind.CLEAR -> Icons.Outlined.WbSunny
    WeatherConditionKind.PARTLY_CLOUDY -> Icons.Outlined.WbCloudy
    WeatherConditionKind.OVERCAST -> Icons.Outlined.Cloud
    WeatherConditionKind.FOG -> Icons.Outlined.Dehaze
    WeatherConditionKind.DRIZZLE -> Icons.Outlined.Grain
    WeatherConditionKind.RAIN, WeatherConditionKind.SHOWERS -> Icons.Outlined.WaterDrop
    WeatherConditionKind.SNOW -> Icons.Outlined.AcUnit
    WeatherConditionKind.THUNDERSTORM -> Icons.Outlined.Thunderstorm
    WeatherConditionKind.UNKNOWN -> Icons.Outlined.Cloud
}

fun formatMetric(value: Double?, unit: String, decimals: Int = 1): String {
    if (value == null) return "Unavailable"
    val formatted = String.format(Locale.US, "%.${decimals}f", value)
    return if (unit.isNotBlank()) "$formatted $unit" else formatted
}

fun formatIntMetric(value: Int?, unit: String): String {
    if (value == null) return "Unavailable"
    return if (unit.isNotBlank()) "$value $unit" else "$value"
}

@Composable
fun ResponsiveContentContainer(
    modifier: Modifier = Modifier,
    content: @Composable (isWideScreen: Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 600.dp
        Box(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxWidth()
        ) {
            content(isWide)
        }
    }
}

@Composable
fun BreatheCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            content = content
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val readableAccent = if (MaterialTheme.colorScheme.surface.luminance() < 0.2f)
        lerp(accentColor, Color.White, 0.5f) else accentColor
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f))
    ) {
        Text(
            text = text,
            color = readableAccent,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    detail: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(accentColor.copy(alpha = 0.12f), RoundedCornerShape(50.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ModelSourceBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Open-Meteo data is model-based analysis and forecast (ECMWF/NOAA/CAMS), not direct ground-station sensor telemetry. Licensed under CC BY 4.0.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CachedWarningBanner(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = StatusModerate.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, StatusModerate.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudOff,
                    contentDescription = null,
                    tint = StatusModerate,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Showing last cached reading. $message",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

@Composable
fun LoadingStateView(
    locationName: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Text(
                text = "Fetching live data for $locationName",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Contacting Open-Meteo Air Quality & Weather Forecast APIs…",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    isOffline: Boolean,
    onRetry: () -> Unit,
    onOpenLocations: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        BreatheCard(modifier = Modifier.widthIn(max = 420.dp)) {
            Icon(
                imageVector = if (isOffline) Icons.Outlined.CloudOff else Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = StatusUnhealthy,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isOffline) "Internet Connection Unavailable" else "Unable to Load Environmental Data",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry")
                }
                OutlinedButton(onClick = onOpenLocations) {
                    Text("Change Location")
                }
            }
        }
    }
}
