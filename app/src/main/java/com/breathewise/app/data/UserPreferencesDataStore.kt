package com.breathewise.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.PresetLocations
import com.breathewise.app.data.model.UserSettings
import com.breathewise.app.data.model.SavedLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.breatheWiseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "breathewise_preferences"
)

class UserPreferencesDataStore(
    private val context: Context,
    private val json: Json
) : EnvironmentStore {
    private object Keys {
        val selectedLocation = stringPreferencesKey("selected_location_json")
        val customLocations = stringPreferencesKey("custom_locations_json")
        val settings = stringPreferencesKey("settings_json")
        val cachedSnapshot = stringPreferencesKey("cached_snapshot_json")
    }

    override val selectedLocationFlow: Flow<SavedLocation> = context.breatheWiseDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            prefs[Keys.selectedLocation]?.let { raw ->
                runCatching { json.decodeFromString<SavedLocation>(raw) }.getOrNull()
            } ?: PresetLocations.ulsan
        }

    override val customLocationsFlow: Flow<List<SavedLocation>> = context.breatheWiseDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            prefs[Keys.customLocations]?.let { raw ->
                runCatching { json.decodeFromString<List<SavedLocation>>(raw) }.getOrNull()
            } ?: emptyList()
        }

    override val cachedSnapshotFlow: Flow<EnvironmentSnapshot?> = context.breatheWiseDataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            prefs[Keys.cachedSnapshot]?.let { raw ->
                runCatching { json.decodeFromString<EnvironmentSnapshot>(raw) }.getOrNull()
            }
        }

    override val settingsFlow: Flow<UserSettings> = context.breatheWiseDataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { prefs ->
            prefs[Keys.settings]?.let { raw ->
                runCatching { json.decodeFromString<UserSettings>(raw) }.getOrNull()
            } ?: UserSettings()
        }

    override suspend fun saveSettings(settings: UserSettings) {
        context.breatheWiseDataStore.edit { it[Keys.settings] = json.encodeToString(settings) }
    }

    override suspend fun saveSelectedLocation(location: SavedLocation) {
        context.breatheWiseDataStore.edit { prefs ->
            prefs[Keys.selectedLocation] = json.encodeToString(location)
        }
    }

    override suspend fun saveCustomLocation(location: SavedLocation) {
        context.breatheWiseDataStore.edit { prefs ->
            val current = prefs[Keys.customLocations]?.let { raw ->
                runCatching { json.decodeFromString<List<SavedLocation>>(raw) }.getOrNull()
            } ?: emptyList()

            val updated = (listOf(location) + current.filterNot { it.id == location.id }).take(10)
            prefs[Keys.customLocations] = json.encodeToString(updated)
            prefs[Keys.selectedLocation] = json.encodeToString(location)
        }
    }

    override suspend fun deleteCustomLocation(locationId: String) {
        context.breatheWiseDataStore.edit { prefs ->
            val current = prefs[Keys.customLocations]?.let { raw ->
                runCatching { json.decodeFromString<List<SavedLocation>>(raw) }.getOrNull()
            } ?: emptyList()

            val updated = current.filterNot { it.id == locationId }
            prefs[Keys.customLocations] = json.encodeToString(updated)

            val selected = prefs[Keys.selectedLocation]?.let { raw ->
                runCatching { json.decodeFromString<SavedLocation>(raw) }.getOrNull()
            }
            if (selected?.id == locationId) {
                prefs[Keys.selectedLocation] = json.encodeToString(PresetLocations.ulsan)
            }
        }
    }

    override suspend fun saveCachedSnapshot(snapshot: EnvironmentSnapshot) {
        context.breatheWiseDataStore.edit { prefs ->
            prefs[Keys.cachedSnapshot] = json.encodeToString(snapshot)
        }
    }
}
