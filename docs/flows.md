# Flows — capabilities traced end to end

Every hop names a real file/symbol. `[Inferred]` = reconstructed; hops not
found are `[Open question]`, never invented.

## Log a session for a spot

**Entry:** `app/LightLoggerApp.kt` → `onStartLoggingForSpot` sets
`setupForSpot` + `showSetupSheet`
**Path:** `SessionSetupSheet.kt` (duration/interval chips) → `onBeginSession`
  → `activeLoggingConfig` → `LiveLoggingScreen.kt` sampling loop (`LaunchedEffect`, `:107`)
  → `AmbientLightMonitor.drainIntervalAverage()` → `onFinishSession`
  → `LightLoggerRepository.saveSession()` → `SessionAnalyzer.analyze()`
**Sink:** `filesDir/light_logger_store.json`, atomic tmp+rename
**Returns:** `SessionResultScreen` with median hero, zone breakdown, stats
**Breaks:** no persistence if the process is killed mid-loop — samples live in
  `remember { mutableStateListOf }` until save; `isPartial` only when a timed
  session ends early. Back during logging discards (`showCancelLoggingConfirm`).
**Touches:** app, logging, sensor, data, domain

## Quick 30s check

**Entry:** `SpotsScreen.kt` `onQuickCheck` → `SessionConfig(spot = null,
durationMinutes = -1, intervalSeconds = 5)`
**Path:** same as above; `LiveLoggingScreen` shows "Ns remaining", forces
  `targetSeconds = 30`
**Sink:** saved under the first spot, or auto-created `"Quick Check"` if none
  (`LightLoggerApp.kt:127-129`), labelled `"Quick 30s check"`
**Returns:** result screen; no spot is required to start
**Breaks:** `label` is only set when `config.spot == null`.

## Create / edit / delete a spot

**Entry:** `SpotsScreen.kt` `addSpot` / `onEdit` / `onDelete`
**Path:** `SpotEditorDialog` → `repository.createSpot/updateSpot/deleteSpot`
**Sink:** JSON store; `deleteSpot` also drops that spot's sessions
**Returns:** grid re-renders from `spots` StateFlow
**Breaks:** Lite blocks a 2nd spot with an upgrade dialog
  (`SpotsScreen.kt:129`), not an error state.

## Browse history and filter by duration

**Entry:** `LightLoggerApp.kt` → `TopTab.History`
**Path:** `HistoryScreen.kt` sorts desc by `startTimeMs`, `take(historyLimit)`,
  derives `LogType` per session, chips filter, `LaunchedEffect` prunes selection
**Sink:** none (read-only view over `sessions`)
**Returns:** log cards with curve + Peak/Avg/Points
**Breaks:** selection is pruned when the active filter hides a selected log.

## Compare two logs

**Entry:** `HistoryScreen.kt` `toggleSelection` (max 2, same `LogType`)
**Path:** `CompareActionBar` → `onCompare` → `compareSessions` in
  `LightLoggerApp.kt:96` → `CompareScreen.kt`
**Sink:** none; stats recomputed via `repository.analyzeSession`
**Returns:** overlay chart (meadow + amber), legend, peak-delta note,
  per-log Peak/Avg/Median
**Breaks:** only exactly two sessions of one type can be compared; no seasonal
  cross-type compare exists yet.

## Export CSV (Pro)

**Entry:** `SessionResultScreen.kt` `onExportCsv` (shown only if
  `EditionFlags.canExportCsv`)
**Path:** `repository.exportSessionCsv()` → string → `cacheDir/exports/*.csv`
  → `FileProvider` (`${applicationId}.fileprovider`) → `ACTION_SEND` chooser
**Sink:** app cache, shared via system sheet
**Returns:** share sheet; failure is a no-op (`onSuccess` only)
**Breaks:** no cleanup of the cache file; no error surface if the write fails.

## Delete all data (Settings)

**Entry:** `SettingsScreen.kt` `onDeleteAllData`
**Path:** confirm dialog → `repository.deleteAllData()`
**Sink:** empties StateFlows, resets `seq`, deletes the JSON file
**Returns:** inline "All data deleted." status text
**Breaks:** does not reset `thresholds` on disk explicitly (they are
  re-serialized as defaults).

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/app/LightLoggerApp.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/logging/LiveLoggingScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/logging/SessionSetupSheet.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/history/HistoryScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/compare/CompareScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/result/SessionResultScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/settings/SettingsScreen.kt, android/app/src/main/kotlin/com/plant/lightlogger/data/LightLoggerRepository.kt -->
