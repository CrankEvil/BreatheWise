package com.breathewise.app.data

import android.content.Context
import com.breathewise.app.data.remote.NetworkClient
import com.breathewise.app.repository.ActivityAdvisorEngine
import com.breathewise.app.repository.EnvironmentRepository

class AppContainer(context: Context) {
    private val preferencesDataStore = UserPreferencesDataStore(
        context = context.applicationContext,
        json = NetworkClient.json
    )

    val environmentRepository = EnvironmentRepository(
        airQualityApi = NetworkClient.airQualityApiService,
        weatherApi = NetworkClient.weatherApiService,
        preferencesStore = preferencesDataStore
    )

    val activityAdvisorEngine = ActivityAdvisorEngine()
}
