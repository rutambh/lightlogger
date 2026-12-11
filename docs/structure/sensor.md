# Module — sensor (ambient light adapter)

**Responsibility.** The only hardware touchpoint: registers the `TYPE_LIGHT`
listener, exposes live lux + saturation as `StateFlow`s, buffers readings for
interval averaging, and reads battery level.

**Key symbols** — all in `sensor/AmbientLightMonitor.kt`

| Symbol | Line | Role |
|---|---|---|
| `SensorCapabilities` | `:15` | `hasLightSensor`, `maxRangeLux`, `resolutionLux` |
| `currentLux` / `isSaturated` | `:26/:29` | live `StateFlow`s |
| `intervalBuffer` + `readingsLock` | `:31-32` | accumulating readings |
| `capabilities` | `:34` | read once from `Sensor` |
| `start()` / `stop()` | `:40/:46` | register / unregister `SENSOR_DELAY_NORMAL` |
| `drainIntervalAverage()` | `:50` | mean of buffered readings + saturation flag, then clears |
| `onSensorChanged` | `:65` | clamps lux ≥ 0, updates flows, appends to buffer |
| `batteryPercent()` | `:78` | sticky `ACTION_BATTERY_CHANGED` read |

**Averaging contract** [Verified]: the listener runs at `SENSOR_DELAY_NORMAL`;
`drainIntervalAverage()` returns the mean of everything buffered since the last
drain. If the buffer is empty it falls back to the current lux.

**Saturation rule** [Verified]: a reading is saturated at ≥ 98% of
`maximumRange` (`:54`, `:59`, `:69`). `maximumRange` of 0 (no sensor) disables
the check.

**Callers.** `SpotsScreen` registers it for the live hero
(`DisposableEffect`, `:113-116`); `LiveLoggingScreen` registers it for the
session (`:78-90`) and drains it each sampling interval.

**Boundary rules.** [Verified] No persistence, no Compose imports — it is a
plain Android class.

**Breaks / debt.** No calibration factor is applied (the Settings copy implies
one; none exists). `onAccuracyChanged` is a no-op. Battery is polled every 30s
during logging only.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/sensor/AmbientLightMonitor.kt, android/app/src/main/kotlin/com/plant/lightlogger/ui/screens/logging/LiveLoggingScreen.kt -->
