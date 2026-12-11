# Data — store shape, schema, compatibility

**Storage.** One JSON file per install, owned entirely by
`LightLoggerRepository`. **No Room, no SQLite, no migrations, no encryption.**

| | |
|---|---|
| Path | `context.filesDir/light_logger_store.json` |
| Codec | manual `org.json` (`serializeState` / `deserializeState`) |
| Write | atomic: write `.tmp`, then `renameTo` |
| Read | `init` block, `runCatching` (silent on failure) |
| Backup | `android:allowBackup="false"` — excluded from Android backup |

**Top-level document** [Verified] (`LightLoggerRepository.kt:158-193`):

```jsonc
{
  "seq": 12,                          // monotonic id counter
  "thresholds": { "lowMax": 500.0, "mediumMax": 2500.0,
                  "brightMax": 10000.0, "lightHourMinLux": 500.0 },
  "spots": [ { "id", "name", "note", "createdAtMs" } ],
  "sessions": [ { "id", "spotId", "startTimeMs", "endTimeMs",
                  "intervalSeconds", "isPartial", "category",
                  "label", "note", "plannedDurationMinutes?",
                  "samples": [ { "id", "sessionId", "timestampMs",
                                 "lux", "isSaturated" } ] } ]
}
```

**Record shapes** (Kotlin, `DomainModels.kt`): `Spot`, `Sample`, `Session`,
`LightThresholds`, `ZoneBreakdown`, `SessionStats`. Ids are strings
(`spot_N`, `sess_N`, `sess_N_sM`).

**Compatibility contract** [Verified]:

- every newer field is read with `opt*` + default, so old stores open without
  migration (`:197-238`);
- `plannedDurationMinutes` is written only when non-null (`:181`) and read back
  as `null` when absent (`:234-238`), preserving legacy span inference;
- `category` is stored as the enum name and falls back to `"Low"`.

**Edition trims** [Verified]: on load, Lite keeps `maxSpots` spots and
`storedSessionLimit` sessions (`:242-243`); on save, `saveSession` re-applies the
session cap (`:110`).

**Derived data.** `Session.category` is persisted, but `SessionStats` (median,
peak, average, light hours, zone breakdown) is **recomputed on demand** by
`SessionAnalyzer.analyze` — never stored.

**Size budget.** `plant.txt` NFR-2 targets a 12-hour session (~720 samples)
well under 1 MB; each sample is ~5 JSON fields, so this holds comfortably.
[Inferred — not measured in this run]

**Breaks / debt.** `saveToDisk` swallows errors. No schema version field, so a
future breaking change has no migration hook. No encryption at rest.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/data/LightLoggerRepository.kt, android/app/src/main/kotlin/com/plant/lightlogger/domain/model/DomainModels.kt, android/app/src/main/AndroidManifest.xml -->
