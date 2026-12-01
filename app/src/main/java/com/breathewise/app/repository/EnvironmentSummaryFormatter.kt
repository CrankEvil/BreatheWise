package com.breathewise.app.repository

import com.breathewise.app.data.model.AqiClassifier
import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.coordinateLabel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Pure formatter, shared by the native ACTION_SEND handler and deterministic unit tests. */
object EnvironmentSummaryFormatter {
    fun format(snapshot: EnvironmentSnapshot, fromCache: Boolean): String = buildString {
        val aq = snapshot.currentAirQuality
        val weather = snapshot.currentWeather
        val zone = runCatching { ZoneId.of(snapshot.timezone) }.getOrDefault(ZoneId.of("UTC"))
        val fetched = Instant.ofEpochMilli(snapshot.fetchedAtEpochMillis).atZone(zone)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm z", Locale.US))
        appendLine("BreatheWise · ${snapshot.location.name}")
        appendLine("Coordinates: ${snapshot.location.coordinateLabel}")
        appendLine("Fetched: $fetched${if (fromCache) " · CACHED SNAPSHOT" else ""}")
        appendLine("Air model time: ${snapshot.airQualityReferenceTime ?: "Unavailable"}")
        appendLine("Weather model time: ${snapshot.weatherReferenceTime ?: "Unavailable"}")
        appendLine("US AQI: ${aq.usAqi ?: "Unavailable"} (${AqiClassifier.fromUsAqi(aq.usAqi).label})")
        appendLine("European AQI: ${aq.europeanAqi ?: "Unavailable"} (${AqiClassifier.europeanLabel(aq.europeanAqi)})")
        appendLine("PM2.5: ${metric(aq.pm25, aq.pm25Unit)}; PM10: ${metric(aq.pm10, aq.pm10Unit)}")
        appendLine("Ozone: ${metric(aq.ozone, aq.ozoneUnit)}")
        appendLine("Temperature: ${metric(weather.temperatureC, weather.temperatureUnit)}")
        appendLine("Humidity: ${weather.humidityPercent?.let { "$it ${weather.humidityUnit}" } ?: "Unavailable"}")
        appendLine("Wind: ${metric(weather.windSpeedKmh, weather.windSpeedUnit)}; precipitation: ${metric(weather.precipitationMm, weather.precipitationUnit)}")
        snapshot.sourceWarnings.forEach { appendLine("Notice: $it") }
        appendLine("Source: Open-Meteo.com, CC BY 4.0; air-quality data based on CAMS.")
        appendLine("Model estimates, not local sensor readings. Not medical advice. Check official local advisories.")
        append("https://open-meteo.com/")
    }

    private fun metric(value: Double?, unit: String): String =
        if (value == null || !value.isFinite()) "Unavailable" else String.format(Locale.US, "%.1f %s", value, unit)
}
