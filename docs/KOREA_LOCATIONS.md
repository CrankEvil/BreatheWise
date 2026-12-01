# Korea-wide location selection — 1.2.0

## User flow

Tap the selected city name (or location icon) in the app bar. Choose **All regions** or one of **17 provinces/metropolitan cities** from the native dropdown, then **Search city, town or neighborhood**. The native modal picker accepts English, Hangul and alternate names provided by GeoNames. It returns all matches in 60-entry pages, with exact/current names prioritized before prefix and substring matches, then population/name/ID for deterministic ordering. The province choice constrains city/town search. Clear search or select All regions to broaden results.

Every result has a name, region, feature-type description and WGS84 coordinates. Selecting it persists a complete SavedLocation under a stable `geonames_<id>` identifier and navigates back only after the DataStore write succeeds. It uses the existing partial/fallback-safe repository and real API calls. Exact manual coordinates and up to ten custom saved places remain available. No GPS permission or location tracking is introduced.

## Coverage and provenance

- Source: https://download.geonames.org/export/dump/KR.zip
- Extract downloaded: **1 December 2026**.
- **69,437 records in 17 regions**; these are geographic place records, **not 69,437 cities**.
- Included feature codes: `PPLC`, `PPLA`, `PPLA2`, `PPLA3`, `PPLA4`, `PPL`, `PPLL`, `PPLX`, `ADM2`, `ADM3`, `ADM4`, restricted to the 17 recognized KR region codes.
- Historical/abandoned/destroyed sections and non-place terrain/transport features are excluded. 74 populated records without a recognized region code were not retained. No claim of official completeness, legal municipal boundaries or perfect present-day naming is made.
- Geographic populated-place and administrative-area records can describe overlapping areas. IDs remain distinct to avoid falsely merging different places with the same name. Choose using the region, type and coordinates.
- Korean display names are the shortest Hangul-containing alternate name in the source when available; all original alternate names remain searchable. An English display name may use an older romanization. Not all records have Korean names.
- The fixed English/Korean region labels use current common names (including Gangwon and Jeonbuk special self-governing provinces) while retaining GeoNames numeric region codes.
- Coordinates represent the named place/area; they are not an exact street address, device position or monitoring-station coordinate.

`KOREA_CATALOG.json` records feature counts and SHA-256 digests of the source ZIP and shipped asset. `GeoNames-readme.txt` preserves the source's schema/license notes. Transform: retain the listed features and recognized regions; choose Korean display alias; retain source ID/name/coordinates/population/aliases; sort by descending population then name/ID; emit UTF-8 TSV. The nine columns are id, name, Korean display alias, region code, feature code, population, latitude, longitude, original comma-separated aliases. The runtime parser validates row structure, recognized region and finite/ranged coordinates.

## Native implementation and performance

`data/KoreaLocationCatalog.kt` is pure Kotlin and unit-tested against the actual shipped TSV. `LocationsScreen.kt` loads the asset on Dispatchers.IO behind a Mutex and caches it in process memory. Search runs on Dispatchers.Default after a 180 ms debounce; cancellation of the screen effect prevents stale results from being published. UI uses LazyColumn paging rather than eagerly composing tens of thousands of rows. Loading, load retry, no results, disabled-during-save and manual-validation states are explicit. The six-megabyte text asset is compressed in the APK.

Both English and Korean input are normalized identically (canonical decomposition, combining-mark removal, root-locale lowercase and letter/digit filtering). Spacing, punctuation and Latin accents therefore do not prevent matches. An exact geographic coordinate can always be supplied when the catalog spelling or coverage is insufficient.

## Attribution and limitations

**Place names and coordinates © GeoNames, CC BY 4.0** — https://www.geonames.org/ — https://creativecommons.org/licenses/by/4.0/ . The original data has been filtered, reordered and given a derived Korean display alias and region labels. This credit appears in Locations, About, this document and the third-party notice. Data is supplied as-is without guarantees of accuracy, timeliness or completeness.

Offline availability applies to place lookup, not environmental forecasts for a place that has never been fetched. The shipped catalog is a dated snapshot, not a silently updating official register. Refreshing the app's conditions calls Open-Meteo; it does not update the gazetteer.
