# Test and acceptance guide — BreatheWise 1.2.0

## Automated checks

```sh
./gradlew testDebugUnitTest
./gradlew assembleDebug assembleDebugAndroidTest
./gradlew lintDebug
# Requires an emulator/device. Not executed in the packaging environment:
./gradlew connectedDebugAndroidTest
```

Windows: replace `./gradlew` with `gradlew.bat`. Use JDK 17 and Android SDK 35. Exact delivery results and copied reports are in `docs/VERIFICATION.md`.

Unit tests cover production coordinate validation (including NaN/infinity), AQI boundaries, null JSON fields, WMO mapping, date-grouped analytics, share attribution/cache labels, required advisor inputs, severe weather, stale snapshots, safe future-hour bounds, partial API failures, matching-location fallback, cancellation and disk-write failure. Repository fakes are injected through the real `EnvironmentStore` and Retrofit service interfaces. They do not replace production networking.

Compose tests in `LocalScreensTest.kt` cover field-guide circular navigation and the system/manual-theme switch interaction. They are compiled into the Android test APK; a device run remains required.

## Manual native acceptance checklist — pending device execution

Record device model, Android API level, orientation, network state, actual result and screenshot filename for every applicable row. Do not mark these passed merely because Gradle assembled an APK.

| ID | Action | Expected behavior |
|---|---|---|
| M01 | Fresh install with network | Loading state; real data, partial-data warning or honest error. Never fabricated measurements. |
| M02 | Open all four bottom tabs | Dashboard, Air Quality, Weather and Advisor show the same selected location. |
| M03 | Select Seoul, then Busan rapidly | No old city's snapshot is presented under the new location. Obsolete requests are cancelled. |
| M04 | Enter `NaN`, `Infinity`, malformed text, ±out-of-range values | Save is rejected with a validation message; no request uses invalid coordinates. |
| M05 | Enter London with negative longitude | Coordinates can be typed/pasted; location saves and forecast times use the location zone. |
| M06 | Add a custom location and restart | Name and coordinates remain selected. The form closes only after successful persistence. |
| M07 | Delete a custom location | Confirmation is shown; Cancel preserves it. Deleting the selected custom location returns to Ulsan. |
| M08 | Refresh twice | Refresh requests data rather than silently returning a fresh cache. Progress state is shown. |
| M09 | Launch/reselect inside five minutes | Fresh cached data may be reused and is labeled cached with its original timestamp. |
| M10 | Disable network after a successful load | Matching cached snapshot is labeled cached on every data tab; retry remains available. |
| M11 | Start offline without cache / choose an uncached city | Error or honest unavailable state; no other city's values appear. |
| M12 | One API fails but the other works | Only fresh successful-source values appear; warning names the missing source; required-input advice is withheld. |
| M13 | Inspect incomplete or more-than-two-hour-old snapshot | Advisor is unavailable, not suitable. No stale upcoming time window is invented. |
| M14 | View charts and hourly rows | Correct units and local labels; missing values never become zeros; chart hours retain original spacing. |
| M15 | Open Field Guide offline | Six resource-backed topic cards load without Internet. Topic text and illustrations appear. |
| M16 | Previous on first topic; Next on last | Circular navigation wraps correctly; All topics returns to the grid. |
| M17 | Rotate on topic/detail or form input | Saveable selection/input and ViewModel snapshot survive configuration recreation. |
| M18 | Turn Follow system theme off, then Dark theme on | Appearance changes; restart retains settings. Dark switch is disabled while following system. |
| M19 | Open More options → Share environmental summary | Android chooser opens with displayed location, timestamp, units, source, cached/partial note and disclaimer. No silent send. |
| M20 | Back/Up across secondary screens and bottom tabs | Back stack behaves predictably; repeated tab selection does not stack duplicate top-level destinations. |
| M21 | Large font, TalkBack, 360 dp portrait, landscape and tablet | Core information/actions remain readable and scrollable; icons have meaningful descriptions or are decorative. |
| M22 | About links and API source details | Open-Meteo/license links resolve in an installed browser; provider attribution is visible. |

## API reproducibility

Read `docs/verification/api-smoke-test.json`. The URLs can be pasted into a browser to verify live JSON independently. API availability may change. The app uses the original Open-Meteo HTTPS hosts directly, not a packaging proxy.

## Debugging

- **Gradle JDK error:** choose JDK 17 for Gradle, not an older system Java.
- **SDK not found:** use Android Studio SDK Manager; let the IDE create `local.properties`.
- **First sync fails:** confirm Internet access to Google Maven, Maven Central and the Gradle distribution host; do not enable offline Gradle mode before dependencies are downloaded.
- **Out-of-memory build:** the project uses only needed icon source rather than the full extended catalogue. Defaults are deliberately low-memory/single-worker. Increase heap on higher-memory machines if needed.
- **API timeout / HTTP 429 / unavailable values:** retry later and check the device network/provider terms. Do not insert fabricated values to hide the error.
- **Install signature mismatch:** uninstall the old debug build or build and install with your own debug key. Uninstall erases local data.
- **Sharing unavailable:** install an app that accepts text/plain; the app handles no-compatible-activity errors.

## Honest evidence policy

Unit-test fixture values are synthetic and confined to tests. API response evidence is captured real JSON and is not loaded by the runtime. Course-PDF screenshots show earlier course exercises; they are not screenshots of this updated BreatheWise release.


## 1.2.0 additional device checks — not yet executed by the packaging assistant

23. Tap the city title and open the province dropdown; check all 17 regions plus All regions, including long Korean labels, at large font size.
24. Search `울산`, `김해`, `강릉`, `Seoul`, and an alternate spelling. Check selected region constrains results and the chosen result's exact coordinates are used on all tabs.
25. Clear search. Use Show more; verify results beyond the initial 60 are reachable without large eager composition. Check no-match and catalog-load retry states.
26. Rotate with a province/query selected and with the picker/manual form open. Verify saveable inputs, keyboard dismissal and Back behavior.
27. Select a catalog place, restart, and confirm stable selection. Simulate persistence failure; no successful navigation or false saved-state claim should occur.
28. With a recent reusable cache, verify a neutral recent-update status and Refresh. With failed APIs plus matching cache, verify the saved-reading warning. After 15 minutes, verify refresh advice and the original timestamp.
29. In Advisor, expand/collapse reasoning for every activity; confirm reasons remain reachable and reflect real values. Check a missing best hour is explained without implying an API crash.

The five instrumentation cases now comprise the original two LocalScreensTest cases plus the three LocationsScreenTest cases. They are compiled in the test APK, not executed without a connected device/emulator. JVM catalog tests read the actual 69,437-row asset and verify counts, unique IDs, all regions, coordinates, multilingual lookup, filtering, normalization, stable mapping and malformed-row rejection.
