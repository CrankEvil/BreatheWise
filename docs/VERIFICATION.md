# Verification record — BreatheWise 1.2.0

Recorded UTC: 2026-12-01T09:30:17.941697+00:00

## Clean build command

```sh
./gradlew clean testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug --no-daemon --console=plain --max-workers=1
```

**Result: BUILD SUCCESSFUL. 81 actionable tasks, all executed.**

Environment: OpenJDK 17.0.21.1, Gradle 8.11.1, Android Gradle Plugin 8.9.1, Kotlin 2.1.20, Android SDK Platform 35 and Build-Tools 35.0.0.

## Unit tests

**48 tests; 0 failures; 0 errors.**

| Suite | Tests | Failures | Errors |
|---|---:|---:|---:|
| KoreaLocationCatalogTest | 9 | 0 | 0 |
| ActivityAdvisorEngineTest | 14 | 0 | 0 |
| EnvironmentRepositoryTest | 10 | 0 | 0 |
| ForecastAnalyticsTest | 3 | 0 | 0 |
| OpenMeteoParsingTest | 3 | 0 | 0 |
| SummaryAndModelsTest | 5 | 0 | 0 |
| CoordinateValidationTest | 4 | 0 | 0 |

These are deterministic JVM tests of the production validator, repository interfaces, DTO parsing, advisor, analytics, classifiers and share formatter. Test doubles are injected only in the test source set.

## Lint

Lint completed with **0 errors and 37 warnings**. Nothing is represented as zero-warning. There are 36 dependency/plugin-update advisories (including repeated variants) and one ObsoleteSdkInt warning for the adaptive-icon v26 resource directory. The tested compatible versions remain pinned rather than being blindly upgraded to a different toolchain. No lint-error baseline or ignore list hides errors.

## APKs and signature

The app and instrumentation APKs were rebuilt from this delivery source. The obsolete incoming APK was not reused. `apksigner verify --verbose` passed for the application APK; it is development debug-signed, not a production release. The private debug signing key is not included.

### BreatheWise-1.2.0-debug.apk
Bytes: 15947779
SHA-256: `510541f85a6d9f0f3dad35ffac2450af9df5e4719bcfa164bbf335d45e501ae9`

### BreatheWise-1.2.0-debug-androidTest.apk
Bytes: 993382
SHA-256: `a417e6d1f34d021f62c206bbde444567cc2ea38b48fca83b32bc8343edf9476a`

## Source identity

The following hash combines sorted `app/src` source/resource/test paths and bytes, plus Gradle build/settings/version-catalog/wrapper-properties files. Paths and contents are separated by a NUL byte. It identifies the source tree that produced the verification artifacts; generated files and documentation are excluded.

`3a016c17211790249c89603db4e036c940ddf93351e71405d1da69a08bceb322`

## Live Internet checks

- Air Quality: HTTP 200 JSON from the real Ulsan request; 48 hourly timestamps and the requested current fields returned. Raw response and exact URL are included in `verification/`.
- Weather Forecast: HTTP 200 JSON from the real Ulsan request; 48 hourly timestamps and the requested current weather fields returned. Raw response and exact URL are included in `verification/`. These server-side checks are not end-to-end native device execution.
- API evidence files are documentation only. The runtime never loads them as sample/fallback measurements.

## What was NOT executed

- No Android emulator or physical-device session was run. There are no new native runtime screenshots.
- The five Compose instrumentation test cases compiled and their test APK assembled, but `connectedDebugAndroidTest` was not run.
- Device rotation, TalkBack, large fonts, share-sheet recipient behavior and real device-network outcomes remain manual acceptance checks.
- A passing APK build, parsing test or server-side API request is not proof of successful end-to-end behavior on every Android device.

## Evidence files

- `verification/final-verification.log`: successful clean build/test/lint log.
- `verification/TEST-*.xml` and `verification/unit-test-report/`: JUnit XML and HTML reports.
- `verification/lint-results-debug.*`: lint XML/text/HTML.
- `verification/api-smoke-test.json`, `air-api-response.json`: exact API check and captured response.
- `verification/apk-signature-verification.txt`: APK signature verification output.
- `verification/summary.json`: machine-readable aggregate.

Known build warnings: native `.so` debug symbols could not be stripped by the installed tooling, so the libraries were included unchanged. This did not fail APK assembly.
