# Changelog

Entries are appended, never reset, pruned, or reordered.

### 2026-12-11 — Bootstrap documentation set (add mode)
**Task:** document the project per the project-docs-protocol
**Changed:** created `docs/` (17 files: INDEX, overview, architecture, flows,
structure/INDEX + 6 module docs, product, ui, data, build, decisions, roadmap),
plus `AGENTS.md`, `CLAUDE.md`, `CHANGELOG.md`. Nothing existing was deleted or
modified.
**Files:** docs/**, AGENTS.md, CLAUDE.md, CHANGELOG.md

### 2026-12-11 — Important disclaimer page
**Task:** Add an `Important disclaimer` tab at the end of Settings that opens the supplied legal text verbatim. · **Changed:** New `DisclaimerScreen` renders the 17 supplied text blocks with no edits; Settings gains a last `SettingsLinkCard` row that opens it; app shell treats it as a one-level overlay (chrome hidden, Back returns to Settings). · **Files:** android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/settings/DisclaimerScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/settings/SettingsScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/app/LightLoggerApp.kt

### 2026-12-11 — Removed the unwired Rust core after scope clarification
**Task:** Confirm the app is a general light logger, not a plant-suitability tool, and remove the Rust core. · **Changed:** Deleted `core/` (Cargo.toml, lib.rs, plants.rs); cleaned Rust/UniFFI/JNA references from ProGuard, AGENTS, docs and reference notes; kept the three phone ABI filters; reworded two plant/calibration-era copy strings; recorded the scope decision in `decisions.md` and `roadmap.md`. · **Files:** core/**, android/app/build.gradle.kts, android/app/proguard-rules.pro, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/spots/SpotsScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/settings/SettingsScreen.kt, AGENTS.md, docs/INDEX.md, docs/overview.md, docs/architecture.md, docs/build.md, docs/product.md, docs/roadmap.md, docs/decisions.md, docs/structure/INDEX.md, docs/structure/app.md, docs/structure/domain.md, docs/structure/ui.md, docs/structure/core-rust.md (deleted), reference/android-release-checklist.md, reference/lite-pro-editions-report.md, reference/understand-first.md

### 2026-12-11 — Final app identity: com.rutambh.lux / Light Logger - Lux Meter
**Task:** Apply the final package IDs and display names. · **Changed:** Lite is `com.rutambh.lux` / "Light Logger - Lux Meter"; Pro is `com.rutambh.lux.pro` / "Light Logger Pro - Lux Meter"; Pro detection and the store URL point at the new package; stale "Light Logger Lite/Pro" copy now says Lite/Pro edition; docs and design notes treat the identity as final. Kotlin namespace unchanged. · **Files:** android/app/build.gradle.kts, android/app/src/main/AndroidManifest.xml, android/app/src/main/kotlin/com/plant/lightlogger/core/EditionFlags.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/spots/SpotsScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/settings/SettingsScreen.kt, AGENTS.md, ARCHITECTURE.md, DESIGN.md, docs/INDEX.md, docs/overview.md, docs/architecture.md, docs/build.md, docs/product.md, docs/roadmap.md, docs/decisions.md, reference/android-release-checklist.md, reference/lite-pro-editions-report.md

### 2026-12-11 — Docs verification pass after identity + core removal
**Task:** `update the docs` — re-check every path, claim and command in `docs/` against the code. · **Changed:** Confirmed package IDs, display names, `EditionFlags` Pro URL, the `<queries>` package, and the absence of `core/` all match the docs; confirmed the DisclaimerScreen overlay is documented in `structure/app.md` and `structure/ui.md`. Corrected two APK size figures (release 1.80 → 1.72 MB, debug 16.8 → 16.1 MB) to match `apk/`. No other stale claims found; `decisions.md` and `roadmap.md` left append-only — their 2026-12-11 entries already supersede the seed rows. · **Files:** docs/overview.md, docs/build.md, CHANGELOG.md
