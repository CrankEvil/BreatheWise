package com.breathewise.app.repository

import com.breathewise.app.data.model.ActivityType
import com.breathewise.app.data.model.CurrentAirQuality
import com.breathewise.app.data.model.CurrentWeather
import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.HourlyAirQualityPoint
import com.breathewise.app.data.model.HourlyWeatherPoint
import com.breathewise.app.data.model.PresetLocations
import com.breathewise.app.data.model.SuitabilityLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivityAdvisorEngineTest {

    private val now = java.time.Instant.parse("2026-11-28T01:00:00Z").toEpochMilli()
    private val engine = ActivityAdvisorEngine { now }

    @Test
    fun cleanAirAndMildWeatherRecommendsAllActivities() {
        val snapshot = createSnapshot(
            usAqi = 32,
            pm25 = 8.4,
            tempC = 20.0,
            windKmh = 10.0,
            precipMm = 0.0
        )

        val report = engine.analyze(snapshot)

        assertEquals(SuitabilityLevel.RECOMMENDED, report.overallSuitability)
        assertTrue(report.recommendations.all { it.suitability == SuitabilityLevel.RECOMMENDED })
        assertTrue(report.disclaimer.contains("not medical advice"))
    }

    @Test
    fun highAqiLimitsJoggingAndCycling() {
        val snapshot = createSnapshot(
            usAqi = 165,
            pm25 = 68.0,
            tempC = 22.0,
            windKmh = 12.0,
            precipMm = 0.0
        )

        val report = engine.analyze(snapshot)
        val jogging = report.recommendations.first { it.activity == ActivityType.JOGGING }
        val cycling = report.recommendations.first { it.activity == ActivityType.CYCLING }

        assertEquals(SuitabilityLevel.LIMIT, jogging.suitability)
        assertEquals(SuitabilityLevel.LIMIT, cycling.suitability)
        assertTrue(jogging.reasons.any { it.contains("165") })
    }

    @Test
    fun missingValuesReturnUnavailableInsteadOfTreatingNullAsZero() {
        val snapshot = createSnapshot(
            usAqi = null,
            pm25 = null,
            tempC = null,
            windKmh = null,
            precipMm = null,
            pm10 = null,
            ozone = null
        )

        val report = engine.analyze(snapshot)

        assertEquals(SuitabilityLevel.UNAVAILABLE, report.overallSuitability)
        assertTrue(report.recommendations.all { it.suitability == SuitabilityLevel.UNAVAILABLE })
    }

    @Test
    fun bestUpcomingWindowSelectsLowestPenaltyHour() {
        val snapshot = createSnapshot(
            usAqi = 95,
            pm25 = 35.0,
            tempC = 21.0,
            windKmh = 12.0,
            precipMm = 0.0,
            hourlyAq = listOf(
                HourlyAirQualityPoint("2026-11-28T10:00", usAqi = 110, europeanAqi = 65, pm25 = 40.0, pm10 = 60.0, ozone = 80.0),
                HourlyAirQualityPoint("2026-11-28T11:00", usAqi = 38, europeanAqi = 22, pm25 = 9.0, pm10 = 18.0, ozone = 50.0),
                HourlyAirQualityPoint("2026-11-28T12:00", usAqi = 75, europeanAqi = 40, pm25 = 24.0, pm10 = 40.0, ozone = 60.0)
            ),
            hourlyWeather = listOf(
                HourlyWeatherPoint("2026-11-28T10:00", 18.0, 60, 15.0, 0.5, 70, 61),
                HourlyWeatherPoint("2026-11-28T11:00", 19.5, 52, 8.0, 0.0, 5, 1),
                HourlyWeatherPoint("2026-11-28T12:00", 21.0, 50, 10.0, 0.0, 10, 2)
            )
        )

        val report = engine.analyze(snapshot)

        assertNotNull(report.bestWindow)
        assertEquals("2026-11-28T11:00", report.bestWindow?.startIsoTime)
    }

    @Test
    fun temperatureWithoutAirQualityDoesNotProduceSafeRecommendation() {
        val snapshot = createSnapshot(
            usAqi = null,
            pm25 = null,
            tempC = 20.0,
            windKmh = 8.0,
            precipMm = 0.0,
            pm10 = null,
            ozone = null
        )

        val report = engine.analyze(snapshot)

        assertEquals(SuitabilityLevel.UNAVAILABLE, report.overallSuitability)
        assertTrue(report.recommendations.all { it.suitability == SuitabilityLevel.UNAVAILABLE })
        assertTrue(report.bestWindow == null)
    }

    @Test
    fun bestWindowIsUnavailableWhenRequiredForecastFieldsAreMissing() {
        val snapshot = createSnapshot(
            usAqi = 40,
            pm25 = 10.0,
            tempC = 20.0,
            windKmh = 8.0,
            precipMm = 0.0,
            hourlyAq = listOf(
                HourlyAirQualityPoint("2026-11-28T10:00", 35, 20, 8.0, 15.0, 40.0)
            ),
            hourlyWeather = listOf(
                HourlyWeatherPoint("2026-11-28T10:00", 20.0, 55, null, 0.0, null, 1)
            )
        )

        assertEquals(null, engine.analyze(snapshot).bestWindow)
    }

    @Test
    fun airWithoutRequiredWeatherIsUnavailable() {
        val snapshot = createSnapshot(30, 8.0, null, null, null)
        assertEquals(SuitabilityLevel.UNAVAILABLE, engine.analyze(snapshot).overallSuitability)
    }

    @Test
    fun staleCacheDoesNotClaimCurrentSuitability() {
        val snapshot = createSnapshot(30, 8.0, 20.0, 8.0, 0.0)
            .copy(fetchedAtEpochMillis = now - ActivityAdvisorEngine.MAX_GUIDANCE_AGE_MS - 1)
        assertEquals(SuitabilityLevel.UNAVAILABLE, engine.analyze(snapshot).overallSuitability)
        assertTrue(engine.analyze(snapshot).headline.contains("old"))
    }

    @Test
    fun futureDatedSnapshotIsNotTrusted() {
        val snapshot = createSnapshot(30, 8.0, 20.0, 8.0, 0.0).copy(fetchedAtEpochMillis = now + 1)
        assertEquals(SuitabilityLevel.UNAVAILABLE, engine.analyze(snapshot).overallSuitability)
    }

    @Test
    fun severeWeatherReasonIsNotTruncatedBehindAirReasons() {
        val snapshot = createSnapshot(180, 60.0, 35.0, 50.0, 2.0, pm10 = 110.0, ozone = 150.0)
        val reasons = engine.analyze(snapshot).recommendations.first().reasons
        assertTrue(reasons.size > 4)
        assertTrue(reasons.any { it.contains("precipitation") })
        assertTrue(reasons.any { it.contains("Strong wind") })
    }

    @Test
    fun thunderstormLimitsEveryActivity() {
        val original = createSnapshot(30, 8.0, 20.0, 8.0, 0.0)
        val snapshot = original.copy(currentWeather = original.currentWeather.copy(weatherCode = 95))
        assertTrue(engine.analyze(snapshot).recommendations.all { it.suitability == SuitabilityLevel.LIMIT })
    }

    @Test
    fun windowIsExactlyOneHourEvenIfFollowingForecastIsMissing() {
        val snapshot = createSnapshot(30, 8.0, 20.0, 8.0, 0.0,
            hourlyAq = listOf(HourlyAirQualityPoint("2026-11-28T11:00", 30, 20, 8.0, 15.0, 40.0)),
            hourlyWeather = listOf(HourlyWeatherPoint("2026-11-28T11:00", 20.0, 55, 8.0, 0.0, 10, 1)))
        val best = engine.analyze(snapshot).bestWindow
        assertEquals("2026-11-28T11:00", best?.startIsoTime)
        assertEquals("2026-11-28T12:00", best?.endIsoTime)
    }

    @Test
    fun adverseHoursAreNotSuggestedJustBecauseTheyAreLeastBad() {
        val snapshot = createSnapshot(180, 60.0, 20.0, 8.0, 0.0,
            hourlyAq = listOf(HourlyAirQualityPoint("2026-11-28T11:00", 180, 100, 60.0, 150.0, 150.0)),
            hourlyWeather = listOf(HourlyWeatherPoint("2026-11-28T11:00", 20.0, 55, 8.0, 0.0, 10, 1)))
        assertEquals(null, engine.analyze(snapshot).bestWindow)
    }

    @Test
    fun pastHoursAreNotSuggested() {
        val snapshot = createSnapshot(30, 8.0, 20.0, 8.0, 0.0,
            hourlyAq = listOf(HourlyAirQualityPoint("2026-11-28T09:00", 30, 20, 8.0, 15.0, 40.0)),
            hourlyWeather = listOf(HourlyWeatherPoint("2026-11-28T09:00", 20.0, 55, 8.0, 0.0, 10, 1)))
        assertEquals(null, engine.analyze(snapshot).bestWindow)
    }

    private fun createSnapshot(
        usAqi: Int?,
        pm25: Double?,
        tempC: Double?,
        windKmh: Double?,
        precipMm: Double?,
        pm10: Double? = 20.0,
        ozone: Double? = 45.0,
        hourlyAq: List<HourlyAirQualityPoint> = emptyList(),
        hourlyWeather: List<HourlyWeatherPoint> = emptyList()
    ): EnvironmentSnapshot = EnvironmentSnapshot(
        location = PresetLocations.ulsan,
        fetchedAtEpochMillis = now,
        timezone = "Asia/Seoul",
        timezoneAbbreviation = "KST",
        airQualityReferenceTime = "2026-11-28T10:00",
        weatherReferenceTime = "2026-11-28T10:00",
        currentAirQuality = CurrentAirQuality(
            usAqi = usAqi,
            europeanAqi = usAqi,
            pm25 = pm25,
            pm10 = pm10,
            ozone = ozone
        ),
        currentWeather = CurrentWeather(
            temperatureC = tempC,
            humidityPercent = 55,
            windSpeedKmh = windKmh,
            precipitationMm = precipMm,
            weatherCode = 1
        ),
        hourlyAirQuality = hourlyAq,
        hourlyWeather = hourlyWeather
    )
}
