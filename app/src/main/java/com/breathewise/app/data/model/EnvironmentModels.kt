package com.breathewise.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SavedLocation(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val isCustom: Boolean = false
)

object PresetLocations {
    val ulsan = SavedLocation(
        id = "ulsan",
        name = "Ulsan",
        region = "South Korea",
        latitude = 35.5384,
        longitude = 129.3114
    )

    val defaults: List<SavedLocation> = listOf(
        ulsan,
        SavedLocation(
            id = "seoul",
            name = "Seoul",
            region = "South Korea",
            latitude = 37.5665,
            longitude = 126.9780
        ),
        SavedLocation(
            id = "busan",
            name = "Busan",
            region = "South Korea",
            latitude = 35.1796,
            longitude = 129.0756
        ),
        SavedLocation(
            id = "incheon",
            name = "Incheon",
            region = "South Korea",
            latitude = 37.4563,
            longitude = 126.7052
        ),
        SavedLocation(
            id = "daegu",
            name = "Daegu",
            region = "South Korea",
            latitude = 35.8714,
            longitude = 128.6014
        ),
        SavedLocation(
            id = "jeju",
            name = "Jeju City",
            region = "South Korea",
            latitude = 33.4996,
            longitude = 126.5312
        ),
        SavedLocation(
            id = "tokyo",
            name = "Tokyo",
            region = "Japan",
            latitude = 35.6762,
            longitude = 139.6503
        ),
        SavedLocation(
            id = "singapore",
            name = "Singapore",
            region = "Singapore",
            latitude = 1.3521,
            longitude = 103.8198
        ),
        SavedLocation(
            id = "london",
            name = "London",
            region = "United Kingdom",
            latitude = 51.5072,
            longitude = -0.1276
        )
    )
}

@Serializable
data class EnvironmentSnapshot(
    val location: SavedLocation,
    val fetchedAtEpochMillis: Long,
    val timezone: String,
    val timezoneAbbreviation: String,
    val airQualityReferenceTime: String?,
    val weatherReferenceTime: String?,
    val currentAirQuality: CurrentAirQuality,
    val currentWeather: CurrentWeather,
    val hourlyAirQuality: List<HourlyAirQualityPoint>,
    val hourlyWeather: List<HourlyWeatherPoint>,
    val sourceWarnings: List<String> = emptyList()
)

@Serializable
data class CurrentAirQuality(
    val usAqi: Int?,
    val europeanAqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val ozone: Double?,
    val pm25Unit: String = "μg/m³",
    val pm10Unit: String = "μg/m³",
    val ozoneUnit: String = "μg/m³"
)

@Serializable
data class CurrentWeather(
    val temperatureC: Double?,
    val humidityPercent: Int?,
    val windSpeedKmh: Double?,
    val precipitationMm: Double?,
    val weatherCode: Int?,
    val temperatureUnit: String = "°C",
    val humidityUnit: String = "%",
    val windSpeedUnit: String = "km/h",
    val precipitationUnit: String = "mm"
)

@Serializable
data class HourlyAirQualityPoint(
    val isoTime: String,
    val usAqi: Int?,
    val europeanAqi: Int?,
    val pm25: Double?,
    val pm10: Double?,
    val ozone: Double?
)

@Serializable
data class HourlyWeatherPoint(
    val isoTime: String,
    val temperatureC: Double?,
    val humidityPercent: Int?,
    val windSpeedKmh: Double?,
    val precipitationMm: Double?,
    val precipitationProbabilityPercent: Int?,
    val weatherCode: Int?
)

enum class AqiCategory(val label: String, val guidance: String) {
    GOOD(
        label = "Good",
        guidance = "Air quality is satisfactory and poses little or no environmental concern."
    ),
    MODERATE(
        label = "Moderate",
        guidance = "Acceptable air quality; unusually sensitive individuals may notice mild discomfort."
    ),
    SENSITIVE(
        label = "Sensitive Groups",
        guidance = "Elevated pollutants may affect sensitive groups during prolonged outdoor exertion."
    ),
    UNHEALTHY(
        label = "Unhealthy",
        guidance = "Everyone may begin to experience effects; consider shortening outdoor exertion."
    ),
    VERY_UNHEALTHY(
        label = "Very Unhealthy",
        guidance = "High pollution levels; limit strenuous outdoor activity and prefer indoor spaces."
    ),
    HAZARDOUS(
        label = "Hazardous",
        guidance = "Severe air pollution; avoid outdoor physical activity and monitor local advisories."
    ),
    UNAVAILABLE(
        label = "Unavailable",
        guidance = "Air quality index data was not provided by the API for this timestamp."
    )
}

object AqiClassifier {
    fun fromUsAqi(usAqi: Int?): AqiCategory = when {
        usAqi == null || usAqi < 0 -> AqiCategory.UNAVAILABLE
        usAqi <= 50 -> AqiCategory.GOOD
        usAqi <= 100 -> AqiCategory.MODERATE
        usAqi <= 150 -> AqiCategory.SENSITIVE
        usAqi <= 200 -> AqiCategory.UNHEALTHY
        usAqi <= 300 -> AqiCategory.VERY_UNHEALTHY
        else -> AqiCategory.HAZARDOUS
    }

    fun europeanLabel(eaqi: Int?): String = when {
        eaqi == null || eaqi < 0 -> "Unavailable"
        eaqi <= 20 -> "Good"
        eaqi <= 40 -> "Fair"
        eaqi <= 60 -> "Moderate"
        eaqi <= 80 -> "Poor"
        eaqi <= 100 -> "Very Poor"
        else -> "Extremely Poor"
    }
}

enum class WeatherConditionKind {
    CLEAR,
    PARTLY_CLOUDY,
    OVERCAST,
    FOG,
    DRIZZLE,
    RAIN,
    SNOW,
    SHOWERS,
    THUNDERSTORM,
    UNKNOWN
}

data class WeatherConditionInfo(
    val label: String,
    val kind: WeatherConditionKind
)

object WmoWeatherMapper {
    fun describe(code: Int?): WeatherConditionInfo = when (code) {
        null -> WeatherConditionInfo("Unavailable", WeatherConditionKind.UNKNOWN)
        0 -> WeatherConditionInfo("Clear sky", WeatherConditionKind.CLEAR)
        1 -> WeatherConditionInfo("Mainly clear", WeatherConditionKind.PARTLY_CLOUDY)
        2 -> WeatherConditionInfo("Partly cloudy", WeatherConditionKind.PARTLY_CLOUDY)
        3 -> WeatherConditionInfo("Overcast", WeatherConditionKind.OVERCAST)
        45, 48 -> WeatherConditionInfo("Fog", WeatherConditionKind.FOG)
        51, 53, 55, 56, 57 -> WeatherConditionInfo("Drizzle", WeatherConditionKind.DRIZZLE)
        61, 63, 65, 66, 67 -> WeatherConditionInfo("Rain", WeatherConditionKind.RAIN)
        71, 73, 75, 77, 85, 86 -> WeatherConditionInfo("Snow", WeatherConditionKind.SNOW)
        80, 81, 82 -> WeatherConditionInfo("Rain showers", WeatherConditionKind.SHOWERS)
        95, 96, 99 -> WeatherConditionInfo("Thunderstorm", WeatherConditionKind.THUNDERSTORM)
        else -> WeatherConditionInfo("Mixed conditions", WeatherConditionKind.UNKNOWN)
    }
}
