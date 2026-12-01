package com.breathewise.app.repository

import com.breathewise.app.data.EnvironmentStore
import com.breathewise.app.data.model.UserSettings
import com.breathewise.app.data.model.AirQualityResponse
import com.breathewise.app.data.model.CurrentAirQuality
import com.breathewise.app.data.model.CurrentWeather
import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.HourlyAirQualityPoint
import com.breathewise.app.data.model.HourlyWeatherPoint
import com.breathewise.app.data.model.SavedLocation
import com.breathewise.app.data.model.WeatherResponse
import com.breathewise.app.data.remote.AirQualityApiService
import com.breathewise.app.data.remote.WeatherApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.LocalDateTime
import kotlin.math.roundToInt

sealed class RepositoryResult {
    data class Success(
        val snapshot: EnvironmentSnapshot,
        val fromCache: Boolean = false
    ) : RepositoryResult()

    data class Failure(
        val message: String,
        val isOffline: Boolean,
        val fallbackSnapshot: EnvironmentSnapshot?
    ) : RepositoryResult()
}

class EnvironmentRepository(
    private val airQualityApi: AirQualityApiService,
    private val weatherApi: WeatherApiService,
    private val preferencesStore: EnvironmentStore,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    val settingsFlow = preferencesStore.settingsFlow
    suspend fun saveSettings(settings: UserSettings) = preferencesStore.saveSettings(settings)

    val selectedLocationFlow: Flow<SavedLocation> = preferencesStore.selectedLocationFlow
    val customLocationsFlow: Flow<List<SavedLocation>> = preferencesStore.customLocationsFlow

    private var lastMemorySnapshot: EnvironmentSnapshot? = null

    suspend fun fetchEnvironment(
        location: SavedLocation,
        forceRefresh: Boolean = false
    ): RepositoryResult {
        val cachedSnapshot = lastMemorySnapshot?.takeIf { it.location == location }
            ?: preferencesStore.cachedSnapshotFlow.first()?.takeIf { it.location == location }

        val now = clockMillis()
        val cacheAge = cachedSnapshot?.let { now - it.fetchedAtEpochMillis }
        if (!forceRefresh && cachedSnapshot != null &&
            cacheAge != null && cacheAge in 0 until FRESHNESS_WINDOW_MS
        ) {
            return RepositoryResult.Success(snapshot = cachedSnapshot, fromCache = true)
        }

        return try {
            val snapshot = coroutineScope {
                val aqDeferred = async { captureApi {
                    airQualityApi.getAirQuality(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                } }
                val weatherDeferred = async { captureApi {
                    weatherApi.getWeatherForecast(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                } }
                val aq = aqDeferred.await()
                val weather = weatherDeferred.await()
                if (aq.isFailure && weather.isFailure) throw (aq.exceptionOrNull() ?: IOException("APIs unavailable"))
                val warnings = buildList {
                    if (aq.isFailure) add("Air quality API unavailable. Air values and activity suitability are unknown.")
                    if (weather.isFailure) add("Weather API unavailable. Weather values and activity suitability are unknown.")
                }
                mapResponsesToSnapshot(
                    location = location,
                    aqResponse = aq.getOrNull() ?: AirQualityResponse(),
                    weatherResponse = weather.getOrNull() ?: WeatherResponse(),
                    fetchedAtMillis = clockMillis()
                ).copy(sourceWarnings = warnings)
            }

            lastMemorySnapshot = snapshot
            val delivered = try {
                preferencesStore.saveCachedSnapshot(snapshot)
                snapshot
            } catch (e: CancellationException) {
                throw e
            } catch (_: IOException) {
                snapshot.copy(sourceWarnings = snapshot.sourceWarnings + "Device cache could not be saved; live values are still displayed.")
            }
            RepositoryResult.Success(snapshot = delivered, fromCache = false)
        } catch (e: CancellationException) {
            // Cancellation is control flow, not an API failure. Let ViewModel cancellation propagate.
            throw e
        } catch (e: Exception) {
            val (message, offline) = classifyException(e)
            RepositoryResult.Failure(
                message = message,
                isOffline = offline,
                fallbackSnapshot = cachedSnapshot
            )
        }
    }

    private suspend fun <T> captureApi(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun selectLocation(location: SavedLocation) {
        preferencesStore.saveSelectedLocation(location)
    }

    suspend fun saveCustomLocation(location: SavedLocation) {
        preferencesStore.saveCustomLocation(location)
    }

    suspend fun deleteCustomLocation(locationId: String) {
        preferencesStore.deleteCustomLocation(locationId)
    }

    internal fun mapResponsesToSnapshot(
        location: SavedLocation,
        aqResponse: AirQualityResponse,
        weatherResponse: WeatherResponse,
        fetchedAtMillis: Long
    ): EnvironmentSnapshot {
        val currentAqDto = aqResponse.current
        val currentWeatherDto = weatherResponse.current

        val aqHourlyPoints = buildHourlyAirQuality(aqResponse, currentAqDto?.time ?: currentWeatherDto?.time)
        val weatherHourlyPoints = buildHourlyWeather(weatherResponse, currentWeatherDto?.time ?: currentAqDto?.time)

        return EnvironmentSnapshot(
            location = location,
            fetchedAtEpochMillis = fetchedAtMillis,
            timezone = weatherResponse.timezone ?: aqResponse.timezone ?: "UTC",
            timezoneAbbreviation = weatherResponse.timezoneAbbreviation ?: aqResponse.timezoneAbbreviation ?: "",
            airQualityReferenceTime = currentAqDto?.time,
            weatherReferenceTime = currentWeatherDto?.time,
            currentAirQuality = CurrentAirQuality(
                usAqi = currentAqDto?.usAqi?.roundToInt(),
                europeanAqi = currentAqDto?.europeanAqi?.roundToInt(),
                pm25 = currentAqDto?.pm25,
                pm10 = currentAqDto?.pm10,
                ozone = currentAqDto?.ozone,
                pm25Unit = aqResponse.currentUnits?.pm25 ?: "μg/m³",
                pm10Unit = aqResponse.currentUnits?.pm10 ?: "μg/m³",
                ozoneUnit = aqResponse.currentUnits?.ozone ?: "μg/m³"
            ),
            currentWeather = CurrentWeather(
                temperatureC = currentWeatherDto?.temperature2m,
                humidityPercent = currentWeatherDto?.relativeHumidity2m?.roundToInt(),
                windSpeedKmh = currentWeatherDto?.windSpeed10m,
                precipitationMm = currentWeatherDto?.precipitation,
                weatherCode = currentWeatherDto?.weatherCode,
                temperatureUnit = weatherResponse.currentUnits?.temperature2m ?: "°C",
                humidityUnit = weatherResponse.currentUnits?.relativeHumidity2m ?: "%",
                windSpeedUnit = weatherResponse.currentUnits?.windSpeed10m ?: "km/h",
                precipitationUnit = weatherResponse.currentUnits?.precipitation ?: "mm"
            ),
            hourlyAirQuality = aqHourlyPoints,
            hourlyWeather = weatherHourlyPoints
        )
    }

    private fun buildHourlyAirQuality(
        response: AirQualityResponse,
        referenceTime: String?
    ): List<HourlyAirQualityPoint> {
        val hourly = response.hourly ?: return emptyList()
        val times = hourly.time
        val refDateTime = TimeFormatting.parseIsoLocalDateTime(referenceTime)

        val points = times.indices.map { i ->
            HourlyAirQualityPoint(
                isoTime = times[i],
                usAqi = hourly.usAqi.getOrNull(i)?.roundToInt(),
                europeanAqi = hourly.europeanAqi.getOrNull(i)?.roundToInt(),
                pm25 = hourly.pm25.getOrNull(i),
                pm10 = hourly.pm10.getOrNull(i),
                ozone = hourly.ozone.getOrNull(i)
            )
        }

        return sliceFromReference(points, refDateTime) { it.isoTime }.take(24)
    }

    private fun buildHourlyWeather(
        response: WeatherResponse,
        referenceTime: String?
    ): List<HourlyWeatherPoint> {
        val hourly = response.hourly ?: return emptyList()
        val times = hourly.time
        val refDateTime = TimeFormatting.parseIsoLocalDateTime(referenceTime)

        val points = times.indices.map { i ->
            HourlyWeatherPoint(
                isoTime = times[i],
                temperatureC = hourly.temperature2m.getOrNull(i),
                humidityPercent = hourly.relativeHumidity2m.getOrNull(i)?.roundToInt(),
                windSpeedKmh = hourly.windSpeed10m.getOrNull(i),
                precipitationMm = hourly.precipitation.getOrNull(i),
                precipitationProbabilityPercent = hourly.precipitationProbability.getOrNull(i)?.roundToInt(),
                weatherCode = hourly.weatherCode.getOrNull(i)
            )
        }

        return sliceFromReference(points, refDateTime) { it.isoTime }.take(24)
    }

    private fun <T> sliceFromReference(
        items: List<T>,
        refDateTime: LocalDateTime?,
        timeSelector: (T) -> String
    ): List<T> {
        if (refDateTime == null) return items
        val startIndex = items.indexOfFirst { item ->
            val dt = TimeFormatting.parseIsoLocalDateTime(timeSelector(item))
            dt != null && !dt.isBefore(refDateTime.withMinute(0))
        }
        return if (startIndex >= 0) items.drop(startIndex) else emptyList()
    }

    private fun classifyException(e: Exception): Pair<String, Boolean> = when (e) {
        is UnknownHostException ->
            "No internet connection detected. Please check Wi-Fi or mobile data." to true
        is SocketTimeoutException ->
            "Connection to Open-Meteo timed out. Please try again." to true
        is IOException ->
            "Network error while contacting Open-Meteo: ${e.localizedMessage ?: "Connection failed"}" to true
        is HttpException ->
            "Open-Meteo API returned HTTP ${e.code()}. Please verify coordinates or retry shortly." to false
        is SerializationException ->
            "Received an unexpected JSON response format from Open-Meteo." to false
        else ->
            "Unable to load environmental data: ${e.localizedMessage ?: "Unexpected error"}" to false
    }

    companion object {
        private const val FRESHNESS_WINDOW_MS = 5 * 60 * 1000L
    }
}
