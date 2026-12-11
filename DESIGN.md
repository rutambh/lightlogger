---
app: Light Logger
audienceProfile: General
seedHex: "#2E5E18"
styleDirection: "Warm Meadow Editorial"
---

## 1. Overview & Atmosphere
- **App Summary:** *Light Logger* is a 100% offline Android ambient light (`TYPE_LIGHT`) profiler and spot light logger.
- **Audience Profile:** `General` (`16sp` body text, `48dp` minimum touch targets, `4.5:1` text contrast, `3.0:1` non-text UI & borders).
- **Visual Reference:** `reference/juice-design.html` — warm, dark-first botanical editorial: deep forest neutrals, meadow-green actions, solar-amber data accents, serif display type, mono numeric readouts, softly glowing sensor card and lux curve.
- **Supported Scripts / RTL:** English (LTR) only for v1.
- **Four-Axis Palette Choices:**
  1. **Hue structure:** Analogous chlorophyll meadow green (`#2E5E18` deep / `#9CD67D` light) with a warm solar-amber tertiary (`#C9971F` light / `#EFC05B` dark) reserved for peak light and locked/attention states.
  2. **Chroma and temperature:** Medium chroma; warm leaf-tinted neutrals (never pure black or pure white base surfaces). Dark mode is the signature look; light mode is an equally polished warm-paper counterpart.
  3. **Contrast tier:** Standard (`>= 4.5:1` text/actions, `>= 3.0:1` non-text UI).
  4. **Default polarity:** Dark-first palette (`#11150F` canvas) with a matching warm light palette (`#FCFBFC` canvas). Logging uses a dedicated ultra-dim near-black screen.
- **Audience Rationale:** Plant owners read this app beside bright windows and in dim evening rooms. Warm dark surfaces reduce glare at night, while the serif headings and mono lux numbers make it read like a calm lab notebook rather than a generic utility. Meadow-green actions and amber peaks stay semantically distinct even without hue (every state also carries an icon and label).

## 2. Color Tokens
```yaml
color:
  light:
    primary: "#2E5E18"
    onPrimary: "#FFFFFF"
    primaryContainer: "#EBF4E4"
    onPrimaryContainer: "#234A12"
    secondary: "#4B5D42"
    onSecondary: "#FBFDF9"
    secondaryContainer: "#E7EEE2"
    onSecondaryContainer: "#22351A"
    tertiary: "#7A5400"
    onTertiary: "#FFF8EC"
    surface: "#FCFBFC"
    onSurface: "#20251E"
    surfaceVariant: "#F6F5F5"
    onSurfaceVariant: "#5D635A"
    outline: "#848980"
    error: "#B3261E"
    onError: "#FCF8F7"
    success: "#24662E"
    onSuccess: "#F6FAF6"
    warning: "#7F5100"
    onWarning: "#FCF9F2"
    info: "#1C5C72"
    onInfo: "#F5FAFC"
  dark:
    primary: "#9CD67D"
    onPrimary: "#11150F"
    primaryContainer: "#234B10"
    onPrimaryContainer: "#CFE9BE"
    secondary: "#B9CCB0"
    onSecondary: "#1D2C17"
    secondaryContainer: "#34462D"
    onSecondaryContainer: "#D8E7CE"
    tertiary: "#EFC05B"
    onTertiary: "#342200"
    surface: "#11150F"
    onSurface: "#F3F6F0"
    surfaceVariant: "#21281E"
    onSurfaceVariant: "#A6B0A0"
    outline: "#768071"
    error: "#F2B8B5"
    onError: "#4C0F0B"
    success: "#83D68C"
    onSuccess: "#072B0E"
    warning: "#F2C56B"
    onWarning: "#3B2300"
    info: "#8FD0E8"
    onInfo: "#082936"
```

### Extended Meadow roles (Theme.kt → `MeadowColors`)
| Role | Light | Dark |
|---|---|---|
| canvas | `#FCFBFC` | `#11150F` |
| surface | `#F6F5F5` | `#1A2017` |
| card | `#FEFEFC` | `#21281E` |
| card elevated | `#F6F7F4` | `#283124` |
| pill / tonal | `#EBF4E4` | `#9CD67D` @ 16% |
| pill neutral | `#F3F4F1` | `#FFFFFF` @ 5% |
| ink primary | `#20251E` | `#F3F6F0` |
| ink secondary | `#5D635A` | `#A6B0A0` |
| ink muted (AA small text) | `#6B7169` | `#8B9586` |
| border subtle | `#E5E7E2` | `#9CD67D` @ 12% |
| border card | `#E6E8E3` | `#FFFFFF` @ 7% |
| chart stroke | `#2E5E18` | `#9CD67D` |
| solar amber | `#AE8016` | `#EFC05B` |
| amber badge bg / ink | `#FDF5E2` / `#8A6110` | `#EFC05B` @ 14% / `#EFC05B` |
| meadow badge bg / ink | `#ECF5E6` / `#2E5E18` | `#9CD67D` @ 14% / `#9CD67D` |
| dim logging bg / text / muted | `#060806` / `#B5C7AE` / `#7C8E76` | same |

**Extended-role contrast (smallest text size each role is used at):**

| Pair | Ratio | Requirement | Status |
|---|---|---|---|
| amber badge ink `#8A6110` on `#FDF5E2` (11.5sp) | 5.09:1 | 4.5:1 | PASS |
| meadow badge ink `#2E5E18` on `#ECF5E6` (11.5sp) | 6.87:1 | 4.5:1 | PASS |
| ink muted `#6B7169` on card `#FEFEFC` (11sp) | 4.96:1 | 4.5:1 | PASS |
| dim logging text `#B5C7AE` on `#060806` (body) | 11.24:1 | 4.5:1 | PASS |
| dim logging muted `#7C8E76` on `#060806` (14sp) | 5.73:1 | 4.5:1 | PASS |
| dark amber ink `#EFC05B` on `#EFC05B` @ 14% | 6.50:1 | 4.5:1 | PASS |
| dark meadow ink `#9CD67D` on `#9CD67D` @ 14% | 6.48:1 | 4.5:1 | PASS |
| dark ink muted `#8B9586` on card `#21281E` | 4.86:1 | 4.5:1 | PASS |
| light solar amber `#AE8016` on card `#FEFEFC` (peak dot, non-text) | 3.53:1 | 3.0:1 | PASS |
| dark solar amber `#EFC05B` on card `#21281E` (peak dot, non-text) | 8.91:1 | 3.0:1 | PASS |

## 3. Typography & Spacing Tokens
```yaml
typography:
  fontFamily:
    display: "STIX Two Text (bundled variable, OFL)"
    body: "Arimo (bundled variable, OFL)"
    numeric: "IBM Plex Mono (bundled static, OFL)"
  bodySize: "16sp"
  lineHeightMultiplier: 1.45
  roles:
    appTitle: "22sp serif, -0.5sp tracking"
    screenTitle: "26sp serif, -0.6sp tracking"
    cardTitle: "21sp serif, -0.4sp tracking"
    luxHero: "56sp mono, tabular, -2.4sp tracking"
    luxLarge: "44sp mono, tabular"
    statPill: "11sp mono, tabular"
    axis: "10sp mono, tabular"
spacing:
  xs: "4dp"
  sm: "8dp"
  md: "16dp"
  lg: "24dp"
radius:
  card: "24dp"
  chip: "999dp"
  button: "999dp"
```

## 4. Components
- **Top header:** radial starburst mark + serif app title, trailing tonal `+ Add Spot` pill. No raised app bar; the header sits on the canvas.
- **Live sensor hero:** 24dp card with bottom-right meadow radial glow, pulsing live dot, uppercase 11sp overline, category badge, 56sp mono lux with muted `lx`, 8dp log-scale meter (deep meadow → meadow → amber) with mono scale ticks, full-width primary pill CTA.
- **Spot card:** 24dp card, serif spot title + category badge, glowing area lux curve with dashed mono axes and amber peak marker, three neutral stat capsules (Peak / Avg / Points, identical to History), tonal `Start` and outline `30s Check` pills, muted edit/delete icon actions.
- **Primary / tonal / outline pills:** all pill-shaped and `heightIn(min = 48dp)`; tonal uses meadow @ 16% with meadow ink; outline uses a 1dp card border.
- **Category / level badges:** 999dp capsules with 1dp border, 11.5sp label, and a leading icon. Low and Direct use amber; Moderate and Bright use meadow. Never hue-only.
- **Bottom navigation:** 3 destinations (`Spots`, `History`, `Settings`), 48×28dp pill indicator behind the selected icon, 11sp labels. Medium/wide uses a left rail with the same pill language and drops the bottom bar.
- **History archive:** every saved log as a 24dp card — serif log title on its own line, timestamp and category badge on the next, its own lux curve, mono Peak / Avg / Points capsules, a `Compare` select chip and edit/delete icon actions. Duration tabs (`All` plus every duration present, e.g. `30s`, `1 hr`, `4 hrs`, `12 hrs`, `Manual`) filter the archive; a log can only be selected against another log of the same duration, and the `Compare selected logs` bar opens the overlay page. Lite lists the 2 most recent logs, Pro the 20 most recent. Deleting a log always asks for confirmation first.
- **Compare page:** back-arrow header, one overlay chart with meadow + amber series, a legend, a brighter-peak note, and per-log Peak / Average / Median capsules.
- **Spot grid:** `GridCells.Adaptive(minSize = 320.dp)` — one column on phones and compact tablets, two columns from ~840dp. Header and sensor hero always span the full grid.
- **Live logging:** near-black `#060806` canvas, mono timer and lux, dim meadow chart, single meadow `Stop & Save` pill.
- **Charts:** dashed 3/4 grid, left-aligned mono Y labels, clock-time X labels, 28%→0% area gradient, 2.25dp meadow stroke with soft glow, amber peak dot with halo. Spans under five minutes (30s quick checks) switch the X axis to `HH:mm:ss` so the tick labels differ; longer sessions stay on `HH:mm`. Peak/threshold semantics are also exposed via content description.

## 5. Contrast & CVD Report
Exact output from `uv run --no-project python validate_tokens.py tokens.json`:

```text
Token Validation Report — App: Light Logger | Profile: General
| Mode | Pair (fg / bg) | Role | Ratio | Required | Status |
|---|---|---|---|---|---|
| light | onSurface / surface | body | 15.13:1 | 4.5:1 | PASS |
| light | onSurfaceVariant / surface | secondary | 5.99:1 | 4.5:1 | PASS |
| light | onPrimary / primary | action | 7.69:1 | 4.5:1 | PASS |
| light | onPrimaryContainer / primaryContainer | action | 9.03:1 | 4.5:1 | PASS |
| light | onSecondary / secondary | action | 6.97:1 | 4.5:1 | PASS |
| light | onSecondaryContainer / secondaryContainer | action | 11.13:1 | 4.5:1 | PASS |
| light | onTertiary / tertiary | action | 6.43:1 | 4.5:1 | PASS |
| light | onError / error | action | 6.20:1 | 4.5:1 | PASS |
| light | onSuccess / success | action | 6.61:1 | 4.5:1 | PASS |
| light | onWarning / warning | action | 6.49:1 | 4.5:1 | PASS |
| light | onInfo / info | action | 7.07:1 | 4.5:1 | PASS |
| light | outline / surface | non_text | 3.47:1 | 3.0:1 | PASS |
| light (tritanopia) | error vs success | semantic | 1.15:1 | >=1.3:1 | WARN (confusable) |
| dark | onSurface / surface | body | 16.92:1 | 4.5:1 | PASS |
| dark | onSurfaceVariant / surface | secondary | 8.21:1 | 4.5:1 | PASS |
| dark | onPrimary / primary | action | 10.83:1 | 4.5:1 | PASS |
| dark | onPrimaryContainer / primaryContainer | action | 7.70:1 | 4.5:1 | PASS |
| dark | onSecondary / secondary | action | 8.65:1 | 4.5:1 | PASS |
| dark | onSecondaryContainer / secondaryContainer | action | 7.88:1 | 4.5:1 | PASS |
| dark | onTertiary / tertiary | action | 8.99:1 | 4.5:1 | PASS |
| dark | onError / error | action | 8.91:1 | 4.5:1 | PASS |
| dark | onSuccess / success | action | 8.79:1 | 4.5:1 | PASS |
| dark | onWarning / warning | action | 9.10:1 | 4.5:1 | PASS |
| dark | onInfo / info | action | 8.95:1 | 4.5:1 | PASS |
| dark | outline / surface | non_text | 4.48:1 | 3.0:1 | PASS |
| dark (protanopia) | error vs success | semantic | 1.10:1 | >=1.3:1 | WARN (confusable) |
| dark (deuteranopia) | error vs success | semantic | 1.11:1 | >=1.3:1 | WARN (confusable) |
| dark (tritanopia) | error vs success | semantic | 1.04:1 | >=1.3:1 | WARN (confusable) |

Summary: 0 failure(s).
```

## 6. Font & Asset Notes
- Bundled fonts live in `android/app/src/main/res/font/`: `arimo.ttf`, `stix_two_text.ttf`, `ibm_plex_mono_{regular,medium,semibold,bold}.ttf`.
- All three families are licensed under the SIL Open Font License; license texts are stored in `reference/licenses/`.
- Fonts are bundled (not downloadable) so the app stays fully offline and renders identically without Play services.

## 7. Layout & Accessibility Rules
- **Touch targets:** every button, chip, icon button, and nav destination is ≥ 48dp (primary pills 48dp, `Stop & Save` 52dp). Nav items are ≥ 48dp tall even though the pill indicator itself is 48×28dp.
- **Reflow at font scale > 1.3:** the header lockup, sensor-card header, spot-card header, action pairs, stat strips, result badge row, and result stat strip stack vertically. Nothing shrinks to fit and no label is clipped mid-word.
- **Text roles:** labels (chrome, badges, chips, nav) are single-line with ellipsis inside a bounded width; body wraps; headings cap at 2 lines; critical values (live lux, timer, `Stop & Save`, saturation and low-battery warnings, delete confirmation) never truncate.
- **Critical live screen:** the dim logging layout scrolls when content exceeds the viewport, so the `Stop & Save` action stays reachable at 200% text on short screens. The setup bottom sheet scrolls for the same reason.
- **Wide screens:** ≥ 600dp swaps the bottom bar for a 92dp rail; the spot grid adapts from one to two columns at 320dp minimum card width.
- **Edge-to-edge:** the canvas paints behind the status and navigation bars, and the window background matches the theme canvas (light `#FCFBFC` / dark `#11150F`), so the phone's status bar and gesture area stay visible with legible icons in both modes.
- **Numbers:** lux values render as plain integers — no thousands separators, no decimal points, and never an ellipsis; stat capsule labels sit above their value so the number always has full width.
- **Never hue-only:** category badges pair colour with an icon and a text label; the compare legend repeats each log's colour as a dot plus its name.
- **Preview:** `reference/revamp-preview.html` mirrors these rules in a browser (light/dark, Lite/Pro, 360/412/600/840dp, 100–200% text) for fast visual QA without a device.
