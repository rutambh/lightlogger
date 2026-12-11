# Architecture

**Stack.** Native Android, Kotlin 2.1.0, Jetpack Compose (BOM `2025.05.00`),
Material 3, AGP 8.5.1. compileSdk/targetSdk 36, minSdk 26, Java 17. Persistence
is a single JSON file — **not** Room/SQLite. No app-authored native code and no
FFI; the only `.so` files come from Compose (`libandroidx.graphics.path.so`).

**Responsive strategy.** `LightLoggerApp` measures its own width with
`BoxWithConstraints`; `maxWidth >= 600.dp` switches the bottom bar to the left
rail. No adaptive/window-size library is bundled, so phones, tablets, foldables,
split-screen and freeform windows all follow the real layout width.

**Real tree (load-bearing).**

```text
android/app/src/main/kotlin/com/plant/lightlogger/
├── MainActivity.kt              edge-to-edge window + system-bar painting
├── app/LightLoggerApp.kt        shell: tabs, navigation, back stack, sheet
├── core/                        EditionFlags, LuxFormat, SessionFormatting
├── data/LightLoggerRepository.kt JSON store, StateFlows, CRUD, CSV
├── domain/                      SessionAnalyzer + DomainModels (pure Kotlin)
├── sensor/AmbientLightMonitor.kt TYPE_LIGHT adapter, averaging, battery
└── ui/  components/  screens/  theme/
```

**State model.** One process-lifetime `LightLoggerRepository` is built in
`MainActivity.kt:25` and passed down. It exposes three `StateFlow`s — `spots`,
`sessions`, `thresholds` — collected in `LightLoggerApp.kt:87-89`. Screen-local
state (tab, dialogs, in-flight logging config) lives in `remember` at
`LightLoggerApp.kt:91-97`. There is no ViewModel, no DI, no navigation library.

**Module boundaries (dependency direction).**

```text
ui/screens ──▶ ui/components ──▶ ui/theme
     ├────────▶ domain, core, sensor
app  ──▶ ui/screens, data, sensor
data ──▶ domain, core
domain ──▶ domain/model only
```

Rules that hold: `domain` imports no Android/Compose/storage; `data` owns the
only file; `ui/components` never imports a screen or the repository.

**Editions.** Compile-time `BuildConfig.EDITION` gates every Pro feature in
`EditionFlags.kt`; Kotlin is the only implementation.

**Debt / breaks.**

- `thresholds` are persisted and editable in the store, but no screen edits them.
- Settings copy claims readings are "normalized against your device hardware
  range"; no such normalization exists in `AmbientLightMonitor.kt`.
- CSV export writes to `cacheDir/exports` and never cleans up after sharing.
- Lite trims stored sessions on save/load only (`storedSessionLimit`).

<!-- verified: 2026-12-11 · no-git · android/app/build.gradle.kts, android/app/src/main/kotlin/com/plant/lightlogger/MainActivity.kt, android/app/src/main/kotlin/com/plant/lightlogger/app/LightLoggerApp.kt, android/app/src/main/kotlin/com/plant/lightlogger/data/LightLoggerRepository.kt, android/app/src/main/kotlin/com/plant/lightlogger/core/EditionFlags.kt -->
