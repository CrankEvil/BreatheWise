package com.breathewise.app.repository

import com.breathewise.app.data.model.HourlyWeatherPoint

data class ForecastDaySummary(
    val date: String,
    val firstHour: String,
    val lastHour: String,
    val averageTemperatureC: Double?,
    val temperatureSampleCount: Int,
    val rainLikelyHours: Int,
    val rainSampleCount: Int
)

/** Real application of groupBy, map, filter, fold, sortedBy and last from Week 10. */
object ForecastAnalytics {
    fun summarizeByDay(points: List<HourlyWeatherPoint>): List<ForecastDaySummary> = points
        .filter { TimeFormatting.parseIsoLocalDateTime(it.isoTime) != null }
        .sortedBy { it.isoTime }
        .groupBy { it.isoTime.substringBefore('T') }
        .map { (date, hours) ->
            val temperatures = hours.mapNotNull { it.temperatureC?.takeIf(Double::isFinite) }
            val rain = hours.mapNotNull { it.precipitationProbabilityPercent?.takeIf { value -> value in 0..100 } }
            ForecastDaySummary(
                date = date, firstHour = hours.first().isoTime, lastHour = hours.last().isoTime,
                averageTemperatureC = if (temperatures.isEmpty()) null else temperatures.fold(0.0) { total, value -> total + value } / temperatures.size,
                temperatureSampleCount = temperatures.size,
                rainLikelyHours = rain.count { it >= 60 }, rainSampleCount = rain.size
            )
        }
}
