package com.breathewise.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performClick
import com.breathewise.app.data.model.UserSettings
import com.breathewise.app.ui.screens.FieldGuideScreen
import com.breathewise.app.ui.screens.SettingsScreen
import com.breathewise.app.ui.theme.BreatheWiseTheme
import org.junit.Rule
import org.junit.Test

/** Local-only Compose checks; no live API dependency. Run on an emulator/device. */
class LocalScreensTest {
    @get:Rule val compose = createComposeRule()

    @Test fun fieldGuideOpensTopicAndWrapsPrevious() {
        compose.setContent { BreatheWiseTheme { FieldGuideScreen() } }
        compose.onNodeWithText("Understanding AQI").performClick()
        compose.onNodeWithText("Topic 1 of 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Previous").performScrollTo().performClick()
        compose.onNodeWithText("Topic 6 of 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Next").performScrollTo().performClick()
        compose.onNodeWithText("Topic 1 of 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("All topics").performScrollTo().performClick()
        compose.onNodeWithText("PM2.5 & PM10").assertIsDisplayed()
    }

    @Test fun manualDarkModeIsEnabledOnlyWhenNotFollowingSystem() {
        compose.setContent {
            var settings by remember { mutableStateOf(UserSettings()) }
            BreatheWiseTheme { SettingsScreen(settings, { settings = it }) }
        }
        compose.onNodeWithContentDescription("Follow system theme").assertIsOn()
        compose.onNodeWithContentDescription("Dark theme").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Follow system theme").performClick()
        compose.onNodeWithContentDescription("Follow system theme").assertIsOff()
        compose.onNodeWithContentDescription("Dark theme").performClick()
        compose.onNodeWithContentDescription("Dark theme").assertIsOn()
    }
}
