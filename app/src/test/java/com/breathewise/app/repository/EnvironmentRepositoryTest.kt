package com.breathewise.app.repository

import com.breathewise.app.data.EnvironmentStore
import com.breathewise.app.data.model.*
import com.breathewise.app.data.remote.AirQualityApiService
import com.breathewise.app.data.remote.WeatherApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class EnvironmentRepositoryTest {
    private val now = 1_800_000_000_000L
    private val store = FakeStore()
    private val air = FakeAir()
    private val weather = FakeWeather()
    private val repository = EnvironmentRepository(air, weather, store) { now }

    @Test fun freshCacheAvoidsRequestsAndIsLabeledCached() = runTest {
        val cached = snapshot()
        store.cachedSnapshotFlow.value = cached
        val result = repository.fetchEnvironment(PresetLocations.ulsan) as RepositoryResult.Success
        assertTrue(result.fromCache)
        assertEquals(0, air.calls)
        assertEquals(cached, result.snapshot)
    }

    @Test fun manualRefreshBypassesFreshCache() = runTest {
        store.cachedSnapshotFlow.value = snapshot()
        val result = repository.fetchEnvironment(PresetLocations.ulsan, true) as RepositoryResult.Success
        assertFalse(result.fromCache)
        assertEquals(1, air.calls)
        assertEquals(1, weather.calls)
        assertEquals(now, result.snapshot.fetchedAtEpochMillis)
    }

    @Test fun partialSuccessKeepsOnlyFreshAirAndWarnsAboutMissingWeather() = runTest {
        weather.failure = IOException("offline")
        val result = repository.fetchEnvironment(PresetLocations.ulsan, true) as RepositoryResult.Success
        assertEquals(45, result.snapshot.currentAirQuality.usAqi)
        assertNull(result.snapshot.currentWeather.temperatureC)
        assertTrue(result.snapshot.sourceWarnings.any { it.contains("Weather API") })
    }

    @Test fun partialWeatherDoesNotInventAirQuality() = runTest {
        air.failure = IOException("offline")
        val result = repository.fetchEnvironment(PresetLocations.ulsan, true) as RepositoryResult.Success
        assertNull(result.snapshot.currentAirQuality.usAqi)
        assertEquals(20.0, result.snapshot.currentWeather.temperatureC)
        assertEquals(SuitabilityLevel.UNAVAILABLE, ActivityAdvisorEngine { now }.analyze(result.snapshot).overallSuitability)
    }

    @Test fun bothApisFailWithMatchingCacheReturnsHistoricalFallback() = runTest {
        val cached = snapshot().copy(fetchedAtEpochMillis = now - 900_000)
        store.cachedSnapshotFlow.value = cached
        air.failure = IOException("offline")
        weather.failure = IOException("offline")
        val result = repository.fetchEnvironment(PresetLocations.ulsan, true) as RepositoryResult.Failure
        assertEquals(cached, result.fallbackSnapshot)
        assertTrue(result.isOffline)
    }

    @Test fun cacheForDifferentCityIsNeverReturned() = runTest {
        store.cachedSnapshotFlow.value = snapshot()
        air.failure = IOException("offline")
        weather.failure = IOException("offline")
        val result = repository.fetchEnvironment(PresetLocations.defaults[1], true) as RepositoryResult.Failure
        assertNull(result.fallbackSnapshot)
    }

    @Test fun cancellationPropagatesInsteadOfBecomingANetworkError() = runTest {
        air.failure = CancellationException("obsolete request")
        try {
            repository.fetchEnvironment(PresetLocations.ulsan, true)
            fail("Cancellation must be rethrown")
        } catch (_: CancellationException) { /* expected */ }
    }

    @Test fun cacheWriteFailureDoesNotHideLiveResponse() = runTest {
        store.failWrite = true
        val result = repository.fetchEnvironment(PresetLocations.ulsan, true) as RepositoryResult.Success
        assertEquals(45, result.snapshot.currentAirQuality.usAqi)
        assertTrue(result.snapshot.sourceWarnings.any { it.contains("cache") })
    }

    @Test fun mismatchedHourlyArraysPreserveMissingValues() {
        val response = AirQualityResponse(current = CurrentAirQualityDto(time = "2026-11-28T10:00"),
            hourly = HourlyAirQualityDto(time = listOf("2026-11-28T10:00", "2026-11-28T11:00"), usAqi = listOf(42.0)))
        val mapped = repository.mapResponsesToSnapshot(PresetLocations.ulsan, response, WeatherResponse(), now)
        assertEquals(2, mapped.hourlyAirQuality.size)
        assertNull(mapped.hourlyAirQuality[1].usAqi)
    }

    @Test fun exhaustedForecastDoesNotWrapBackToYesterday() {
        val response = AirQualityResponse(current = CurrentAirQualityDto(time = "2026-11-29T10:00"),
            hourly = HourlyAirQualityDto(time = listOf("2026-11-28T10:00"), usAqi = listOf(42.0)))
        val mapped = repository.mapResponsesToSnapshot(PresetLocations.ulsan, response, WeatherResponse(), now)
        assertTrue(mapped.hourlyAirQuality.isEmpty())
    }

    private fun snapshot() = repository.mapResponsesToSnapshot(PresetLocations.ulsan, air.response, weather.response, now)
}

private class FakeStore : EnvironmentStore {
    override val selectedLocationFlow = MutableStateFlow(PresetLocations.ulsan)
    override val customLocationsFlow = MutableStateFlow<List<SavedLocation>>(emptyList())
    override val cachedSnapshotFlow = MutableStateFlow<EnvironmentSnapshot?>(null)
    override val settingsFlow = MutableStateFlow(UserSettings())
    var failWrite = false
    override suspend fun saveSelectedLocation(location: SavedLocation) { selectedLocationFlow.value = location }
    override suspend fun saveCustomLocation(location: SavedLocation) { customLocationsFlow.value += location }
    override suspend fun deleteCustomLocation(locationId: String) { customLocationsFlow.value = customLocationsFlow.value.filterNot { it.id == locationId } }
    override suspend fun saveSettings(settings: UserSettings) { settingsFlow.value = settings }
    override suspend fun saveCachedSnapshot(snapshot: EnvironmentSnapshot) {
        if (failWrite) throw IOException("disk unavailable")
        cachedSnapshotFlow.value = snapshot
    }
}

private class FakeAir : AirQualityApiService {
    var calls = 0
    var failure: Exception? = null
    val response = AirQualityResponse(timezone = "Asia/Seoul", current = CurrentAirQualityDto(time = "2026-11-28T10:00", usAqi = 45.0, pm25 = 10.0))
    override suspend fun getAirQuality(latitude: Double, longitude: Double, current: String, hourly: String, timezone: String, forecastDays: Int): AirQualityResponse {
        calls++
        failure?.let { throw it }
        return response
    }
}

private class FakeWeather : WeatherApiService {
    var calls = 0
    var failure: Exception? = null
    val response = WeatherResponse(timezone = "Asia/Seoul", current = CurrentWeatherDto(time = "2026-11-28T10:00", temperature2m = 20.0, windSpeed10m = 8.0, precipitation = 0.0))
    override suspend fun getWeatherForecast(latitude: Double, longitude: Double, current: String, hourly: String, timezone: String, forecastDays: Int): WeatherResponse {
        calls++
        failure?.let { throw it }
        return response
    }
}
