package com.breathewise.app

import android.os.Bundle
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.breathewise.app.ui.BreatheWiseApp
import com.breathewise.app.ui.theme.BreatheWiseTheme
import com.breathewise.app.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as BreatheWiseApplication).container

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                    factory = MainViewModel.factory(
                        repository = appContainer.environmentRepository,
                        advisorEngine = appContainer.activityAdvisorEngine
                    )
                )
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val dark = if (uiState.settings.followSystemTheme) isSystemInDarkTheme() else uiState.settings.darkTheme
            BreatheWiseTheme(darkTheme = dark) {
                BreatheWiseApp(viewModel = mainViewModel)
            }
        }
    }
}
