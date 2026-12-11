# Module — app (shell & navigation)

**Responsibility.** Owns the activity entry point, the tab shell, the overlay
screens (logging / compare / result / disclaimer), the setup bottom sheet, back
handling, and the two navigation chrome variants (bottom bar vs rail).

**Key symbols**

| Symbol | Location | Role |
|---|---|---|
| `MainActivity` | `MainActivity.kt:21` | builds `LightLoggerRepository` + `AmbientLightMonitor`, sets content |
| `SystemBarsEffect` | `MainActivity.kt:47` | paints window background, sets bar icon polarity |
| `LightLoggerApp` | `LightLoggerApp.kt:80` | the whole app shell |
| `TopTab` | `LightLoggerApp.kt:73` | `Spots` / `History` / `Settings` |
| `MeadowNavBar` / `MeadowNavRail` | `:315` / `:349` | <600dp bar, ≥600dp 92dp rail |
| `MeadowNavItem` | `:378` | 48×28dp pill indicator, `Role.Tab` |

**State it owns** (`LightLoggerApp.kt:90-98`): `currentTab`, `setupForSpot`,
`showSetupSheet`, `activeLoggingConfig`, `activeResult`, `compareSessions`,
`selectedSessionIds`, `showDisclaimer`, `showCancelLoggingConfirm`. [Verified]

**Routing precedence** (`:182-213`): logging beats everything, then disclaimer,
then compare, then result, then the active tab. Chrome (nav bar/rail) is hidden
while any overlay is up (`showChrome`, `:104`).

**Back behaviour** (`:107-113`): logging → confirm-discard; compare → clear;
result → clear; disclaimer → close; otherwise non-Spots tab → Spots. The app
never exits on back.

**Boundary rules.** [Verified] It passes data and callbacks down; screens never
reach for the repository. It is the only place `repository` and `monitor` are
constructed (`MainActivity.kt:25-26`).

**Breaks / debt.** Quick-check auto-creates a `"Quick Check"` spot when no spot
exists (`:127-129`), which silently consumes Lite's single spot. No error path
if `createSpot` fails there (`getOrNull()`).

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/MainActivity.kt, android/app/src/main/kotlin/com/plant/lightlogger/app/LightLoggerApp.kt -->
