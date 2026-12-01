package com.breathewise.app.repository

import com.breathewise.app.data.model.HourlyWeatherPoint
import org.junit.Assert.*
import org.junit.Test

class ForecastAnalyticsTest {
    @Test fun groupsDatesSortsHoursAndAveragesOnlyReportedTemperatures() {
        val points = listOf(point("2026-12-02T00:00", 10.0, 70), point("2026-12-01T23:00", null, null),
            point("2026-12-01T22:00", 20.0, 10), point("2026-12-01T21:00", 10.0, 80))
        val days = ForecastAnalytics.summarizeByDay(points)
        assertEquals(2, days.size)
        assertEquals("2026-12-01", days.first().date)
        assertEquals(15.0, days.first().averageTemperatureC!!, 0.001)
        assertEquals(2, days.first().temperatureSampleCount)
        assertEquals(1, days.first().rainLikelyHours)
        assertEquals(2, days.first().rainSampleCount)
        assertEquals("2026-12-01T23:00", days.first().lastHour)
    }
    @Test fun missingDataDoesNotBecomeZeroTemperature() {
        val day = ForecastAnalytics.summarizeByDay(listOf(point("2026-12-01T10:00", null, null))).first()
        assertNull(day.averageTemperatureC)
        assertEquals(0, day.rainSampleCount)
    }
    @Test fun emptyAndMalformedTimesProduceNoSummaries() {
        assertTrue(ForecastAnalytics.summarizeByDay(emptyList()).isEmpty())
        assertTrue(ForecastAnalytics.summarizeByDay(listOf(point("invalid", 20.0, 10))).isEmpty())
    }
    private fun point(time: String, temperature: Double?, rain: Int?) = HourlyWeatherPoint(time, temperature, null, null, null, rain, null)
}
