# Structure — module index

| Module | Doc | Code touchpoints |
|---|---|---|
| app (shell) | `structure/app.md` | `app/LightLoggerApp.kt`, `MainActivity.kt` |
| data (store) | `structure/data.md` | `data/LightLoggerRepository.kt` |
| domain | `structure/domain.md` | `domain/SessionAnalyzer.kt`, `domain/model/DomainModels.kt` |
| sensor | `structure/sensor.md` | `sensor/AmbientLightMonitor.kt` |
| ui (components + screens + theme) | `structure/ui.md` | `ui/**` |

**Not documented as a module:** `core/` (Kotlin) — three tiny helpers folded
into `architecture.md` and referenced by `ui.md` / `data.md`.

**Chains that touch each module:** see `flows.md`. Every module above is
reached by at least one chain.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/ -->
