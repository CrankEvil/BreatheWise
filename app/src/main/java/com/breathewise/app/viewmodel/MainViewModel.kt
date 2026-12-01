package com.breathewise.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.breathewise.app.data.model.LocationValidator
import com.breathewise.app.data.model.MainUiState
import com.breathewise.app.data.model.SavedLocation
import com.breathewise.app.data.model.UserSettings
import com.breathewise.app.repository.ActivityAdvisorEngine
import com.breathewise.app.repository.EnvironmentRepository
import com.breathewise.app.repository.RepositoryResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: EnvironmentRepository,
    private val advisorEngine: ActivityAdvisorEngine
) : ViewModel() {
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
    private var activeLoadJob: Job? = null

    init {
        viewModelScope.launch {
            repository.customLocationsFlow.collectLatest { locations ->
                _uiState.update { it.copy(customLocations = locations) }
            }
        }
        viewModelScope.launch {
            repository.settingsFlow.collectLatest { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            repository.selectedLocationFlow.collectLatest { location ->
                val changed = _uiState.value.selectedLocation != location
                _uiState.update {
                    it.copy(
                        selectedLocation = location,
                        snapshot = if (changed) null else it.snapshot,
                        advisorReport = if (changed) null else it.advisorReport,
                        errorMessage = null
                    )
                }
                loadForLocation(location, forceRefresh = false)
            }
        }
    }

    fun refresh() = loadForLocation(_uiState.value.selectedLocation, forceRefresh = true)

    fun saveSettings(settings: UserSettings) {
        viewModelScope.launch {
            try {
                repository.saveSettings(settings)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(storageError = "Could not save appearance settings. Please retry.") }
            }
        }
    }

    fun dismissStorageError() = _uiState.update { it.copy(storageError = null) }

    fun selectLocation(location: SavedLocation, onSaved: () -> Unit = {}) {
        persistLocation(onSaved) {
            if (location == _uiState.value.selectedLocation) refresh()
            else repository.selectLocation(location)
        }
    }

    /** Validation is synchronous; navigation runs only AFTER DataStore commits successfully. */
    fun addCustomLocation(
        nameInput: String,
        latInput: String,
        lonInput: String,
        onSaved: () -> Unit = {}
    ): String? {
        LocationValidator.validate(nameInput, latInput, lonInput)?.let { return it }
        val lat = latInput.trim().toDouble()
        val lon = lonInput.trim().toDouble()
        val location = SavedLocation(
            id = "custom_${lat}_${lon}", name = nameInput.trim(),
            region = "Custom Coordinates", latitude = lat, longitude = lon, isCustom = true
        )
        persistLocation(onSaved) { repository.saveCustomLocation(location) }
        return null
    }

    fun deleteCustomLocation(locationId: String) {
        persistLocation { repository.deleteCustomLocation(locationId) }
    }

    private fun persistLocation(onSaved: () -> Unit = {}, action: suspend () -> Unit) {
        if (_uiState.value.isSavingLocation) return
        _uiState.update { it.copy(isSavingLocation = true, storageError = null) }
        viewModelScope.launch {
            try {
                action()
                onSaved()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(storageError = "Location could not be saved. Your input has been kept; please retry.") }
            } finally {
                _uiState.update { it.copy(isSavingLocation = false) }
            }
        }
    }

    private fun loadForLocation(location: SavedLocation, forceRefresh: Boolean) {
        activeLoadJob?.cancel()
        activeLoadJob = viewModelScope.launch {
            val existing = _uiState.value.snapshot?.location == location
            _uiState.update {
                it.copy(isInitialLoading = !existing, isRefreshing = existing || forceRefresh, errorMessage = null)
            }
            when (val result = repository.fetchEnvironment(location, forceRefresh)) {
                is RepositoryResult.Success -> _uiState.update {
                    it.copy(
                        isInitialLoading = false, isRefreshing = false,
                        snapshot = result.snapshot, advisorReport = advisorEngine.analyze(result.snapshot),
                        isShowingCachedData = result.fromCache, errorMessage = null, isOfflineError = false
                    )
                }
                is RepositoryResult.Failure -> _uiState.update {
                    it.copy(
                        isInitialLoading = false, isRefreshing = false, snapshot = result.fallbackSnapshot,
                        advisorReport = result.fallbackSnapshot?.let(advisorEngine::analyze),
                        isShowingCachedData = result.fallbackSnapshot != null,
                        errorMessage = result.message, isOfflineError = result.isOffline
                    )
                }
            }
        }
    }

    companion object {
        fun factory(repository: EnvironmentRepository, advisorEngine: ActivityAdvisorEngine): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(MainViewModel::class.java))
                    return MainViewModel(repository, advisorEngine) as T
                }
            }
    }
}
