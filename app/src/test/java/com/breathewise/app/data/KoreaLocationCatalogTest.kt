package com.breathewise.app.data

import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Real shipped catalog, not a short mock city list. */
class KoreaLocationCatalogTest {
    companion object {
        private val places by lazy {
            KoreaLocationCatalog.parse(File("src/main/assets/korea_places.tsv").reader(Charsets.UTF_8))
        }
    }
    @Test fun fullCatalogHasUniqueIdsAndAll17Regions() {
        assertEquals(69_437, places.size)
        assertEquals(places.size, places.map { it.id }.toSet().size)
        assertEquals(KoreaLocationCatalog.regions.map { it.code }.toSet(), places.map { it.regionCode }.toSet())
        assertTrue(places.all { it.latitude.isFinite() && it.longitude.isFinite() })
        assertTrue(places.all { it.latitude in 32.0..39.5 && it.longitude in 124.0..132.0 })
    }
    @Test fun koreanAndEnglishFindSameUlsan() {
        val en = KoreaLocationCatalog.search(places, "Ulsan", "21").first()
        val ko = KoreaLocationCatalog.search(places, "울산", "21").first()
        assertEquals("1833747", en.id)
        assertEquals(en.id, ko.id)
        assertEquals(35.53917, en.latitude, 0.00001)
    }
    @Test fun majorCitiesBeyondOldPresetsArePresent() {
        listOf("수원", "김해", "강릉", "전주", "청주", "목포", "여수", "춘천", "창원", "포항", "대전", "세종").forEach { name ->
            assertTrue("Missing $name", KoreaLocationCatalog.search(places, name, null).isNotEmpty())
        }
    }
    @Test fun provinceFilterNeverLeaksOtherRegions() {
        KoreaLocationCatalog.regions.forEach { region ->
            val matches = KoreaLocationCatalog.search(places, "", region.code)
            assertTrue(matches.isNotEmpty())
            assertTrue(matches.all { it.regionCode == region.code })
        }
    }
    @Test fun englishSearchIsCaseAccentSpacingAndPunctuationInsensitive() {
        val normal = KoreaLocationCatalog.search(places, "Seoul", "11").first().id
        assertEquals(normal, KoreaLocationCatalog.search(places, "  SÉ-OU L ", "11").first().id)
        assertEquals(KoreaLocationCatalog.normalize("울산"), KoreaLocationCatalog.normalize(" 울 산 "))
    }
    @Test fun noResultsIsEmptyAndAllResultsRemainReachable() {
        assertTrue(KoreaLocationCatalog.search(places, "NoSuchPlaceXYZ123", null).isEmpty())
        assertEquals(places.size, KoreaLocationCatalog.search(places, "", null).size)
    }
    @Test fun savedLocationRetainsStableIdCoordinatesAndRegion() {
        val place = KoreaLocationCatalog.search(places, "강릉", "06").first()
        val saved = place.savedLocation()
        assertEquals("geonames_${place.id}", saved.id)
        assertEquals(place.latitude, saved.latitude, 0.0)
        assertEquals(place.longitude, saved.longitude, 0.0)
        assertTrue(saved.region.contains("Gangwon"))
        assertFalse(saved.isCustom)
    }
    @Test(expected = IllegalArgumentException::class) fun malformedRowIsRejected() {
        KoreaLocationCatalog.parse("1\tBroken".reader())
    }
    @Test(expected = IllegalArgumentException::class) fun nonFiniteCoordinatesAreRejected() {
        KoreaLocationCatalog.parse("1\tTest\t테스트\t21\tPPL\t0\tNaN\t129.0\tTest".reader())
    }
}
