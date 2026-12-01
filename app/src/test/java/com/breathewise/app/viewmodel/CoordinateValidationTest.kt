package com.breathewise.app.viewmodel

import com.breathewise.app.data.model.LocationValidator
import org.junit.Assert.*
import org.junit.Test

/** Exercises the production validator rather than a copied test-only algorithm. */
class CoordinateValidationTest {
    @Test fun acceptsValidKoreanAndNegativeCoordinates() {
        assertNull(LocationValidator.validate("UNIST", "35.5736", "129.1897"))
        assertNull(LocationValidator.validate("London", "51.5072", "-0.1276"))
        assertNull(LocationValidator.validate("Boundary", "-90", "180"))
    }
    @Test fun rejectsEmptyNamesAndInvalidNumbers() {
        assertNotNull(LocationValidator.validate(" ", "35.5", "129.3"))
        assertNotNull(LocationValidator.validate("Test", "abc", "129.3"))
        assertNotNull(LocationValidator.validate("Test", "95", "129.3"))
        assertNotNull(LocationValidator.validate("Test", "35.5", "-185"))
    }
    @Test fun rejectsNaNAndInfinityFromPastedInput() {
        for (bad in listOf("NaN", "Infinity", "-Infinity", "1e999")) {
            assertNotNull("latitude: $bad", LocationValidator.validate("Test", bad, "129"))
            assertNotNull("longitude: $bad", LocationValidator.validate("Test", "35", bad))
        }
    }
    @Test fun trimsInputAndLimitsLabelLength() {
        assertNull(LocationValidator.validate(" Campus ", " 35.5 ", " 129.3 "))
        assertNotNull(LocationValidator.validate("x".repeat(61), "35.5", "129.3"))
    }
}
