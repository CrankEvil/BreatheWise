# 1.2.0 — Korea edition · 1 December 2026

- Native Compose redesign: Today AQI hero, weather summary, orbital artwork, calmer shared components, typography and light/dark styling throughout the eight screens.
- Advisor reorganized into overview, best-hour availability and expandable per-activity reasoning. Existing production calculations and fail-safe rules retained.
- Offline province dropdown and Korean/English search over 69,437 GeoNames places across all 17 regions, including cities/towns/neighborhoods and administrative records. No claim of complete official municipal coverage.
- Background asset parsing/debounced matching, stable IDs, bounded initial lazy results and Show more access to all matches. Manual coordinates, saved custom places and international references retained.
- Neutral recent-cache status versus explicit stale/fallback states; consistent fetch timestamp and refresh action on every main tab.
- Nine additional JVM tests validate the real shipped catalog; three additional native UI test cases cover province, Korean search and manual validation.
- Version code 3; same application ID and persisted settings/location/cache schema for an in-place source-built update when signed with the same key.
- Updated documentation, GeoNames attribution/license/provenance and new build artifacts/evidence. See VERIFICATION.md for exact passing counts and unexecuted device checks.

---

# Changes from the supplied ZIP to version 1.1.0

## Course-aligned functionality

- Added a six-topic resource-backed field guide using an adaptive `LazyVerticalGrid` and illustrated topic details.
- Added saveable, circular Previous/Next topic navigation and a BackHandler for leaving topic detail.
- Added persistent appearance settings using DataStore and hoisted Material 3 switches.
- Added native Android text sharing of the displayed snapshot using ACTION_SEND and Intent.createChooser.
- Added date-grouped forecast summaries using sortedBy, filter, map, groupBy, fold and last.
- Added confirmation before deleting a saved custom location.
- Expanded navigation to eight destinations and a More options menu.

## Correctness and robustness

- Moved coordinate validation into a production utility used directly by tests; reject NaN, infinities, out-of-range coordinates and overlong names.
- Use a signed-coordinate-capable keyboard and Next/Done actions. Preserve form input if saving fails.
- Close the location form only after DataStore has successfully committed; report storage errors via snackbar.
- Clear mismatched snapshots on location changes; cache matching includes full location equality, not only its ID.
- Fetch both services concurrently, retaining partial success without mixing old and new measurements.
- Keep cancellation as cancellation; keep fresh live results visible if only the disk-cache write fails.
- Bound OkHttp calls to 35 seconds.
- Show cached warnings on every data tab, including recent five-minute cache reuse.
- Require core air and weather inputs before recommending an activity; suppress current guidance for snapshots older than two hours or future-dated snapshots.
- Retain all advisor reasons so severe-weather details cannot disappear after four air-quality messages.
- Account for snow, freezing precipitation and thunderstorm weather codes.
- Rank only complete, future, lower-impact one-hour candidates; avoid zero-length or multi-hour sparse-candidate ranges.
- Remove the unsupported positive claim about measured visibility from cycling guidance.
- Preserve original forecast hour spacing when chart values are missing.
- Evaluate date/time formatting using the current locale instead of capturing the initial locale permanently.
- Disable cloud backup and device-transfer extraction of local app data with explicit Android backup rules. Disable cleartext network traffic.
- Add themed monochrome launcher-icon support.

## Build and delivery

- New release versionCode 2 / versionName 1.1.0.
- Replaced the huge Material Icons Extended dependency with core icons plus the 25 used extended-icon Kotlin sources, retaining Apache 2.0 headers and attribution.
- Added single-worker, low-memory Gradle settings and the official Gradle distribution SHA-256 pin.
- Expanded deterministic JVM tests to 39 and added two Compose instrumentation test cases.
- Added CI configuration, source/course traceability, real API evidence, install notes and pending device-acceptance checks.
- Rebuilt the application and test APKs from the updated sources; the old incoming APK is not redistributed as if it represented this release.
- Included all 13 user-supplied reference PDFs unchanged, plus a new concise assignment PDF and a detailed implementation report.

## Scope not added

No GPS, account system, cloud history, notifications, clinical personalization, fake sensor readings, random measurements, unrelated homework games, browser companion or server is included. Device/emulator execution and live weather availability are not claimed without evidence.
