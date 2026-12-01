# Start here — BreatheWise 1.2.0

## For the assignment submission

Submit **`docs/BreatheWise_Project_Description.pdf`** when the portal asks only for the application's features, goals and Internet data collection. The longer **`docs/BreatheWise_Project_Report.pdf`** provides implementation details, course traceability, algorithms, build evidence and an acceptance checklist.

## For Android Studio

1. Extract the entire archive to a normal local folder.
2. Open **BreatheWise**, the folder containing `settings.gradle.kts` and `gradlew`.
3. Set the **Gradle JDK to Java 17**. Install SDK Platform 35 and Build-Tools 35.0.0.
4. Allow the first Gradle sync to download dependencies. No API key or backend setup is needed.
5. Start an emulator or connect an Android 8.0 / API 26+ device. Run the `app` configuration.
6. Choose a city under Locations, or enter valid decimal coordinates. Use Refresh if the provider is temporarily unavailable.
7. Use the top-right More options menu for the Field Guide, Settings, About and native sharing.

Tap the city name in the app bar → choose a province from the dropdown → Search city, town or neighborhood → type English or Korean. All 69,437 catalog records remain reachable through search and Show more. Place search, Field Guide and Settings work offline; never-fetched environmental conditions do not.

## APKs

- `apks/BreatheWise-1.2.0-debug.apk`: freshly built application from this source.
- `apks/BreatheWise-1.2.0-debug-androidTest.apk`: instrumentation-test package, not the app to launch normally.

Debug signing is for development. If Android reports a signature mismatch with a previously installed BreatheWise APK, rebuild/install with your own debug key or uninstall the old copy first (uninstalling erases its local data). The project does not include the packaging environment's private signing key.

## Do not confuse the files

- `docs/reference-pdfs/`: the original course and project PDFs supplied by the user, unchanged.
- `docs/verification/`: build/test/API evidence; not a runtime sample-data source.
- `third-party/`: icon-license attribution, not application business logic.
- `app/src/test/`: deterministic unit-test inputs, never loaded by production screens.
- `app/src/androidTest/`: Compose device tests; run them with a connected device.

No browser companion, Python web server or obsolete APK is included in this package.
