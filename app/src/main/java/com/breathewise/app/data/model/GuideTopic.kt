package com.breathewise.app.data.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.breathewise.app.R

/** Immutable resource-backed data, like the course's Affirmations / Courses data sources. */
data class GuideTopic(
    val id: String,
    @StringRes val title: Int,
    @StringRes val summary: Int,
    @StringRes val body: Int,
    @DrawableRes val image: Int
)

object GuideDataSource {
    val topics = listOf(
        GuideTopic("aqi", R.string.guide_aqi, R.string.guide_aqi_summary, R.string.guide_aqi_body, R.drawable.guide_air),
        GuideTopic("particles", R.string.guide_particles, R.string.guide_particles_summary, R.string.guide_particles_body, R.drawable.guide_particles),
        GuideTopic("ozone", R.string.guide_ozone, R.string.guide_ozone_summary, R.string.guide_ozone_body, R.drawable.guide_sun),
        GuideTopic("weather", R.string.guide_weather, R.string.guide_weather_summary, R.string.guide_weather_body, R.drawable.guide_weather),
        GuideTopic("forecast", R.string.guide_forecast, R.string.guide_forecast_summary, R.string.guide_forecast_body, R.drawable.guide_forecast),
        GuideTopic("cache", R.string.guide_cache, R.string.guide_cache_summary, R.string.guide_cache_body, R.drawable.guide_cache)
    )
}
