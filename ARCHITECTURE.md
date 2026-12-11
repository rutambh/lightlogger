# Architecture — Light Logger

The Android app is a single-module Compose application split by responsibility. Packages
are intentionally flat inside each layer so a feature can be found by name without
digging through unrelated code.

## Package map

```text
android/app/src/main/kotlin/com/plant/lightlogger/
├── MainActivity.kt                 Activity entry point, edge-to-edge window painting
├── app/
│   └── LightLoggerApp.kt           App shell: tabs, navigation, back stack, setup sheet
├── core/
│   ├── EditionFlags.kt             Lite / Pro capability gates in one place
│   ├── LuxFormat.kt                Integer-only lux formatting (no separators/dots)
│   └── SessionFormatting.kt        Log display name + timestamp formatting
├── data/
│   └── LightLoggerRepository.kt    JSON persistence, state flows, session/spot CRUD
├── domain/
│   ├── SessionAnalyzer.kt          Pure peak / average / median / category statistics
│   └── model/
│       └── DomainModels.kt         Spot, Session, Sample, LogType, thresholds, stats
├── sensor/
│   └── AmbientLightMonitor.kt      Ambient light sensor hardware adapter
└── ui/
    ├── components/                 Reusable Compose primitives
    │   ├── AppText.kt              Label / body / heading / critical text roles
    │   ├── CategoryBadge.kt        Light-category and generic meadow badges
    │   ├── LuxCurveChart.kt        Canvas area chart (axes, bands, peak marker)
    │   └── MeadowComponents.kt     Pill buttons, brand mark, stat capsules
    ├── screens/
    │   ├── spots/SpotsScreen.kt    Live sensor hero, spot cards, quick checks
    │   ├── history/HistoryScreen.kt Duration tabs, log cards, compare selection
    │   ├── compare/CompareScreen.kt Two-log overlay chart and stat summary
    │   ├── logging/                Live logging canvas + duration setup sheet
    │   ├── result/SessionResultScreen.kt Saved-session detail and CSV export
    │   ├── settings/SettingsScreen.kt    Edition, privacy, delete-all
    │   └── settings/DisclaimerScreen.kt  Full legal disclaimer text
    └── theme/
        ├── GeneratedTheme.kt       Material 3 colour roles from tokens.json
        └── Theme.kt                Meadow tokens, typography, composition locals
```

## Dependency direction

```text
ui/screens ──▶ ui/components ──▶ ui/theme
     │
     ├────────▶ domain (SessionAnalyzer, models)
     ├────────▶ core   (EditionFlags, formatting)
     └────────▶ sensor (live readings only on Spots/Logging)

app ──▶ ui/screens, data, sensor
data ──▶ domain, core
domain ──▶ domain/model only
```

Rules kept by the split:

- `domain` has no Android, Compose, or storage imports; `SessionAnalyzer` can run in a
  plain unit test.
- `data` owns the only JSON file (`filesDir/light_logger_store.json`) and exposes
  `StateFlow`s. Screens never read or write storage directly.
- `core` holds cross-cutting helpers that both UI and data need (edition gates,
  number/time formatting).
- `app` owns navigation and transient screen state; feature screens receive data and
  callbacks, which keeps them previewable and reorderable.
- `ui/components` never imports a screen or the repository.

## Log duration model

`Session.plannedDurationMinutes` records the setup-sheet choice (`-1` = 30s quick
check, `0` = manual stop, positive values = 1/4/12-hour sessions). `Session.logType`
maps that value to `LogType`; sessions saved before the field existed fall back to a
recorded-span inference so upgrades keep working. History uses `LogType` for its
duration tabs and refuses to compare logs from different tabs.

## Persistence compatibility

Sessions are stored as JSON. New fields (`label`, `note`, `plannedDurationMinutes`)
are optional when loading, so old stores open without migration. Lite trims stored
sessions to its history limit when saving and loading; Pro keeps the archive.
