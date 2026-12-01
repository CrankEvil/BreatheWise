package com.breathewise.app.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AirQualityResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    @SerialName("timezone_abbreviation")
    val timezoneAbbreviation: String? = null,
    val elevation: Double? = null,
    @SerialName("current_units")
    val currentUnits: AirQualityUnitsDto? = null,
    val current: CurrentAirQualityDto? = null,
    @SerialName("hourly_units")
    val hourlyUnits: AirQualityUnitsDto? = null,
    val hourly: HourlyAirQualityDto? = null
)

@Serializable
data class AirQualityUnitsDto(
    @SerialName("us_aqi")
    val usAqi: String? = null,
    @SerialName("european_aqi")
    val europeanAqi: String? = null,
    @SerialName("pm2_5")
    val pm25: String? = null,
    val pm10: String? = null,
    val ozone: String? = null
)

@Serializable
data class CurrentAirQualityDto(
    val time: String? = null,
    @SerialName("us_aqi")
    val usAqi: Double? = null,
    @SerialName("european_aqi")
    val europeanAqi: Double? = null,
    @SerialName("pm2_5")
    val pm25: Double? = null,
    val pm10: Double? = null,
    val ozone: Double? = null
)

@Serializable
data class HourlyAirQualityDto(
    val time: List<String> = emptyList(),
    @SerialName("us_aqi")
    val usAqi: List<Double?> = emptyList(),
    @SerialName("european_aqi")
    val europeanAqi: List<Double?> = emptyList(),
    @SerialName("pm2_5")
    val pm25: List<Double?> = emptyList(),
    val pm10: List<Double?> = emptyList(),
    val ozone: List<Double?> = emptyList()
)

@Serializable
data class WeatherResponse(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timezone: String? = null,
    @SerialName("timezone_abbreviation")
    val timezoneAbbreviation: String? = null,
    val elevation: Double? = null,
    @SerialName("current_units")
    val currentUnits: WeatherUnitsDto? = null,
    val current: CurrentWeatherDto? = null,
    @SerialName("hourly_units")
    val hourlyUnits: WeatherUnitsDto? = null,
    val hourly: HourlyWeatherDto? = null
)

@Serializable
data class WeatherUnitsDto(
    @SerialName("temperature_2m")
    val temperature2m: String? = null,
    @SerialName("relative_humidity_2m")
    val relativeHumidity2m: String? = null,
    @SerialName("wind_speed_10m")
    val windSpeed10m: String? = null,
    val precipitation: String? = null,
    @SerialName("precipitation_probability")
    val precipitationProbability: String? = null,
    @SerialName("weather_code")
    val weatherCode: String? = null
)

@Serializable
data class CurrentWeatherDto(
    val time: String? = null,
    @SerialName("temperature_2m")
    val temperature2m: Double? = null,
    @SerialName("relative_humidity_2m")
    val relativeHumidity2m: Double? = null,
    @SerialName("wind_speed_10m")
    val windSpeed10m: Double? = null,
    val precipitation: Double? = null,
    @SerialName("weather_code")
    val weatherCode: Int? = null
)

@Serializable
data class HourlyWeatherDto(
    val time: List<String> = emptyList(),
    @SerialName("temperature_2m")
    val temperature2m: List<Double?> = emptyList(),
    @SerialName("relative_humidity_2m")
    val relativeHumidity2m: List<Double?> = emptyList(),
    @SerialName("wind_speed_10m")
    val windSpeed10m: List<Double?> = emptyList(),
    val precipitation: List<Double?> = emptyList(),
    @SerialName("precipitation_probability")
    val precipitationProbability: List<Double?> = emptyList(),
    @SerialName("weather_code")
    val weatherCode: List<Int?> = emptyList()
)
