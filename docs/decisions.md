# Decisions — why things are the way they are

Append-only. Never rewritten or pruned. New decisions are appended.

## 2026-12-11 — Seeded from the code at first documentation

- **JSON file over Room/SQLite.** `data/LightLoggerRepository.kt` persists one
  `filesDir/light_logger_store.json` with a manual `org.json` codec and atomic
  tmp+rename. Rationale: tiny record count, zero permissions, no migration tooling.
- **Compile-time editions, not runtime paywall.** `BuildConfig.EDITION` + the
  single `EditionFlags` object gate every Pro feature; the Rust twin enforces the
  same gates at the domain boundary. Rationale: no billing SDK, no network.
- **Upgrade sells by linking to a second app, not by in-app purchase.** Lite
  detects an installed Pro via `<queries>` and launches it, else opens the Play
  listing. Rationale: keeps v1 fully offline and permission-free.
- **Median, not peak, decides the category.** `SessionAnalyzer` computes the
  median over daytime (≥10 lx) samples so brief sun spikes do not reclassify a
  session.
- **Screen-on logging instead of a foreground service.** `LiveLoggingScreen`
  uses `FLAG_KEEP_SCREEN_ON` + brightness 0.01 rather than a notification-driven
  service, avoiding `FOREGROUND_SERVICE`/`POST_NOTIFICATIONS`.
- **Dedicated ultra-dim logging canvas.** `#060806` in both themes, to avoid the
  app's own light contaminating the measurement.
- **Bundled OFL fonts, no downloadable fonts.** Keeps the app fully offline and
  Play-services-free.
- **Zero permissions by design.** The manifest declares none; the light sensor
  needs none.
- **Rust core kept in-tree but unwired.** `core/` (UniFFI) duplicates the
  Kotlin statistics and holds the plant table, but no bindings or JNI libs are
  generated. [Open question: is the intent to migrate to it?]
- **`.gitignore` excludes `reference/` and `apk/`.** Design QA material and
  built binaries are treated as non-source.

## 2026-12-11 — Product narrowed to a general light logger; Rust core removed

- The app is a spot light profiler for general use, not a plant-suitability tool.
  Plant matching, placed plants, and the 160-plant table are out of scope.
- `core/` (Rust/UniFFI) was deleted. It was never linked, its unique content was
  the plant table, and its statistics/store duplicated Kotlin. The copies had
  already diverged (store filename, Lite retention, calibration field).
- Kotlin is the only implementation and the single source of truth.
- The `com.plant.lightlogger` namespace and the `plant.txt` filename are kept as
  historical naming artifacts to preserve app identity; they do not define scope.

## 2026-12-11 — Final store identity

- Lite: package `com.rutambh.lux`, name "Light Logger - Lux Meter".
- Pro: package `com.rutambh.lux.pro`, name "Light Logger Pro - Lux Meter".
- The Kotlin namespace stays `com.plant.lightlogger`; it is internal, not
  user-visible, and renaming it would churn every file for no gain.
- These applicationIds are new installs. Builds signed under
  `com.plant.lightlogger.*` do not upgrade into them and their local data is not
  carried over.
