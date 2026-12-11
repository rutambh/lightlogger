# Roadmap — planned, not built

Append-only. Anything here is **not** current behaviour. Source: `plant.txt`
(requirements v0.1) and `reference/understand-first.md`.

**Built today:** spot CRUD, screen-on session logging with averaging, quick 30s
check, session result + zone breakdown, history with duration filters, two-log
compare (Pro-gated by log limit, not by flag), CSV export (Pro), delete-all.

## Not built (from `plant.txt`)

| ID | Item | Notes |
|---|---|---|
| FR-4.x | Plant browser + Good/OK/Poor matching | data exists only in `core/src/plants.rs` (160 plants); **no screen** |
| FR-4.4 | "Placed at this spot" tracking | Rust `place_plant` exists; no UI, no Kotlin model |
| FR-6.x | Calibration factor UI | Rust `set_calibration_factor` (0.1–10.0) exists; no Kotlin field, no UI |
| FR-5.1 | Multi-spot / seasonal compare | only same-`LogType` two-log compare exists |
| FR-7.2 | JSON backup & restore | Rust `export_backup_json` / `restore_backup_json` exist; no UI |
| FR-2.4 | "Until a set time" duration | only 30s / 1h / 4h / 12h / manual |
| — | Threshold editor | `thresholds` are persisted and stored, but no screen edits them |
| — | In-app billing | no billing SDK; Pro is a separate install linked from Lite |
| — | Foreground-service all-day mode | flagged as a v1.1 candidate in `plant.txt` §5.2 |

## Open questions (from `plant.txt` §14)

1. Is screen-on logging acceptable, or is a foreground-service mode needed?
2. Where does the plant data come from, and what are its licensing terms?
3. Should Pro require `INTERNET` for Play Billing, or stay link-based?
4. How should readings above the sensor's range be shown? (partially answered:
   the app shows a saturation banner and a "real brightness may be higher" note)

## Unresolved divergences

- Play package IDs `com.rutambh.lux` / `com.rutambh.lux.pro` vs the code's
  `com.plant.lightlogger(.lite/.pro)`.
- Display names "Light Logger - Lux Meter" / "Light Logger Pro - Lux Meter" vs
  the code's `Light Logger Lite` / `Light Logger Pro`.
- Whether the Rust core is the intended future storage/analytics layer.

## 2026-12-11 — Direction change: general light logger

The product is no longer plant-focused. The plant table, plant matching,
placed-plant tracking, and the unwired Rust core were removed; the code
references in the rows above no longer exist. The FR-4.x / FR-4.4 rows are
superseded (dropped, not planned), and the open question
"whether the Rust core is the intended future storage/analytics layer" is
resolved: it is not; the crate was deleted.

FR-6.x (calibration UI) and FR-7.2 (backup/restore) remain unbuilt ideas with no
code; any future work starts in Kotlin.

## 2026-12-11 — Store identity finalized

Lite is `com.rutambh.lux` / "Light Logger - Lux Meter"; Pro is
`com.rutambh.lux.pro` / "Light Logger Pro - Lux Meter". The earlier divergence
note above is resolved. Changing applicationId makes these fresh installs —
existing `com.plant.lightlogger.*` builds do not upgrade into them.
