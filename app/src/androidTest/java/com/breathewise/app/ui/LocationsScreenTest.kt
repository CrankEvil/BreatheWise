package com.breathewise.app.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.breathewise.app.data.model.MainUiState
import com.breathewise.app.data.model.SavedLocation
import com.breathewise.app.ui.screens.LocationsScreen
import com.breathewise.app.ui.theme.BreatheWiseTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

/** Native interaction checks. Must be executed on an Android device/emulator. */
class LocationsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun provinceDropdownIncludesKoreanLabels() {
        compose.setContent { BreatheWiseTheme { LocationsScreen(MainUiState(), {}, { _,_,_ -> null }, {}) } }
        compose.onNodeWithContentDescription("Open province dropdown").performScrollTo().performClick()
        compose.onNodeWithText("Seoul · 서울특별시").assertIsDisplayed().performClick()
        compose.onNodeWithText("Seoul · 서울특별시").assertIsDisplayed()
    }

    @Test fun offlineKoreanSearchReturnsSelectableUlsan() {
        var selected: SavedLocation? = null
        compose.setContent { BreatheWiseTheme { LocationsScreen(MainUiState(), { selected = it }, { _,_,_ -> null }, {}) } }
        compose.onNodeWithText("Search city, town or neighborhood").performScrollTo()
        compose.waitUntil(40_000) {
            !compose.onNodeWithText("Search city, town or neighborhood").fetchSemanticsNode().config
                .contains(androidx.compose.ui.semantics.SemanticsProperties.Disabled)
        }
        compose.onNodeWithText("Search city, town or neighborhood").performClick()
        compose.onNodeWithText("Search English or 한국어").performTextInput("울산")
        compose.waitUntil(20_000) { compose.onAllNodesWithText("Ulsan · 울산").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Ulsan · 울산").performClick()
        compose.runOnIdle {
            assertEquals("geonames_1833747", selected?.id)
            assertEquals(35.53917, selected!!.latitude, 0.00001)
        }
    }

    @Test fun manualEntryKeepsValidationVisible() {
        compose.setContent { BreatheWiseTheme {
            LocationsScreen(MainUiState(), {}, { _,_,_ -> "Please enter a location name." }, {})
        } }
        compose.onNodeWithText("Add place").performScrollTo().performClick()
        compose.onNodeWithText("Save and use this place").performScrollTo().performClick()
        compose.onNodeWithText("Please enter a location name.").performScrollTo().assertIsDisplayed()
    }
}
