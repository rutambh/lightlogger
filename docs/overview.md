# Overview — Light Logger

**What it is.** An offline Android app that records ambient light (lux) at a
named spot over time, then shows the day's light curve, a light category, and
summary statistics. It is a *spot light profiler*, not a single-reading lux meter.

**Product direction.** A general-purpose light logger. The app does not recommend
plants or judge light suitability; the earlier plant requirements and the unwired
Rust core were removed on 2026-12-11. `plant.txt` is kept only as the historical
v0.1 requirements document.

**Editions** — two compile-time Gradle flavors, one flags home
(`core/EditionFlags.kt`):

| | Lite | Pro |
|---|---|---|
| applicationId | `com.rutambh.lux` | `com.rutambh.lux.pro` |
| Spots | 1 | unlimited |
| History logs shown / kept | 2 | 20 |
| CSV export | no | yes |
| `app_name` resource | `Light Logger - Lux Meter` | `Light Logger Pro - Lux Meter` |

**Status.** Shipped Kotlin app (APKs in `apk/`). One Gradle module `:app`,
Kotlin/Compose only: no app-authored native code and no FFI. (Compose bundles a
small `libandroidx.graphics.path.so` for three phone ABIs.) Release APK is about
1.72 MB per edition (debug ≈ 16.1 MB).

**Out of scope today** (no code): calibration-factor UI, JSON backup/restore,
seasonal compare, threshold editor, in-app billing, foreground-service all-day
logging.

**Audience:** `General` — 16sp body, 48dp touch targets, 4.5:1 text contrast.

**Store identity (final).** Both `applicationId`s and launcher labels are final
as of 2026-12-11. The Kotlin namespace stays `com.plant.lightlogger` internally,
so source imports and the `R`/`BuildConfig` classes are unchanged; it is not
user-visible.

<!-- verified: 2026-12-11 · no-git · android/app/build.gradle.kts, android/app/src/main/AndroidManifest.xml, android/app/src/main/kotlin/com/plant/lightlogger/core/EditionFlags.kt, plant.txt -->
