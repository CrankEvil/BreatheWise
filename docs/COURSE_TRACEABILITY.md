# Course-to-project traceability

All **13 uploaded PDFs (249 pages)** were text-extracted and reviewed for their topics. Original PDFs are preserved unchanged under `docs/reference-pdfs`; `INDEX.json` records filenames, page counts and SHA-256 hashes. This project applies the lessons to one environmental application. It does not copy unrelated homework apps or represent their screenshots as BreatheWise evidence.

| Supplied PDF | Relevant concepts | Concrete BreatheWise implementation |
|---|---|---|
| `BreatheWise_Project_Description.pdf` | Dashboard, pollutant/weather charts, advisor, locations, offline cache, real Internet data | Original six screens retained; `EnvironmentRepository`, Retrofit service interfaces, nullable DTOs, DataStore, advisor rules |
| `group4 (2).pdf` | Week 2: variables, types, parameters, default/named arguments, string templates, arithmetic, reusable functions | Immutable model `val`s; mutable form state; `formatMetric`; `ForecastAnalytics`; constructor defaults and named Compose parameters |
| `group4-1 (1).pdf` | Week 3: `@Composable`, `@Preview`, Text, Row, Column, Modifier, dp/sp | Native screens; reusable `BreatheCard`; `FieldGuidePreview`, `SettingsPreview`; typography and responsive content container |
| `Untitled document (1) (4).pdf` | Week 4: image resources, painterResource, contentDescription, Box, padding, strings | Field-guide vector drawables and Image; `GuideTopic` resources; Box around menu and responsive layouts; resource-backed new screen copy |
| `pdf4team (3).pdf` | Week 5: if/when, nullability, classes/objects, inheritance and encapsulation | `AqiClassifier`, `WmoWeatherMapper`, nullable API DTOs, private MutableStateFlow, ViewModel subclass, sealed `RepositoryResult` |
| `Week6_Lamda_Report (2).pdf` | Week 6: function types, lambdas, higher-order functions, trailing lambdas, `it` | Hoisted callbacks, `viewModel::refresh`, generic suspend `captureApi`, `mapNotNull`, `filter`, collection lambdas |
| `Week7_Team_Report (2).pdf` | Week 7: click handlers, observable state, when-based UI changes, row/column images | Refresh/select events update StateFlow; selected chart and field-guide topic update Compose; drawable-backed educational cards |
| `Activity1&2Report (1).pdf` | Week 9: state/recomposition, TextField, state hoisting, Switch, IME, scrolling, positional strings | `LocationsScreen` saved form state, `SettingSwitch`, Next/Done focus actions, lazy scrolling, `topic_count` and delete confirmation format arguments |
| `ArtSpace (2).pdf` | Image + metadata model, selected index, Previous/Next wraparound, accessibility | `GuideTopic`, `GuideDataSource`, `FieldGuideScreen`, circular topic navigation, Image content descriptions, saveable selected index |
| `Team4_week10 (1).pdf` | Generics, enum/data classes, singleton, extension properties, interface, scope functions, collections, map/filter/groupBy/fold/sortedBy/last | `EnvironmentStore`, `Flow<T>`, `sliceFromReference<T>`, activity enums, `coordinateLabel`, Intent.apply, nullable let, `ForecastAnalytics.summarizeByDay` |
| `Week11Project_2530025 (1).pdf` | Affirmations/Courses: resource annotations, datasource, Card, LazyColumn, LazyVerticalGrid, direction-aware padding | `@StringRes`/`@DrawableRes` guide records, lazy adaptive topic grid, saved-city list and hourly lists, start/end modifiers |
| `Week12_Unscramble (1).pdf` | ViewModel architecture, StateFlow, immutable uiState.copy, UDF, init, AlertDialog, rotation/process state | `MainViewModel`, lifecycle-aware collection, read-only public state, store observers, delete confirmation, rememberSaveable, DataStore |
| `Week13Report (1).pdf` | NavHost, routes, back stack, dynamic app bar, callbacks, Intent, Context, sharing chooser | Eight destinations in `BreatheWiseApp`, single-top/restored top-level navigation, Back arrow, field-guide BackHandler, ACTION_SEND with subject and snapshot text |

## What is deliberately not copied

- Random dice values, scrambled words, quiz scores and random exercise transactions do not belong in real environmental measurements.
- Tip-calculator rounding, cupcake pricing and artwork copyrights are not added as unrelated screens. Their underlying state, arithmetic, navigation and resource patterns are reused where useful.
- `lateinit` and `!!` are not mandatory programming goals. Nullable/default-initialized application state is preferred. Upstream generated icon sources retain their original nullable cache implementation.
- Not every scope function needs to appear when ordinary Kotlin is clearer. Likewise, the app does not add an `Array` merely to claim every collection type: the API data, ordered lists and lookup/group maps use appropriate types; uniqueness is tested with a Set.
- Course screenshots demonstrate the course exercises, not execution of this revised application. Native runtime screenshots, device rotation and share-sheet behavior still require emulator/device acceptance testing.

## Source navigation

Source paths below are relative to `app/src/main/java/com/breathewise/app/`:

- `data/model/*`: DTOs, domain models, enums, settings, validation, guide resources.
- `data/EnvironmentStore.kt`: testable persistence interface.
- `data/UserPreferencesDataStore.kt`: production implementation.
- `data/remote/*`: Retrofit endpoints, OkHttp configuration and JSON parser.
- `repository/EnvironmentRepository.kt`: parallel requests, partial success, current-location cache.
- `repository/ActivityAdvisorEngine.kt`: auditable rules and future window ranking.
- `repository/ForecastAnalytics.kt`: useful collection processing, not a disconnected demonstration.
- `repository/EnvironmentSummaryFormatter.kt`: shareable timestamped summary with attribution.
- `viewmodel/MainViewModel.kt`: lifecycle state and events.
- `ui/BreatheWiseApp.kt`: navigation, menu, native share intent and storage-error snackbar.
- `ui/screens/FieldGuideScreen.kt`, `SettingsScreen.kt`, `LocationsScreen.kt`: course-specific interaction patterns.


## 1.2.0 native redesign extension

The location picker applies rememberSaveable, hoisted selection callbacks, immutable data classes, Kotlin singleton/collections, native DropdownMenu/ModalBottomSheet, LazyColumn paging, coroutine dispatchers, cancellable LaunchedEffect and real persisted navigation. The advisor applies saveable disclosure state plus AnimatedVisibility to reveal—not discard—production reasoning. Decorative orbital art uses Compose Canvas; it never encodes fabricated measurements. Both screens remain Kotlin/Jetpack Compose only. Original thirteen reference PDFs remain unchanged.
