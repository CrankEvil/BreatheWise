package com.breathewise.app.data

import com.breathewise.app.data.model.SavedLocation
import java.io.Reader
import java.text.Normalizer
import java.util.Locale

data class KoreaRegion(val code: String, val name: String, val korean: String) {
    val label: String get() = "$name · $korean"
}

data class KoreaPlace(
    val id: String, val name: String, val korean: String, val regionCode: String,
    val feature: String, val population: Long, val latitude: Double, val longitude: Double,
    val aliases: String
) {
    val title: String get() = if (korean.isBlank()) name else "$name · $korean"
    val kind: String get() = when (feature) {
        "ADM2" -> "City / district"; "ADM3", "ADM4" -> "Town / neighborhood"
        "PPLC", "PPLA", "PPLA2", "PPLA3", "PPLA4" -> "City / town"
        "PPLX", "PPLL" -> "Neighborhood"; else -> "Populated place"
    }
    private val normalizedName = KoreaLocationCatalog.normalize(name)
    private val normalizedKorean = KoreaLocationCatalog.normalize(korean)
    internal val searchText = KoreaLocationCatalog.normalize("$name $korean $aliases")
    internal fun rank(query: String): Int = when {
        query.isBlank() -> 0
        normalizedName == query || normalizedKorean == query -> 0
        normalizedName.startsWith(query) || normalizedKorean.startsWith(query) -> 1
        else -> 2
    }
    fun savedLocation(): SavedLocation = SavedLocation(
        id = "geonames_$id", name = name,
        region = "${KoreaLocationCatalog.regions.first { it.code == regionCode }.label} · South Korea",
        latitude = latitude, longitude = longitude
    )
}

/** Offline GeoNames extract. Parse/search on Dispatchers.IO/Default, never in composition. */
object KoreaLocationCatalog {
    private val diacritics = Regex("\\p{M}+")
    val regions = listOf(
        KoreaRegion("11", "Seoul", "서울특별시"),
        KoreaRegion("10", "Busan", "부산광역시"),
        KoreaRegion("15", "Daegu", "대구광역시"),
        KoreaRegion("12", "Incheon", "인천광역시"),
        KoreaRegion("18", "Gwangju", "광주광역시"),
        KoreaRegion("19", "Daejeon", "대전광역시"),
        KoreaRegion("21", "Ulsan", "울산광역시"),
        KoreaRegion("22", "Sejong", "세종특별자치시"),
        KoreaRegion("13", "Gyeonggi", "경기도"),
        KoreaRegion("06", "Gangwon", "강원특별자치도"),
        KoreaRegion("05", "Chungcheongbuk", "충청북도"),
        KoreaRegion("17", "Chungcheongnam", "충청남도"),
        KoreaRegion("03", "Jeonbuk", "전북특별자치도"),
        KoreaRegion("16", "Jeollanam", "전라남도"),
        KoreaRegion("14", "Gyeongsangbuk", "경상북도"),
        KoreaRegion("20", "Gyeongsangnam", "경상남도"),
        KoreaRegion("01", "Jeju", "제주특별자치도")
    )
    fun normalize(value: String): String = Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace(diacritics, "").lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }

    fun parse(reader: Reader): List<KoreaPlace> = reader.buffered().useLines { lines ->
        lines.filter { it.isNotBlank() }.map { line ->
            val c = line.split('\t')
            require(c.size == 9) { "Invalid Korea catalog row" }
            val lat = c[6].toDouble(); val lon = c[7].toDouble()
            require(lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0)
            require(regions.any { it.code == c[3] })
            KoreaPlace(c[0], c[1], c[2], c[3], c[4], c[5].toLongOrNull() ?: 0L, lat, lon, c[8])
        }.toList()
    }

    /** All matching entries are returned. UI paging never makes the remaining places unreachable. */
    fun search(places: List<KoreaPlace>, query: String, regionCode: String?): List<KoreaPlace> {
        val q = normalize(query)
        return places.asSequence()
            .filter { regionCode == null || it.regionCode == regionCode }
            .filter { q.isEmpty() || it.searchText.contains(q) }
            .sortedWith(compareBy<KoreaPlace> { it.rank(q) }.thenByDescending { it.population }.thenBy { it.name }.thenBy { it.id })
            .toList()
    }
}
