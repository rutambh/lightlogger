# UI — tokens, components, assets

**Design language.** "Warm Meadow Editorial" — dark-first botanical editorial.
Full spec lives in `DESIGN.md` (left in place, see `INDEX.md` → Other sources).

**Token sources**

| File | Feeds |
|---|---|
| `tokens.json` | seed `#2E5E18`, light/dark Material 3 roles, contrast pairs |
| `android/.../ui/theme/GeneratedTheme.kt` | **generated** from `tokens.json`; DO NOT EDIT |
| `android/.../ui/theme/Theme.kt` | `MeadowColors` (38 extended roles) + `MeadowType` |

**Palette anchors** [Verified] (`Theme.kt`): light canvas `#FCFBFC`, dark canvas
`#11150F`, primary meadow `#2E5E18`/`#9CD67D`, solar amber `#AE8016`/`#EFC05B`,
dim logging `#060806` with text `#B5C7AE` / muted `#7C8E76`.

**Typography** [Verified] (`Theme.kt:300-336`): STIX Two Text for display
(appTitle 22sp, screenTitle 26sp, cardTitle 21sp), Arimo for body/labels, IBM
Plex Mono with `tnum` for numerals (luxHero 56sp, luxLarge 44sp, timer 40sp,
stat 11sp, axis 10sp).

**Spacing / radius** [Verified]: xs 4 / sm 8 / md 16 / lg 24 dp; card 24dp,
chip and button 999dp (pill).

**Component inventory** (`ui/components/`)

| Component | File | Notes |
|---|---|---|
| `AppLabelText` / `AppBodyText` / `AppHeadingText` / `AppCriticalText` | `AppText.kt` | the four text roles |
| `ReflowActionGroup` | `AppText.kt:88` | row → column above 1.3 font scale |
| `AppPillButton` / `AppTonalPillButton` / `AppOutlinePillButton` | `MeadowComponents.kt` | all ≥48dp, pill |
| `BrandMark` | `MeadowComponents.kt:139` | 16-ray starburst Canvas |
| `StatCapsule` / `StatPill` / `HeaderRow` | `MeadowComponents.kt` | mono stat pills, brand header |
| `CategoryBadge` / `MeadowBadge` | `CategoryBadge.kt` | icon + text, amber/meadow, 1dp border |
| `LuxCurveChart` + `ChartSeries` | `LuxCurveChart.kt` | dashed grid, gradient fill, glow, amber peak, content description |

**Icons.** Material `material-icons-extended`; category icons are
`BrightnessLow/Medium/High` and `WbSunny`.

**Fonts (bundled, OFL)** [Verified] `android/app/src/main/res/font/`:
`arimo.ttf`, `stix_two_text.ttf`, `ibm_plex_mono_{regular,medium,semibold,bold}.ttf`.
License texts in `reference/licenses/`. Bundled (not downloadable) so the app
stays offline.

**Adaptive rules** [Verified]: <600dp bottom bar, ≥600dp 92dp rail (never both);
spot grid `GridCells.Adaptive(minSize = 320.dp)`; live logging scrolls with a
viewport-height minimum so `Stop & Save` stays reachable at 200% text.

**Never hue-only** [Verified]: badges carry an icon and a label; the compare
legend repeats each series colour as a dot plus its name.

**Asset map.** No raster images. Everything is Canvas/vector + bundled fonts.
`reference/*.html` (`juice-design.html`, `revamp-preview.html`,
`style-preview.html`) are browser QA mirrors, not shipped assets.

<!-- verified: 2026-12-11 · no-git · tokens.json, DESIGN.md, android/app/src/main/kotlin/com/plant/lightlogger/ui/theme/Theme.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/theme/GeneratedTheme.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/components/ -->
