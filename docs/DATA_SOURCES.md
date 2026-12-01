# Internet data, processing and attribution

## What is collected

**Air quality:** current and hourly US AQI, European AQI, PM2.5, PM10 and ground-level ozone. Pollutant concentrations are displayed using the units returned by the provider, normally μg/m³.

**Weather:** current and hourly temperature, relative humidity, 10 m wind speed, precipitation and WMO weather code. Precipitation probability is requested from the hourly data only, not presented as a measured rainfall amount. Default units are °C, %, km/h and mm.

## Where it comes from

- Air: `https://air-quality-api.open-meteo.com/v1/air-quality`
- Weather: `https://api.open-meteo.com/v1/forecast`
- Air documentation: https://open-meteo.com/en/docs/air-quality-api
- Weather documentation: https://open-meteo.com/en/docs

Both services are queried with `latitude`, `longitude`, `timezone=auto` and `forecast_days=2`. The exact `current` and `hourly` field lists live in `AirQualityApiService.kt` and `WeatherApiService.kt`. Each user refresh starts two parallel HTTPS GET operations; a recently cached snapshot can avoid a request on initial load or location selection. No account, API key or custom backend is required for eligible non-commercial use. Provider access limits and terms still apply; the free API has no availability guarantee.

## Format and use

The REST-style Open APIs return **JSON**. Kotlin Serialization maps `current`, `current_units`, `hourly.time`, hourly value arrays, `timezone` and related metadata into nullable Kotlin DTOs. The repository aligns hourly array positions with timestamps using `getOrNull`, preserves null fields, and exposes up to 24 hours beginning at the model's current hour. It does not replace missing readings with zero.

When one service fails, the other service's new data remains visible with a warning. Fields from the failed service are left unavailable; they are not filled from an older snapshot. When both fail, only a snapshot matching the complete selected location may be displayed as cached. One latest snapshot is kept, not a per-city history.

The advisor requires a primary air indicator plus temperature, wind and precipitation and a snapshot no older than two hours. Time-window ranking requires complete matching future hourly inputs; the absence of a suitable candidate is shown explicitly.

## Models, not local sensors

Open-Meteo serves gridded atmospheric and weather model estimates and forecasts, not direct measurements from a street-level monitoring station. Its Air Quality API documents CAMS European and global atmospheric composition data. For Ulsan the global coverage is relevant; the European domain must not be advertised as Korean street-level precision. Interpolated hourly API output is not the same as the native model's temporal or spatial resolution. Check official local health and weather advisories when making decisions.

## Attribution and permitted use

Data provided by **Open-Meteo.com**, licensed under **Creative Commons Attribution 4.0 International**. Air-quality forecasts are based on **Copernicus Atmosphere Monitoring Service (CAMS)** data. Acknowledge Open-Meteo and CAMS when sharing or presenting the project. API access terms and the underlying data license are separate issues; check current provider terms before commercial deployment.

- https://open-meteo.com/
- https://open-meteo.com/en/terms
- https://creativecommons.org/licenses/by/4.0/
- https://atmosphere.copernicus.eu/

## Verification scope

See `verification/api-smoke-test.json` for the actual endpoint checks performed for this delivery. A passing parsing/unit test is not evidence that a public API is currently reachable. Captured JSON is verification evidence only and is **not bundled as a fake runtime data source**.

## Offline Korea place data (1.2.0)

Place names, alternate names and WGS84 coordinates are a filtered GeoNames KR extract retrieved 1 December 2026. There are 69,437 populated/admin geographic records across 17 regions, not 69,437 official cities. © GeoNames, CC BY 4.0, https://www.geonames.org/ . Filters and derived Korean/region labels are documented in `KOREA_LOCATIONS.md`; source and asset hashes are in `KOREA_CATALOG.json`. The catalog is not environmental sensor data and does not replace the live APIs. It is community-sourced and not guaranteed complete/current.
