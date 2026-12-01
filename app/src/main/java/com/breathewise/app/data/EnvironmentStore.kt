package com.breathewise.app.data

import com.breathewise.app.data.model.EnvironmentSnapshot
import com.breathewise.app.data.model.SavedLocation
import com.breathewise.app.data.model.UserSettings
import kotlinx.coroutines.flow.Flow

/** Data-layer boundary: production uses DataStore, unit tests use an in-memory fake. */
interface EnvironmentStore {
    val selectedLocationFlow: Flow<SavedLocation>
    val customLocationsFlow: Flow<List<SavedLocation>>
    val cachedSnapshotFlow: Flow<EnvironmentSnapshot?>
    val settingsFlow: Flow<UserSettings>
    suspend fun saveSelectedLocation(location: SavedLocation)
    suspend fun saveCustomLocation(location: SavedLocation)
    suspend fun deleteCustomLocation(locationId: String)
    suspend fun saveCachedSnapshot(snapshot: EnvironmentSnapshot)
    suspend fun saveSettings(settings: UserSettings)
}
