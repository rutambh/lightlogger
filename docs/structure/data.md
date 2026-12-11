# Module — data (JSON persistence)

**Responsibility.** The single owner of on-disk state: serialize, load, and
expose spots / sessions / thresholds as `StateFlow`s, plus CRUD, analysis
delegation, and CSV string building.

**Key symbols** — all in `data/LightLoggerRepository.kt`

| Symbol | Line | Role |
|---|---|---|
| `storageFile` | `:23` | `filesDir/light_logger_store.json` |
| `spots` / `sessions` / `thresholds` | `:26/:29/:32` | public `StateFlow`s |
| `seq` | `:34` | monotonic id counter, persisted |
| `createSpot` | `:40` | trims name, enforces Lite `maxSpots` |
| `saveSession` | `:76` | normalizes sample ids, clamps lux ≥ 0, computes stats |
| `analyzeSession` | `:134` | delegates to `SessionAnalyzer` |
| `exportSessionCsv` | `:137` | Pro-gated CSV string |
| `deleteAllData` | `:150` | clears flows, resets `seq`, deletes file |
| `serializeState` / `deserializeState` | `:158/:195` | manual `org.json` codec |
| `saveToDisk` / `loadFromDisk` | `:246/:254` | atomic tmp+rename, `runCatching` |

**Persistence shape.** [Verified] One JSON object: `seq`, `thresholds`, `spots[]`,
`sessions[]` (each with nested `samples[]`). Loaded in `init` (`:36`).

**Compatibility rule.** [Verified] New fields are read with `opt*` and defaults,
so older stores open without migration; `plannedDurationMinutes` is written only
when non-null (`:181`) and read as `null` when absent (`:234-238`).

**Edition trims.** [Verified] On load, Lite takes `maxSpots` spots and
`storedSessionLimit` sessions (`:242-243`); on save, `saveSession` re-applies the
session cap (`:110`).

**Boundary rules.** [Verified] Screens never touch storage. `data` may import
`domain` and `core` only.

**Breaks / debt.** `saveToDisk` swallows all errors (`runCatching`, no logging).
No file-level encryption; `android:allowBackup="false"` is the only protection.
`deleteAllData` does not explicitly rewrite `thresholds` before the file delete.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/data/LightLoggerRepository.kt -->
