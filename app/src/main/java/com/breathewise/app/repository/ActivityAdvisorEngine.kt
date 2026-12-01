package com.breathewise.app.repository

import com.breathewise.app.data.model.ActivityAdvisorReport
import com.breathewise.app.data.model.ActivityGuidance
import com.breathewise.app.data.model.ActivityType
import com.breathewise.app.data.model.BestTimeWindow
import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.HourlyAirQualityPoint
import com.breathewise.app.data.model.HourlyWeatherPoint
import com.breathewise.app.data.model.SuitabilityLevel
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Generates transparent, non-medical environmental guidance directly from live
 * Open-Meteo air-quality and weather model forecasts.
 */
class ActivityAdvisorEngine(private val clockMillis: () -> Long = System::currentTimeMillis) {

    fun analyze(snapshot: EnvironmentSnapshot): ActivityAdvisorReport {
        val aq = snapshot.currentAirQuality
        val weather = snapshot.currentWeather

        val usAqi = aq.usAqi
        val pm25 = aq.pm25
        val pm10 = aq.pm10
        val ozone = aq.ozone
        val tempC = weather.temperatureC
        val windKmh = weather.windSpeedKmh
        val precipMm = weather.precipitationMm
        val nextRainProb = snapshot.hourlyWeather.firstOrNull()?.precipitationProbabilityPercent

        // Weather data alone must never be interpreted as evidence that the air is safe.
        // Require a primary indicator (US AQI or PM2.5) before rating outdoor suitability.
        val hasCoreAirQualityData = (usAqi != null && usAqi >= 0) || (pm25 != null && pm25.isFinite() && pm25 >= 0)
        val hasCoreWeather = tempC != null && tempC.isFinite() &&
            windKmh != null && windKmh.isFinite() && windKmh >= 0 &&
            precipMm != null && precipMm.isFinite() && precipMm >= 0
        val ageMillis = clockMillis() - snapshot.fetchedAtEpochMillis
        val stale = ageMillis !in 0..MAX_GUIDANCE_AGE_MS
        if (!hasCoreAirQualityData || !hasCoreWeather || stale) {
            return ActivityAdvisorReport(
                overallSuitability = SuitabilityLevel.UNAVAILABLE,
                headline = if (stale) "Saved data is too old for current activity guidance. Refresh to reassess." else "Not enough API data to assess air and weather together.",
                recommendations = ActivityType.entries.map { type ->
                    ActivityGuidance(
                        activity = type,
                        suitability = SuitabilityLevel.UNAVAILABLE,
                        summary = if (stale) "Historical snapshot only; no current suitability assessment." else "A primary air indicator, temperature, wind and precipitation are required.",
                        reasons = listOf("Try refreshing once data becomes available.")
                    )
                },
                bestWindow = null,
                disclaimer = GENERAL_DISCLAIMER
            )
        }

        val walking = evaluateActivity(
            type = ActivityType.WALKING,
            usAqi = usAqi,
            pm25 = pm25,
            pm10 = pm10,
            ozone = ozone,
            tempC = tempC,
            windKmh = windKmh,
            precipMm = precipMm,
            rainProb = nextRainProb,
            aqiCautionThreshold = 100,
            aqiLimitThreshold = 150,
            windCautionThreshold = 35.0,
            weatherCode = weather.weatherCode
        )

        val jogging = evaluateActivity(
            type = ActivityType.JOGGING,
            usAqi = usAqi,
            pm25 = pm25,
            pm10 = pm10,
            ozone = ozone,
            tempC = tempC,
            windKmh = windKmh,
            precipMm = precipMm,
            rainProb = nextRainProb,
            aqiCautionThreshold = 75,
            aqiLimitThreshold = 125,
            windCautionThreshold = 30.0,
            weatherCode = weather.weatherCode
        )

        val cycling = evaluateActivity(
            type = ActivityType.CYCLING,
            usAqi = usAqi,
            pm25 = pm25,
            pm10 = pm10,
            ozone = ozone,
            tempC = tempC,
            windKmh = windKmh,
            precipMm = precipMm,
            rainProb = nextRainProb,
            aqiCautionThreshold = 85,
            aqiLimitThreshold = 135,
            windCautionThreshold = 25.0,
            weatherCode = weather.weatherCode
        )

        val general = evaluateActivity(
            type = ActivityType.GENERAL_OUTDOORS,
            usAqi = usAqi,
            pm25 = pm25,
            pm10 = pm10,
            ozone = ozone,
            tempC = tempC,
            windKmh = windKmh,
            precipMm = precipMm,
            rainProb = nextRainProb,
            aqiCautionThreshold = 100,
            aqiLimitThreshold = 150,
            windCautionThreshold = 38.0,
            weatherCode = weather.weatherCode
        )

        val all = listOf(walking, jogging, cycling, general)
        val overall = when {
            all.any { it.suitability == SuitabilityLevel.LIMIT } &&
                all.none { it.suitability == SuitabilityLevel.RECOMMENDED } -> SuitabilityLevel.LIMIT
            all.any { it.suitability != SuitabilityLevel.RECOMMENDED } -> SuitabilityLevel.CAUTION
            else -> SuitabilityLevel.RECOMMENDED
        }

        val headline = when (overall) {
            SuitabilityLevel.RECOMMENDED ->
                "Favorable forecast conditions for outdoor movement."
            SuitabilityLevel.CAUTION ->
                "Mixed conditions — check specific activity notes and choose lower-impact pacing."
            SuitabilityLevel.LIMIT ->
                "Challenging air or weather conditions — consider postponing strenuous outdoor sessions."
            SuitabilityLevel.UNAVAILABLE ->
                "Insufficient forecast data to evaluate conditions."
        }

        val bestWindow = findBestUpcomingWindow(
            hourlyAq = snapshot.hourlyAirQuality,
            hourlyWeather = snapshot.hourlyWeather,
            timezone = snapshot.timezone
        )

        return ActivityAdvisorReport(
            overallSuitability = overall,
            headline = headline,
            recommendations = all,
            bestWindow = bestWindow,
            disclaimer = GENERAL_DISCLAIMER
        )
    }

    private fun evaluateActivity(
        type: ActivityType,
        usAqi: Int?,
        pm25: Double?,
        pm10: Double?,
        ozone: Double?,
        tempC: Double?,
        windKmh: Double?,
        precipMm: Double?,
        rainProb: Int?,
        aqiCautionThreshold: Int,
        aqiLimitThreshold: Int,
        windCautionThreshold: Double,
        weatherCode: Int?
    ): ActivityGuidance {
        var score = 0 // 0 = Recommended, 1 = Caution, 2 = Limit
        val reasons = mutableListOf<String>()

        if (usAqi != null) {
            when {
                usAqi > aqiLimitThreshold -> {
                    score = maxOf(score, 2)
                    reasons.add("US AQI is $usAqi, exceeding the ${aqiLimitThreshold} threshold for ${type.title.lowercase()}.")
                }
                usAqi > aqiCautionThreshold -> {
                    score = maxOf(score, 1)
                    reasons.add("US AQI is $usAqi (elevated above $aqiCautionThreshold), so shorter or lighter sessions are advised.")
                }
                else -> {
                    reasons.add("US AQI is $usAqi, within a favorable range (≤ $aqiCautionThreshold).")
                }
            }
        } else {
            reasons.add("US AQI was not reported in the latest response.")
        }

        if (pm25 != null) {
            when {
                pm25 >= 55.5 -> {
                    score = maxOf(score, 2)
                    reasons.add("Fine particulate matter (PM2.5) is elevated at ${formatOneDecimal(pm25)} μg/m³.")
                }
                pm25 >= 25.0 -> {
                    score = maxOf(score, 1)
                    reasons.add("PM2.5 concentration is ${formatOneDecimal(pm25)} μg/m³ (moderate fine particles).")
                }
                else -> {
                    reasons.add("PM2.5 is low at ${formatOneDecimal(pm25)} μg/m³.")
                }
            }
        }

        if (pm10 != null && pm10 >= 100.0) {
            score = maxOf(score, 1)
            reasons.add("Coarse particles (PM10) reached ${formatOneDecimal(pm10)} μg/m³.")
        }

        if (ozone != null && ozone >= 140.0) {
            score = maxOf(score, 1)
            reasons.add("Ground-level ozone (O₃) is ${formatOneDecimal(ozone)} μg/m³.")
        }

        if (tempC != null) {
            when {
                tempC >= 33.0 || tempC <= -5.0 -> {
                    score = maxOf(score, 2)
                    reasons.add("Temperature (${formatOneDecimal(tempC)} °C) poses thermal discomfort for sustained exertion.")
                }
                tempC >= 28.0 || tempC <= 3.0 -> {
                    score = maxOf(score, 1)
                    reasons.add("Temperature is ${formatOneDecimal(tempC)} °C; dress and hydrate appropriately.")
                }
                else -> {
                    reasons.add("Comfortable ambient temperature at ${formatOneDecimal(tempC)} °C.")
                }
            }
        }

        if (windKmh != null) {
            when {
                windKmh >= windCautionThreshold + 12.0 -> {
                    score = maxOf(score, 2)
                    reasons.add("Strong wind at ${formatOneDecimal(windKmh)} km/h reduces comfort and stability.")
                }
                windKmh >= windCautionThreshold -> {
                    score = maxOf(score, 1)
                    reasons.add("Breezy wind at ${formatOneDecimal(windKmh)} km/h may add resistance.")
                }
            }
        }

        if (precipMm != null && precipMm >= 1.5) {
            score = maxOf(score, 2)
            reasons.add("Active precipitation (${formatOneDecimal(precipMm)} mm) makes surfaces wet.")
        } else if ((precipMm != null && precipMm > 0.0) || (rainProb != null && rainProb >= 60)) {
            score = maxOf(score, 1)
            val probNote = rainProb?.let { " ($it% rain probability)" } ?: ""
            reasons.add("Light rain or high shower likelihood$probNote expected.")
        }

        if (weatherCode in listOf(95, 96, 99, 56, 57, 66, 67, 71, 73, 75, 77, 85, 86)) {
            score = 2
            reasons.add("Forecast weather code $weatherCode indicates thunderstorm, freezing precipitation or snow; consider indoor alternatives.")
        }

        val suitability = when (score) {
            0 -> SuitabilityLevel.RECOMMENDED
            1 -> SuitabilityLevel.CAUTION
            else -> SuitabilityLevel.LIMIT
        }

        val summary = when (type) {
            ActivityType.WALKING -> when (suitability) {
                SuitabilityLevel.RECOMMENDED -> "Good conditions for an outdoor walk."
                SuitabilityLevel.CAUTION -> "Walkable with minor air or weather caveats."
                SuitabilityLevel.LIMIT -> "Keep walks brief or move indoors if possible."
                SuitabilityLevel.UNAVAILABLE -> "Insufficient data."
            }
            ActivityType.JOGGING -> when (suitability) {
                SuitabilityLevel.RECOMMENDED -> "Favorable air-quality and weather indicators for running."
                SuitabilityLevel.CAUTION -> "Consider an easier pace or shorter route."
                SuitabilityLevel.LIMIT -> "Avoid intense running outdoors under current conditions."
                SuitabilityLevel.UNAVAILABLE -> "Insufficient data."
            }
            ActivityType.CYCLING -> when (suitability) {
                SuitabilityLevel.RECOMMENDED -> "Favorable available wind and air-quality indicators for riding; check road conditions."
                SuitabilityLevel.CAUTION -> "Watch crosswinds, damp roads, or moderate particulates."
                SuitabilityLevel.LIMIT -> "Postpone outdoor cycling until air or weather clears."
                SuitabilityLevel.UNAVAILABLE -> "Insufficient data."
            }
            ActivityType.GENERAL_OUTDOORS -> when (suitability) {
                SuitabilityLevel.RECOMMENDED -> "Pleasant window for general outdoor time."
                SuitabilityLevel.CAUTION -> "Suitable for relaxed outdoor errands with awareness."
                SuitabilityLevel.LIMIT -> "Minimize prolonged outdoor stay right now."
                SuitabilityLevel.UNAVAILABLE -> "Insufficient data."
            }
        }

        return ActivityGuidance(
            activity = type,
            suitability = suitability,
            summary = summary,
            reasons = reasons
        )
    }

    private fun findBestUpcomingWindow(
        hourlyAq: List<HourlyAirQualityPoint>,
        hourlyWeather: List<HourlyWeatherPoint>,
        timezone: String
    ): BestTimeWindow? {
        val zone = runCatching { ZoneId.of(timezone) }.getOrNull() ?: return null
        val now = Instant.ofEpochMilli(clockMillis()).atZone(zone).toLocalDateTime()
        val aqByTime = hourlyAq.associateBy { it.isoTime }
        // Rank only complete, future, lower-impact hours. "Least bad" is not called suitable.
        val candidates = hourlyWeather.mapNotNull { w ->
            val time = TimeFormatting.parseIsoLocalDateTime(w.isoTime) ?: return@mapNotNull null
            if (time.isBefore(now) || time.isAfter(now.plusHours(18))) return@mapNotNull null
            val aq = aqByTime[w.isoTime] ?: return@mapNotNull null
            val aqi = aq.usAqi ?: return@mapNotNull null
            val rain = w.precipitationProbabilityPercent ?: return@mapNotNull null
            val wind = w.windSpeedKmh ?: return@mapNotNull null
            val temp = w.temperatureC ?: return@mapNotNull null
            val precipitation = w.precipitationMm ?: return@mapNotNull null
            if (aqi !in 0..100 || rain !in 0..59 || !wind.isFinite() || wind !in 0.0..29.9 ||
                !temp.isFinite() || temp !in 5.0..27.9 || !precipitation.isFinite() || precipitation !in 0.0..0.5 ||
                (aq.pm25 != null && aq.pm25 >= 25) || (aq.pm10 != null && aq.pm10 >= 100) ||
                (aq.ozone != null && aq.ozone >= 140) ||
                w.weatherCode in listOf(95, 96, 99, 56, 57, 66, 67, 71, 73, 75, 77, 85, 86)
            ) return@mapNotNull null
            Triple(w, aq, aqi + rain * 0.8 + wind * 0.6)
        }
        val best = candidates.minByOrNull { it.third } ?: return null
        val start = TimeFormatting.parseIsoLocalDateTime(best.first.isoTime) ?: return null
        val end = start.plusHours(1)
        val temperature = best.first.temperatureC ?: return null
        return BestTimeWindow(
            startIsoTime = start.toString(),
            endIsoTime = end.toString(),
            displayRange = "${TimeFormatting.formatDayHourLabel(start.toString())} – ${TimeFormatting.formatHourLabel(end.toString())}",
            reason = "A lower-impact forecast hour: US AQI ${best.second.usAqi}, ${formatOneDecimal(temperature)} °C, " +
                "${best.first.precipitationProbabilityPercent}% rain chance. Local time ($timezone). " +
                "Ranked by AQI + 0.8 × rain chance + 0.6 × wind; not a safety guarantee."
        )
    }

    private fun formatOneDecimal(value: Double): String =
        String.format(Locale.US, "%.1f", (value * 10.0).roundToInt() / 10.0)

    companion object {
        const val MAX_GUIDANCE_AGE_MS = 2 * 60 * 60 * 1000L
        const val GENERAL_DISCLAIMER =
            "Recommendations are general environmental guidance derived from Open-Meteo model forecasts and are not medical advice. Always follow official local health and weather advisories."
    }
}
