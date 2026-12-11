# Module — ui (components, screens, theme)

**Responsibility.** Everything rendered: reusable Compose primitives, the feature
screens, and the design-token layer.

## Sub-layers

| Layer | Files | Rule |
|---|---|---|
| `ui/theme` | `Theme.kt`, `GeneratedTheme.kt` | provides `LocalMeadowColors`, `LocalMeadowTypography`, Material 3 scheme |
| `ui/components` | `AppText.kt`, `MeadowComponents.kt`, `CategoryBadge.kt`, `LuxCurveChart.kt` | never imports a screen or the repository |
| `ui/screens` | `spots/`, `history/`, `compare/`, `logging/`, `result/`, `settings/` | receive data + callbacks only |

**Theme** [Verified]. `Theme.kt` defines `MeadowColors` (38 roles) and
`MeadowType` (11 styles), selects light/dark from `isSystemInDarkTheme()`, and
`buildColorScheme` overlays Meadow roles onto `GeneratedTheme.kt` (which is
generated from `tokens.json` and marked DO-NOT-EDIT). Fonts are bundled:
STIX Two Text (serif), Arimo (sans), IBM Plex Mono (`tnum` numerals).

**Text roles** [Verified] (`AppText.kt`): `AppLabelText` single-line+ellipsis,
`AppBodyText` wraps, `AppHeadingText` max 2 lines, `AppCriticalText` unlimited
(never truncates), `ReflowActionGroup` switches row→column above 1.3 font scale.

**Components** [Verified]: three pill buttons (primary/tonal/outline, all
`heightIn(min = 48.dp)`), `BrandMark` (16-ray starburst Canvas),
`StatCapsule`/`StatPill`, `HeaderRow`, `CategoryBadge`/`MeadowBadge`
(icon + text, never hue-only), `LuxCurveChart` (dashed grid, gradient area,
2.25dp stroke + glow, amber peak dot, content description).

**Screens** [Verified]:

| Screen | Notes |
|---|---|
| `spots/SpotsScreen` | `LazyVerticalGrid` adaptive 320dp; live sensor hero with log10 meter; spot cards; add/edit dialog; Lite limit dialog |
| `history/HistoryScreen` | `historyLimit` cap, `LogType` chips, max-2 same-type selection, delete confirm |
| `compare/CompareScreen` | two-series overlay, legend, peak-delta note, per-log stats |
| `logging/LiveLoggingScreen` | near-black `#060806`, keep-screen-on, brightness 0.01, 1s tick, sampling loop, saturation + low-battery banners, `Stop & Save` |
| `logging/SessionSetupSheet` | `ModalBottomSheet`, duration/interval chips, placement tip |
| `result/SessionResultScreen` | median hero, zone breakdown, saturation note, Pro CSV export |
| `settings/SettingsScreen` | edition copy, about/privacy, delete-all confirm, disclaimer link |
| `settings/DisclaimerScreen` | scrollable legal disclaimer opened from Settings; 17 blocks rendered verbatim |

**Breaks / debt.** No calibration or threshold editor screen exists. No plant
browser. Compare is limited to exactly two same-type logs.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/ui/theme/Theme.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/theme/GeneratedTheme.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/components/AppText.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/components/MeadowComponents.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/components/LuxCurveChart.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/ -->
