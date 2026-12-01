# BreatheWise — Project & Implementation Report

Version 1.2.0 · Team 4 · 1 December 2026

01 / THE APPLICATION WE PLAN TO DEVELOP

Purpose & assignment response


## 01 Purpose & assignment response

Our team’s application is BreatheWise, a native Android air-quality and outdoor-planning assistant. It brings air pollution and weather information together for a selected location so users can make better-informed plans for walking, jogging, cycling and general outdoor time.

The goal is clarity: show the original environmental values, explain their meaning, and turn them into understandable planning guidance without pretending that a forecast is a local sensor reading or a medical assessment. The delivered academic implementation uses Kotlin, Jetpack Compose and Material 3 throughout its UI.

The required Internet-data feature

| Assignment question | BreatheWise response |
| --- | --- |
| What data will we collect? | Current and hourly US AQI, European AQI, PM2.5, PM10 and ozone; temperature, humidity, wind, precipitation and WMO weather code. Rain probability is hourly only. |
| Where will we collect it? | Open-Meteo Air Quality API and Open-Meteo Weather Forecast API. The app directly requests their public HTTPS endpoints for the selected coordinates. |
| What format is provided? | JSON returned by REST-style Open APIs over HTTPS GET. Responses contain metadata, current values, units and aligned hourly time/value arrays. |
| How will it be used? | Compose dashboards and charts; a transparent rule-based advisor; a lower-impact forecast-hour suggestion; date-grouped summaries; timestamped native sharing. |

A focused product, not a collection of unrelated exercises

The earlier course apps supply engineering patterns—state, callbacks, images, collections, navigation and sharing—not extra calculator, dice, cupcake or word-game screens. The field guide and saved appearance settings apply those lessons inside the same environmental product.

> Delivered status: version 1.2.0 includes updated Kotlin source, freshly built debug APKs, 48 passing JVM unit tests and a successful Android lint task. Device/emulator acceptance is still pending. Both real API endpoints returned HTTP 200 JSON in the final server-side check.

02 / EIGHT SCREENS, ONE CONSISTENT SNAPSHOT

Feature scope


## 02 Feature scope

| Screen / capability | Implemented behavior |
| --- | --- |
| Dashboard | Selected location, both AQI scales, particles, current weather, fetch time and refresh; model timestamps in detail screens. |
| Air Quality | Pollutant cards with units, selectable 24-hour chart and distinct US/European AQI references. |
| Weather | Current conditions, temperature and precipitation-probability charts, hourly rows and date-grouped summaries from reported values. |
| Activity Advisor | Four activities, all supporting reasons, missing-input checks, severe-weather flags, stale-data suppression and eligible future one-hour suggestion. |
| Locations | 69,437 Korean places across 17 regions; province dropdown and English/Korean search; validated worldwide coordinates; ten custom places; commit-safe selection. |
| About & Data | Purpose, public endpoints, JSON, model-vs-sensor explanation and provider/license attribution. |
| Field Guide — new | Six illustrated educational topics; adaptive lazy grid; saveable detail selection; circular Previous/Next controls. Fully local. |
| Settings — new | Follow system theme / manual Dark theme switches, persisted through DataStore; privacy explanation. Fully local. |
| Native sharing — new | Android text-sharing chooser with displayed values, coordinates, model/fetch times, cache/partial status and attribution. |
| Resilience | Concurrent bounded API calls; partial success; five-minute cache reuse; clearly labeled same-location offline fallback. |

Core user journey: choose a location → inspect air and weather → review the advisor’s reasons → compare upcoming hours → optionally share the displayed snapshot. The field guide explains terms without requiring Internet access.

03 / SEPARATION OF CONCERNS

Architecture & navigation


## 03 Architecture & navigation

State flows from the ViewModel to Compose; user events flow back through callbacks. Screens do not construct Retrofit clients or write DataStore directly. The app observes state with collectAsStateWithLifecycle() so collection follows the Android lifecycle.

| Layer | Responsibility / key source |
| --- | --- |
| UI | MainActivity, BreatheWiseApp, eight screen composables, reusable cards/charts and the light/dark theme. |
| State holder | MainViewModel exposes read-only StateFlow and owns refresh, persistence and selected-location events. |
| Data / domain | EnvironmentRepository joins services and storage. Pure Kotlin collaborators validate coordinates, analyze activities, summarize forecasts and format shared text. |
| Network / storage | Retrofit + OkHttp + Kotlin Serialization; EnvironmentStore interface implemented by UserPreferencesDataStore. Tests inject in-memory fakes. |

Predictable screen transitions

Four bottom-tab routes cover Dashboard, Air Quality, Weather and Advisor. Locations is opened from the app bar; More options provides Field Guide, Settings, About and sharing. Top-level navigation uses single-top behavior and saved/restored state. Secondary screens have an Up arrow. The field guide intercepts Back while a topic is open, returning to its grid first.

There is no WebView, web frontend, custom backend, account system or API-key placeholder. Manifest, strings and vector resources are standard Android XML; screen layouts and app logic are Kotlin.

04 / EXACT ENDPOINTS & QUERY FIELDS

The Internet data contract


## 04 The Internet data contract

Air Quality API

https://air-quality-api.open-meteo.com/v1/air-quality

| Parameter | Requested value |
| --- | --- |
| latitude / longitude | Selected decimal WGS84 coordinates |
| current | us_aqi,european_aqi,pm2_5,pm10,ozone |
| hourly | us_aqi,european_aqi,pm2_5,pm10,ozone |
| timezone / forecast_days | auto / 2 |

Weather Forecast API

https://api.open-meteo.com/v1/forecast

| Parameter | Requested value |
| --- | --- |
| latitude / longitude | Same selected coordinates as the air request |
| current | temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation,weather_code |
| hourly | temperature_2m,relative_humidity_2m,wind_speed_10m,precipitation_probability,precipitation,weather_code |
| timezone / forecast_days | auto / 2 |

Retrofit encodes these query parameters and makes HTTPS GET calls. A refresh starts both requests concurrently. Public non-commercial access does not require a key, but provider terms, limits and availability still apply. Requesting two days gives enough coverage for the displayed up-to-24-hour outlook.

> Important distinction: precipitation is an amount (mm); precipitation probability is a chance (%). The app requests probability in hourly data only. Temperature defaults to °C and wind to km/h; the provider’s unit metadata is preserved where supported.

Authoritative references: Open-Meteo Air Quality API [S1] and Weather Forecast API [S2]. See the reference section and docs/DATA_SOURCES.md.

05 / NULLABILITY, TIME & REAL-WORLD FAILURES

From JSON to useful information


## 05 From JSON to useful information

Kotlin Serialization maps the response to nullable DTOs. Unknown fields are tolerated; missing fields remain absent. The repository uses the same time-array index to read each hourly value with getOrNull, avoiding crashes when arrays differ in length. It displays up to 24 points starting at the model’s current hour and never wraps an exhausted forecast back to yesterday.

```kotlin
JSON response structure → Kotlin DTO → domain snapshot
current       → CurrentAirQuality / CurrentWeather
current_units → displayed physical units
hourly.time   → local ISO-8601 timestamps
hourly.*      → nullable values at matching indices
timezone      → selected location’s IANA time zone
```

| Situation | What the user sees |
| --- | --- |
| Both APIs succeed | A new snapshot from this request, its fetch time and model slots. Save the latest snapshot locally. |
| One API fails | Fresh values from the successful source plus an explicit warning. Missing-source fields stay unavailable; no old fields are silently mixed in. |
| Both APIs fail; matching cache exists | Historical matching-location snapshot, original timestamp, cached warning and Retry on every data tab. |
| Both APIs fail; no matching cache | Honest error/retry/location state. Never display another city’s values. |
| Recent cache reused | May avoid a request for five minutes. Still labeled cached; manual Refresh bypasses this reuse. |
| Disk-cache write fails | Keep the fresh live response visible and show a storage warning rather than hiding successful network data. |
| Obsolete request cancelled | Propagate CancellationException so changing cities does not become a false network error. |

> One cache, not a historical database. Cache matching uses the complete location record. Switching among cities does not imply a separate saved history for each one. The app never manufactures missing measurements or uses test fixtures in production.

06 / ACADEMIC HEURISTICS, NOT MEDICAL ADVICE

Transparent current guidance


## 06 Transparent current guidance

Before rating any activity, the engine requires US AQI or a finite nonnegative PM2.5 value, plus temperature, nonnegative wind and nonnegative precipitation. Missing core inputs produce Insufficient Data. Snapshots more than two hours old—or future-dated by the device clock—cannot support current guidance.

| Activity | AQI caution > | AQI limit > | Wind caution / limit |
| --- | --- | --- | --- |
| Walking | 100 | 150 | 35 / 47 km/h |
| Jogging | 75 | 125 | 30 / 42 km/h |
| Cycling | 85 | 135 | 25 / 37 km/h |
| General outdoors | 100 | 150 | 38 / 50 km/h |

Shared pollutant and weather flags

| Input | Caution | Limit activity |
| --- | --- | --- |
| PM2.5 | ≥25 μg/m³ | ≥55.5 μg/m³ |
| PM10 / ozone | PM10 ≥100 or O₃ ≥140 μg/m³ | No separate stronger rule |
| Temperature | ≥28 °C or ≤3 °C | ≥33 °C or ≤−5 °C |
| Precipitation | Any positive lesser amount, or rain chance ≥60% | Amount ≥1.5 mm |
| Weather code | — | Thunderstorm, snow or freezing precipitation codes |

The strongest flag wins for each activity. All generated reasons are retained, including late-arriving severe-weather warnings. US AQI and European AQI category labels are separate provider-index references; the app does not invent its own conversion between them.

> Interpretation: these activity thresholds and labels are developer-defined planning rules, not clinically validated exposure limits or official public-health policy. They cannot account for a person’s sensitivity, medical history, route, visibility or road grip. Follow official local advisories.

Exact adverse WMO codes and overall-outlook aggregation are documented in docs/ADVISOR_RULES.md and implemented in ActivityAdvisorEngine.kt.

07 / NO INVENTED “BEST” WINDOW

Upcoming hours & forecast insights


## 07 Upcoming hours & forecast insights

Select a complete, future one-hour candidate

•  Join air and weather forecasts by local ISO timestamp in the API’s returned location time zone.

•  Consider only future hours within the next 18 hours. Require AQI, temperature, wind, rain probability and precipitation amount.

•  Filter out high-pollution, high-wind, wet, hot/cold or known severe-weather hours before ranking. A least-bad hazardous hour is not advertised as suitable.

•  Among eligible hours, minimize AQI + 0.8 × rain probability + 0.6 × wind speed. Display the chosen start plus exactly one hour—not the next sparse forecast candidate.

•  If there is no eligible candidate, show that no complete lower-impact upcoming hour is available. Never substitute comfortable values for missing fields.

> The ranking weights are an interpretable project choice, not a validated safety score. Eligibility permits some moderate conditions; per-activity notes and individual sensitivity still matter.

Useful collection processing, not decorative code

ForecastAnalytics groups available hourly weather data by calendar date, sorts its hours and averages only reported finite temperature values. It also counts hours whose reported rain probability is at least 60%, alongside the number of reported probability samples. An absent temperature cannot become a zero-degree observation.

```kotlin
points
    .filter { validTimestamp(it.isoTime) }
    .sortedBy { it.isoTime }
    .groupBy { it.isoTime.substringBefore('T') }
    .map { (date, hours) -> /* reported-value summary */ }
// Average uses fold(sum) / count only when count > 0.
// first()/last() label each non-empty date group.
```

This is a shortened explanation of ForecastAnalytics.kt, not a separate production algorithm. Chart x positions also retain the original hour index when measurements are missing; the line connects available reported points without generating intermediate readings.

08 / SUPPLIED MATERIAL → REAL APPLICATION CODE

Course traceability: foundations


## 08 Course traceability: foundations

| Source PDF / lesson | Applied in BreatheWise |
| --- | --- |
| group4 (2).pdf Week 2 — Kotlin basics | val/var, types, named/default parameters, arithmetic, string templates and reusable functions: domain models, formatMetric, validation and forecast analytics. |
| group4-1 (1).pdf Week 3 — basic layout | @Composable, Text, Row, Column, Modifier, dp/sp and @Preview: reusable cards, theme typography, FieldGuidePreview and SettingsPreview. |
| Untitled document (1) (4).pdf Week 4 — images/resources | Image + painterResource, contentDescription, Box, padding and strings: vector-backed guide topics, app-bar menu container and responsive layouts. |
| pdf4team (3).pdf Week 5 — fundamentals | if/when, nullability, classes, encapsulation and inheritance: AQI/WMO classifiers, nullable API DTOs, sealed repository results and ViewModel subclass. |
| Week6_Lamda_Report (2).pdf Week 6 — function types | Callbacks, function references, trailing lambdas, generic suspend captureApi, filter/mapNotNull and collection-processing lambdas. |
| Week7_Team_Report (2).pdf Week 7 — click behavior | Refresh/location/topic clicks change observable state and recompose the UI; selected-chart/guide states choose the appropriate content. |

Patterns are transferred; unrelated exercises are not

Random dice results, shuffled words, tip rounding, cupcake prices and artwork catalogues are not useful environmental functions. Their transferable ideas—events, state, arithmetic, collections, resource-backed images and navigation—are implemented where they serve BreatheWise.

In particular, randomness must never populate the environmental dashboard. Using every homework-specific algorithm would weaken the product and violate the requirement for real Internet data.

09 / FROM LOCAL STATE TO AN ARCHITECTED APP

Course traceability: state & navigation


## 09 Course traceability: state & navigation

| Source PDF / lesson | Applied in BreatheWise |
| --- | --- |
| Activity1&2Report (1).pdf Week 9 — state and input | Saveable coordinate-form state; hoisted Switch values/callbacks; IME Next/Done focus actions; scrolling; positional topic/delete strings. |
| ArtSpace (2).pdf Image selection and controls | GuideTopic image/title/body records; saveable selected index; Previous/Next circular navigation; accessible topic illustrations. |
| Team4_week10 (1).pdf Classes and collections | Flow<T>, generic sliceFromReference<T>, enums/data classes, singleton data sources, coordinateLabel extension, EnvironmentStore interface, Intent.apply, map/filter/groupBy/fold/sortedBy/last. |
| Week11Project_2530025 (1).pdf Affirmations + Courses | Resource annotations, separate guide datasource, Card, LazyColumn and adaptive LazyVerticalGrid. Relative start/end layout modifiers. |
| Week12_Unscramble (1).pdf ViewModel / StateFlow | Read-only public StateFlow, private mutable state, uiState.copy updates, initialization observers, UDF, AlertDialog, lifecycle-aware collection and persistent settings/cache. |
| Week13Report (1).pdf Cupcake navigation / intents | Eight NavHost destinations, single-top/restored top-level tabs, secondary Up navigation, callbacks and ACTION_SEND with subject/text extras through a system chooser. |

The thirteenth source, BreatheWise_Project_Description.pdf, defines the six original screens, API collection and offline behavior. Those requirements are preserved and expanded rather than replaced. Complete file-level mapping is included in docs/COURSE_TRACEABILITY.md.

> Deliberate engineering choices: lateinit, non-null assertions, every scope-function spelling and every collection type are not mandatory goals. Appropriate initialized/nullable state is clearer than adding constructs solely for a checklist. Course screenshots remain reference material, not evidence of this release running.

10 / IMPLEMENTATION WALKTHROUGH

State, validation & native sharing


## 10 State, validation & native sharing

One source of truth

```kotlin
private val _uiState = MutableStateFlow(MainUiState())
val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()
// Compose observes; events call ViewModel functions.
val uiState by viewModel.uiState.collectAsStateWithLifecycle()
```

The ViewModel observes selected locations, custom locations and saved appearance settings. It cancels the previous data-load job when a new one begins. Persistence errors become a snackbar message; successful form navigation happens only after the DataStore commit.

Reject bad coordinates before a request

```kotlin
val lat = latitude.trim().toDoubleOrNull()
    ?: return "Latitude must be a valid decimal number."
if (!lat.isFinite() || lat !in -90.0..90.0) {
    return "Latitude must be between -90.0 and 90.0."
}
```

Longitude is checked against −180..180. Names are trimmed, required and limited to 60 characters. The form keyboard allows negative coordinates; Next/Done actions manage focus. Tests call this production validator, not a duplicated test-only version.

Share only the displayed snapshot

```kotlin
val intent = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, formattedSnapshot)
}
context.startActivity(Intent.createChooser(intent, title))
```

The actual handler formats the snapshot with model/fetch timestamps, coordinates, units, cached/partial notes, provider attribution and a non-medical disclaimer. The user chooses the recipient app. No silent sending occurs; a missing compatible activity is handled.

11 / DESIGNED FOR HONEST INFORMATION

Interface, accessibility & privacy


## 11 Interface, accessibility & privacy

Compose interface principles

•  Material 3 light/dark themes and shared typography, surfaces and cards give the screens a consistent native appearance.

•  A width-limited responsive container supports larger devices. Lazy lists and an adaptive guide grid keep long content scrollable.

•  Loading, refresh, partial-data, cached and error states are explicit. Color is accompanied by text labels rather than being the only signal.

•  New educational text uses string resources and resource annotations. Topic images have meaningful descriptions or are deliberately decorative.

•  Form input and guide selection use rememberSaveable; the ViewModel survives configuration changes. DataStore persists selected/custom places, settings and one latest snapshot across restarts.

Small permission footprint

The manifest requests Internet and network-state access, not GPS, camera, contacts or broad file-storage permissions. The user selects coordinates, which are sent to Open-Meteo over HTTPS. There are no accounts, ads, analytics or background tracking in the app. Cleartext traffic is disabled; explicit backup/extraction rules exclude local app data from cloud backup and device transfer.

Saved data resides in private app storage. Sharing starts only after the user chooses it. The debug networking interceptor can log request URLs, including coordinates, to Logcat; use development builds accordingly. No private signing key or credential is shipped.

What remains a device-level check

Large-font behavior, TalkBack reading order, very narrow layouts, landscape/tablet presentation, rotation and the external share sheet require real emulator/device acceptance. A compiled UI test is not proof those flows were executed. The acceptance checklist identifies these checks rather than fabricating screenshots.

> The interface is English, with Korean/English place-name search. There is no claim of complete localization, clinical personalization, notification delivery, street-level sensor accuracy or offline availability of never-fetched environmental data.

12 / ANDROID STUDIO HANDOFF

Open, build & run


## 12 Open, build & run

| Tool / configuration | Pinned project requirement |
| --- | --- |
| Android Studio | Meerkat 2024.3.1 or a compatible newer release supporting AGP 8.9.1 |
| Gradle / Android plugin | Gradle 8.11.1 wrapper with official checksum / AGP 8.9.1 |
| JDK / Kotlin | Java 17 for Gradle / Kotlin 2.1.20 and Compose compiler plugin |
| Android SDK | Compile/target API 35; Build-Tools 35.0.0; minimum API 26 |
| Main libraries | Compose BOM 2025.05.00, Material 3, Navigation Compose, DataStore, Retrofit, OkHttp, Kotlin Serialization, Vico |

First launch

•  Extract the complete ZIP. Open the BreatheWise folder containing settings.gradle.kts; do not open only app/ or the ZIP itself.

•  Set Gradle JDK to 17 and install Platform 35 / Build-Tools 35.0.0 through SDK Manager. Let the first sync download dependencies.

•  Select an API 26+ emulator or physical device and run app. No API key, service account, private backend or browser server is needed.

•  Choose a Korean catalog place or custom location. Use Refresh for a new provider request; inspect cached/partial notices before interpreting results.

```kotlin
./gradlew testDebugUnitTest
./gradlew assembleDebug assembleDebugAndroidTest
./gradlew lintDebug
# Only when an emulator/device is connected:
./gradlew connectedDebugAndroidTest
```

Windows uses gradlew.bat. The IDE creates the local SDK path; no machine-specific local.properties is packaged. APKs are debug-signed development builds, not Play Store releases. If an older install uses a different signing key, uninstall it or build/install with your own key; uninstalling clears saved data.

> For lower build memory, only the 25 used extended-icon Kotlin sources are included with Apache 2.0 attribution, rather than the entire icon catalogue. Gradle uses one worker and a bounded in-process compiler. Higher-memory machines may increase the heap if needed.

13 / BUILD, TEST & API EVIDENCE

Verification results


## 13 Verification results

| Check | Actual delivery result |
| --- | --- |
| Clean Android build | PASS — clean build, JVM tests, both debug APKs and lint. |
| JVM unit tests | PASS — 48 tests; 0 failures; 0 errors. |
| Application APK | PASS — 1.2.0/code 3, com.breathewise.app; signature verified. |
| Android test APK | PASS — five UI cases compiled; device execution NOT RUN. |
| Android lint | PASS task — 0 errors and 37 warnings. Warnings remain documented; no zero-warning claim. |
| Real air-quality API | PASS — HTTP 200 JSON for Ulsan; 48 hourly timestamps and current requested fields returned. |
| Real weather API | PASS — HTTP 200 JSON for Ulsan; 48 hourly timestamps and current requested weather fields returned. |
| Native runtime / UI acceptance | PENDING — no emulator/device execution or new runtime screenshots are claimed. |

Passing test groups

| Production behavior tested | Cases |
| --- | --- |
| KoreaLocationCatalogTest | 9 |
| ActivityAdvisorEngineTest | 14 |
| EnvironmentRepositoryTest | 10 |
| ForecastAnalyticsTest | 3 |
| OpenMeteoParsingTest | 3 |
| SummaryAndModelsTest | 5 |
| CoordinateValidationTest | 4 |

Tests cover the real catalog, advisor, forecast boundaries, repository/cache failures, JSON, validation, attribution and analytics.

Evidence: docs/verification/final-verification.log, test result XML, lint XML/text, api-smoke-test.json and APK signature output. Historical API response JSON is evidence only, not a runtime fallback.

14 / TO RUN ON THE TEAM’S EMULATOR OR PHONE

Native acceptance checklist


## 14 Native acceptance checklist

| Check | Expected acceptance result |
| --- | --- |
| Location consistency | Rapid city changes never show the previous city under the new label; selected location survives restart. |
| Input and deletion | Reject malformed/NaN/infinite/out-of-range coordinates; accept negative longitudes. Save only after commit; confirm deletion. |
| Network states | First-load error without cache is honest. One failed API shows partial data. Both failed APIs use only matching cached data with visible original timestamps. |
| Air and weather views | Units and selected-location times are correct. Charts and hourly rows remain readable; absent values never become zero readings. |
| Advisor | Missing/old inputs are unavailable. Severe weather reasons remain visible. No bad or incomplete upcoming hour is invented. |
| Local education/settings | Guide opens offline. Previous/Next wraps; Back returns to grid. Theme preferences persist and manual dark mode disables while following system. |
| Native share/back stack | Chooser contains the displayed snapshot and attribution. Back/Up and repeated tab selection behave predictably. |
| Accessibility and layouts | Test TalkBack, large fonts, portrait/landscape, narrow phone and tablet. Confirm long explanations remain reachable. |

Known limitations and honest boundaries

Open-Meteo can be unavailable, rate-limited or disagree with local monitors. This release has an English interface and Korean/English catalog search, uses selected/manual coordinates, stores one latest snapshot and provides heuristic planning guidance. It has no GPS, cloud sync, accounts, per-city history or push notifications. Advice is recomputed when data is loaded/refreshed, not continuously as time passes.

> Device checks above are pending. The ZIP contains TESTING.md with 29 concrete manual cases and five compiled Compose test cases. Mark them passed only after recording actual device results. Successful assembly is not equivalent to successful end-to-end execution.

15 / ALL SUPPLIED PDFS PRESERVED UNCHANGED

Source inventory & references


## 15 Source inventory & references

| Original supplied PDF | Pages |
| --- | --- |
| Activity1&2Report (1).pdf | 11 |
| ArtSpace (2).pdf | 9 |
| BreatheWise_Project_Description.pdf | 2 |
| Team4_week10 (1).pdf | 29 |
| Untitled document (1) (4).pdf | 10 |
| Week11Project_2530025 (1).pdf | 17 |
| Week12_Unscramble (1).pdf | 25 |
| Week13Report (1).pdf | 22 |
| Week6_Lamda_Report (2).pdf | 19 |
| Week7_Team_Report (2).pdf | 20 |
| group4 (2).pdf | 32 |
| group4-1 (1).pdf | 11 |
| pdf4team (3).pdf | 42 |

Total: 13 PDFs, 249 pages. Originals live under docs/reference-pdfs/. INDEX.json records SHA-256 hashes. They are supporting course references; their screenshots are not presented as this release’s runtime evidence.

Authoritative technical/data references

[S1] Open-Meteo Air Quality API: https://open-meteo.com/en/docs/air-quality-api

[S2] Open-Meteo Weather Forecast API: https://open-meteo.com/en/docs

[S3] Open-Meteo terms: https://open-meteo.com/en/terms

[S4] CC BY 4.0: https://creativecommons.org/licenses/by/4.0/

[S5] Copernicus Atmosphere Monitoring Service: https://atmosphere.copernicus.eu/

[S6] Android Basics with Compose: https://developer.android.com/courses/android-basics-compose/course

Data attribution: Open-Meteo.com, CC BY 4.0; air-quality forecasts based on CAMS. Spatially gridded estimates are not direct local measurements. See DATA_SOURCES.md and third-party/NOTICE.md for data and icon-source attribution.

16 / READY TO OPEN, EXPLAIN AND VERIFY

Delivery & presentation guide


## 16 Delivery & presentation guide

Inside the complete ZIP

| Location | Contents |
| --- | --- |
| app/ | Kotlin production source, Compose UI, Android resources, JVM unit tests and Compose instrumentation tests. |
| gradle/ + wrapper scripts | Pinned build versions, wrapper JAR/properties and distribution checksum. No local SDK paths or private keys. |
| apks/ | Fresh application debug APK and compiled instrumentation-test APK from this source. |
| docs/ | Concise assignment PDF, full report, Internet-data contract, course traceability, advisor rules, change log and verification record. |
| docs/reference-pdfs/ | Every user-supplied original PDF unchanged, with a hash/page-count index. |
| docs/verification/ | Successful build/test/lint/API/signature evidence. Not production sample data. |
| third-party/ + CI workflow | Apache icon-source attribution and automated build/test/lint configuration. |

A clear four-minute demonstration

•  0:00–0:45 — Explain the goal and the two JSON Internet sources. Open the dashboard and point to the location, original timestamps and any partial/cache warning.

•  0:45–1:45 — Compare pollutant/weather charts and explain one activity recommendation using its exact displayed values. If data is unavailable, demonstrate the honest state instead of substituting values.

•  1:45–2:45 — Save a valid custom location, show validation, open a guide topic, use Previous/Next and change the saved theme.

•  2:45–4:00 — Open the native share chooser, explain MVVM/StateFlow and show the passing test/build evidence. Identify the pending device checklist and model-data limits.

> Submission choice: use BreatheWise_Project_Description.pdf for the original features/goals/data-format assignment. Use this longer report for implementation and course-evidence review. Include the complete ZIP when source code or the Android project is requested.

This delivery improves the supplied project rather than promising that software or an external API can never fail. The strongest handoff is traceable source, a fresh build, explicit tests and a truthful account of remaining device/network verification.

17 / VERSION 1.2.0 / NATIVE COMPOSE ONLY

Korea edition & visual redesign


## 17 Korea edition & visual redesign

A calmer design across the application

The Today screen now leads with a deep evergreen AQI hero, a restrained six-category scale, native orbital artwork and a soft-toned weather summary. Shared cards use more whitespace, larger corner radii and clearer hierarchy. App-bar city selection is visible on every main tab. Dark-mode status labels are brightened for legibility; information is always written in text, not color alone.

The Advisor is reorganized into one outdoor outlook, explicit better-hour availability and per-activity cards. Expandable reasoning reduces clutter without removing adverse-weather reasons or missing/stale-input safeguards. Air and Weather retain real-data charts and hourly detail with the same shared visual language.

Korea-wide, offline place lookup

| Property | Shipped behavior |
| --- | --- |
| Coverage | 69,437 geographic populated/admin records spanning all 17 Korean regions. These are place records, not 69,437 official cities. |
| Selection | Native province dropdown plus modal English/Korean/alternate-name search. Type and coordinates distinguish same-name places. |
| Performance | Asset parse on Dispatchers.IO; debounced search on Dispatchers.Default; lazy 60-result pages with Show more. All matches remain reachable. |
| Persistence | Stable geonames_<id> location identifiers; same DataStore schema and commit-safe navigation. Manual exact coordinates remain available. |
| Provenance | GeoNames KR extract, 1 December 2026; source and asset hashes in KOREA_CATALOG.json. Filtered features and limitations in KOREA_LOCATIONS.md. |

Clearer data status, not a false offline alarm

Recent healthy cache reuse is neutral. Actual failed-update fallback and a fetch older than 15 minutes are explicit warning states, with the original fetch time and a Refresh action. Provider-source warnings remain separate; missing fields are not silently replaced by old readings.

Nine new JVM cases validate the real 69,437-row catalog, 17 regions, coordinates, Korean/English lookup, stable mapping, filtering and rejection of malformed data. Three new native interaction cases compile alongside the original two. Device/emulator execution remains pending.

> Place names/coordinates © GeoNames, CC BY 4.0, geonames.org. The community catalog may contain alternative spellings, overlapping geographic/admin records or omissions. There is no guarantee of complete official municipal coverage. Offline places do not imply offline forecasts for never-fetched locations.
