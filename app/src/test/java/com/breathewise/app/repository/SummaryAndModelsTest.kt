package com.breathewise.app.repository

import com.breathewise.app.data.model.*
import org.junit.Assert.*
import org.junit.Test

class SummaryAndModelsTest {
    @Test fun shareSummaryIncludesSourceCacheStatusAndMissingValues() {
        val text = EnvironmentSummaryFormatter.format(snapshot(), true)
        assertTrue(text.contains("CACHED SNAPSHOT"))
        assertTrue(text.contains("Open-Meteo.com"))
        assertTrue(text.contains("CC BY 4.0"))
        assertTrue(text.contains("PM2.5: Unavailable"))
        assertTrue(text.contains("not local sensor"))
        assertTrue(text.contains("Not medical advice"))
        assertTrue(text.contains("Weather API unavailable"))
        assertFalse(text.contains("null"))
    }

    @Test fun freshShareDoesNotSayCached() {
        assertFalse(EnvironmentSummaryFormatter.format(snapshot(), false).contains("CACHED SNAPSHOT"))
    }

    @Test fun aqiExactBoundariesAndNegativeValues() {
        assertEquals(AqiCategory.UNAVAILABLE, AqiClassifier.fromUsAqi(-1))
        val cases = mapOf(0 to AqiCategory.GOOD, 50 to AqiCategory.GOOD, 51 to AqiCategory.MODERATE,
            100 to AqiCategory.MODERATE, 101 to AqiCategory.SENSITIVE, 150 to AqiCategory.SENSITIVE,
            151 to AqiCategory.UNHEALTHY, 200 to AqiCategory.UNHEALTHY,
            201 to AqiCategory.VERY_UNHEALTHY, 300 to AqiCategory.VERY_UNHEALTHY, 301 to AqiCategory.HAZARDOUS)
        cases.forEach { (number, expected) -> assertEquals(expected, AqiClassifier.fromUsAqi(number)) }
        assertEquals("Unavailable", AqiClassifier.europeanLabel(-1))
        assertEquals("Good", AqiClassifier.europeanLabel(20))
        assertEquals("Fair", AqiClassifier.europeanLabel(21))
    }

    @Test fun guideIdsAndPresetsAreUniqueAndHaveValidCoordinates() {
        val ids = GuideDataSource.topics.map { it.id }
        assertEquals(6, ids.size)
        assertEquals(ids.size, ids.toSet().size)
        PresetLocations.defaults.forEach {
            assertNull(LocationValidator.validate(it.name, it.latitude.toString(), it.longitude.toString()))
        }
    }

    @Test fun wmoCodesDoNotClaimUnknownCodesAreClear() {
        assertEquals(WeatherConditionKind.UNKNOWN, WmoWeatherMapper.describe(null).kind)
        assertEquals(WeatherConditionKind.UNKNOWN, WmoWeatherMapper.describe(999).kind)
        assertEquals(WeatherConditionKind.THUNDERSTORM, WmoWeatherMapper.describe(95).kind)
        assertEquals(WeatherConditionKind.SNOW, WmoWeatherMapper.describe(75).kind)
    }

    private fun snapshot() = EnvironmentSnapshot(
        location = PresetLocations.ulsan, fetchedAtEpochMillis = 1_800_000_000_000L,
        timezone = "Asia/Seoul", timezoneAbbreviation = "KST", airQualityReferenceTime = null,
        weatherReferenceTime = null, currentAirQuality = CurrentAirQuality(45, 25, null, 15.0, 50.0),
        currentWeather = CurrentWeather(null, null, null, null, null),
        hourlyAirQuality = emptyList(), hourlyWeather = emptyList(), sourceWarnings = listOf("Weather API unavailable")
    )
}
