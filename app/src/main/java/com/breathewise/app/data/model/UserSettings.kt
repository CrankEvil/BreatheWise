package com.breathewise.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class UserSettings(
    val followSystemTheme: Boolean = true,
    val darkTheme: Boolean = false
)

/** Shared by the real form and its unit tests; rejects NaN/Infinity and unbounded labels. */
object LocationValidator {
    fun validate(name: String, latitude: String, longitude: String): String? {
        if (name.trim().isEmpty()) return "Please enter a location name."
        if (name.trim().length > 60) return "Use a location name of 60 characters or fewer."
        val lat = latitude.trim().toDoubleOrNull()
            ?: return "Latitude must be a valid decimal number."
        val lon = longitude.trim().toDoubleOrNull()
            ?: return "Longitude must be a valid decimal number."
        if (!lat.isFinite() || lat !in -90.0..90.0) return "Latitude must be between -90.0 and 90.0."
        if (!lon.isFinite() || lon !in -180.0..180.0) return "Longitude must be between -180.0 and 180.0."
        return null
    }
}

/** Extension property used by sharing and the app, without changing SavedLocation's schema. */
val SavedLocation.coordinateLabel: String
    get() = java.lang.String.format(java.util.Locale.US, "%.4f, %.4f", latitude, longitude)
