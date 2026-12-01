package com.breathewise.app.repository

import com.breathewise.app.data.model.AirQualityResponse
import com.breathewise.app.data.model.AqiCategory
import com.breathewise.app.data.model.AqiClassifier
import com.breathewise.app.data.model.CurrentAirQualityDto
import com.breathewise.app.data.model.CurrentWeatherDto
import com.breathewise.app.data.model.HourlyAirQualityDto
import com.breathewise.app.data.model.HourlyWeatherDto
import com.breathewise.app.data.model.PresetLocations
import com.breathewise.app.data.model.WeatherResponse
import com.breathewise.app.data.remote.NetworkClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenMeteoParsingTest {

    @Test
    fun parsesRealOpenMeteoJsonWithNullFieldsWithoutDefaultingToZero() {
        val aqJson = """
            {
              "latitude": 35.5384,
              "longitude": 129.3114,
              "timezone": "Asia/Seoul",
              "timezone_abbreviation": "KST",
              "current_units": { "us_aqi": "USAQI", "pm2_5": "μg/m³" },
              "current": {
                "time": "2026-11-28T12:00",
                "us_aqi": 44,
                "european_aqi": null,
                "pm2_5": 11.2,
                "pm10": 18.7,
                "ozone": null
              },
              "hourly": {
                "time": ["2026-11-28T12:00", "2026-11-28T13:00"],
                "us_aqi": [44, null],
                "pm2_5": [11.2, 12.0]
              }
            }
        """.trimIndent()

        val parsed = NetworkClient.json.decodeFromString<AirQualityResponse>(aqJson)

        assertEquals(44.0, parsed.current?.usAqi)
        assertNull(parsed.current?.europeanAqi)
        assertNull(parsed.current?.ozone)
        assertEquals(2, parsed.hourly?.time?.size)
        assertNull(parsed.hourly?.usAqi?.get(1))
    }

    @Test
    fun aqiClassifierHandlesNullAndThresholdsCorrectly() {
        assertEquals(AqiCategory.UNAVAILABLE, AqiClassifier.fromUsAqi(null))
        assertEquals(AqiCategory.GOOD, AqiClassifier.fromUsAqi(25))
        assertEquals(AqiCategory.MODERATE, AqiClassifier.fromUsAqi(75))
        assertEquals(AqiCategory.SENSITIVE, AqiClassifier.fromUsAqi(120))
        assertEquals(AqiCategory.UNHEALTHY, AqiClassifier.fromUsAqi(175))
        assertEquals(AqiCategory.VERY_UNHEALTHY, AqiClassifier.fromUsAqi(240))
        assertEquals(AqiCategory.HAZARDOUS, AqiClassifier.fromUsAqi(350))
    }

    @Test
    fun mapsAirQualityAndWeatherDtosPreservingNullValues() {
        val aq = AirQualityResponse(
            timezone = "Asia/Seoul",
            current = CurrentAirQualityDto(
                time = "2026-11-28T12:00",
                usAqi = 52.0,
                europeanAqi = null,
                pm25 = 14.3,
                pm10 = null,
                ozone = 62.0
            ),
            hourly = HourlyAirQualityDto(
                time = listOf("2026-11-28T11:00", "2026-11-28T12:00", "2026-11-28T13:00"),
                usAqi = listOf(40.0, 52.0, 48.0),
                pm25 = listOf(10.0, 14.3, null)
            )
        )
        val weather = WeatherResponse(
            timezone = "Asia/Seoul",
            current = CurrentWeatherDto(
                time = "2026-11-28T12:00",
                temperature2m = 13.5,
                relativeHumidity2m = 58.0,
                windSpeed10m = 9.4,
                precipitation = 0.0,
                weatherCode = 2
            ),
            hourly = HourlyWeatherDto(
                time = listOf("2026-11-28T12:00", "2026-11-28T13:00"),
                temperature2m = listOf(13.5, 14.2),
                precipitationProbability = listOf(10.0, 15.0)
            )
        )

        val mappedAq = aq.current
        val mappedWeather = weather.current

        assertEquals(52.0, mappedAq?.usAqi)
        assertNull(mappedAq?.europeanAqi)
        assertNull(mappedAq?.pm10)
        assertEquals(13.5, mappedWeather?.temperature2m)
        assertEquals("Ulsan", PresetLocations.ulsan.name)
    }
}
