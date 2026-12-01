# Transparent activity-advisor rules (v1.2.0; production rules unchanged from v1.1.0)

These are **developer-defined academic planning heuristics**, not a clinically validated score, official health policy, an emergency-warning service or a claim that an activity is safe. Source: `ActivityAdvisorEngine.kt`. Follow official local advisories.

## Required current inputs

At least US AQI or a finite nonnegative PM2.5 value, plus finite temperature, finite nonnegative wind speed and finite nonnegative precipitation. A snapshot older than two hours, or future-dated by the device clock, is unsuitable for current advice. Missing required values produce `UNAVAILABLE` for all four activities. Secondary pollutants and weather code add warnings when present; their absence does not prove good conditions. The current precipitation probability note uses the first available current-model-hour forecast.

## Activity-specific thresholds

AQI is compared with `>` (strictly above). Wind is compared with `>=`.

| Activity | AQI caution above | AQI limit above | Wind caution at km/h | Wind limit at km/h |
|---|---:|---:|---:|---:|
| Walking | 100 | 150 | 35 | 47 |
| Jogging | 75 | 125 | 30 | 42 |
| Cycling | 85 | 135 | 25 | 37 |
| General outdoors | 100 | 150 | 38 | 50 |

Additional flags, applied to every activity:

- PM2.5 at least 25 μg/m³: caution; at least 55.5: limit.
- PM10 at least 100 μg/m³ or ozone at least 140 μg/m³: caution.
- Temperature at least 28 °C or at most 3 °C: caution; at least 33 °C or at most −5 °C: limit.
- Current precipitation at least 1.5 mm: limit. Any lesser positive amount or forecast probability at least 60%: caution.
- WMO codes 56, 57, 66, 67, 71, 73, 75, 77, 85, 86, 95, 96, 99: limit (freezing precipitation, snow or thunderstorms).
- The strongest flag wins. Every generated explanation is retained; severe weather reasons are not cut off after the first four air-quality notes.
- The overall outlook is recommended only if all activities are recommended. It is limit if at least one is limited and none are recommended; otherwise mixed activity conditions produce caution. This aggregate must not replace the individual activity notes.

## Future one-hour suggestion

Join air and weather by local ISO timestamp. Evaluate only future hours in the next 18 hours in the returned IANA location time zone. Require reported AQI, temperature, wind, rain probability and precipitation amount. Skip an hour unless:

- AQI is in 0..100;
- rain probability is in 0..59%;
- wind is in 0..29.9 km/h;
- temperature is in 5..27.9 °C;
- precipitation is in 0..0.5 mm;
- any known PM2.5 is below 25, PM10 below 100 and ozone below 140;
- any known weather code is not one of the adverse codes above.

Rank eligible hours by **AQI + 0.8 × rain probability + 0.6 × wind speed**. Lower is preferred. These weights are an interpretable project choice, not a published standard. The displayed interval is exactly the chosen start plus one hour, never the next sparse candidate several hours away. No candidate means no invented window. A lower-impact hour is not a guarantee of safety and may still warrant caution for an individual activity or sensitive user.

## Limitations

The app does not know a person's medical history, pollution sensitivity, exertion duration, route, elevation, hydration, road grip, visibility or lightning proximity. Forecasts can be wrong. The interface is English with Korean/English place search, uses catalog/manual locations rather than GPS and has no background notifications. Advice is recalculated when a snapshot is loaded or refreshed; the displayed fetch time must always be considered.
