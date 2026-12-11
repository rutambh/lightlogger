# Product — what Light Logger promises and forbids

**Promise.** [Verified] Measure how much light a named spot receives over time,
offline, with zero permissions, and classify it. The app is a general-purpose
light logger and makes no horticultural or PAR claims.

**Glossary**

| Term | Meaning |
|---|---|
| Spot | a named location (`Spot`: id, name, note, createdAt) |
| Session / log | one recording window at a spot (`Session`) |
| Sample | one averaged lux reading inside a session |
| Category | `Low` / `Medium` / `BrightIndirect` / `Direct`, from the session **median** |
| Light hours | time at or above `lightHourMinLux` (default 500 lx) |
| Edition | compile-time `lite` or `pro` |

**Category thresholds** (defaults, `DomainModels.kt:10-15`): Low < 500,
Medium < 2500, BrightIndirect < 10000, else Direct. [Verified]

**Free vs Pro** [Verified] (`EditionFlags.kt`):

| Capability | Lite | Pro |
|---|---|---|
| Spots | 1 | unlimited |
| History logs shown | 2 | 20 |
| Stored sessions | 2 | full archive |
| CSV export | no | yes |

**Upgrade path** [Verified]: no startup upsell. The dialog appears only when a
Pro-gated action is tapped (`SpotsScreen.kt:129`). If Pro is installed, the
button reads "Open Pro" and launches it; otherwise it opens the Play listing
(`EditionFlags.kt:39-54`). The `<queries>` element in the manifest enables the
install check on Android 11+.

**Honesty rules stated in-product** [Verified]: Settings says readings are
relative to the phone's sensor and warns against treating lux as PAR; the result
screen flags saturated readings as "real brightness may be higher".

**Forbidden in v1** [Verified]: PAR/PPFD accuracy claims, plant suitability
matching or plant identification, watering reminders, weather/sun-position APIs,
AI recommendations.

**Store identity (final)** [Verified]: package IDs `com.rutambh.lux` (Lite) and
`com.rutambh.lux.pro` (Pro); display names "Light Logger - Lux Meter" and
"Light Logger Pro - Lux Meter". There is no billing SDK — the upgrade path is a
Play Store link, or launching an installed Pro app.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/core/EditionFlags.kt, android/app/src/main/kotlin/com/plant/lightlogger/domain/model/DomainModels.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/spots/SpotsScreen.kt, android/app/src/main/AndroidManifest.xml -->
