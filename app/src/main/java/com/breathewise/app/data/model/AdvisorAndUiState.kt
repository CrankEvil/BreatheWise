package com.breathewise.app.data.model

enum class ActivityType(val title: String) {
    WALKING("Walking"),
    JOGGING("Jogging"),
    CYCLING("Cycling"),
    GENERAL_OUTDOORS("General Outdoors")
}

enum class SuitabilityLevel(val label: String) {
    RECOMMENDED("Suitable"),
    CAUTION("Use Caution"),
    LIMIT("Limit Activity"),
    UNAVAILABLE("Insufficient Data")
}

data class ActivityGuidance(
    val activity: ActivityType,
    val suitability: SuitabilityLevel,
    val summary: String,
    val reasons: List<String>
)

data class BestTimeWindow(
    val startIsoTime: String,
    val endIsoTime: String,
    val displayRange: String,
    val reason: String
)

data class ActivityAdvisorReport(
    val overallSuitability: SuitabilityLevel,
    val headline: String,
    val recommendations: List<ActivityGuidance>,
    val bestWindow: BestTimeWindow?,
    val disclaimer: String
)

data class MainUiState(
    val isInitialLoading: Boolean = true,
    val settings: UserSettings = UserSettings(),
    val isSavingLocation: Boolean = false,
    val storageError: String? = null,
    val isRefreshing: Boolean = false,
    val selectedLocation: SavedLocation = PresetLocations.ulsan,
    val customLocations: List<SavedLocation> = emptyList(),
    val snapshot: EnvironmentSnapshot? = null,
    val advisorReport: ActivityAdvisorReport? = null,
    val isShowingCachedData: Boolean = false,
    val errorMessage: String? = null,
    val isOfflineError: Boolean = false
)
