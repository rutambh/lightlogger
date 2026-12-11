# Module — domain (models & statistics)

**Responsibility.** Pure Kotlin: the data shapes and the session statistics.
No Android, Compose, or storage imports, so it is unit-testable on the JVM.

**Key symbols**

| Symbol | Location | Role |
|---|---|---|
| `LightCategory` | `DomainModels.kt:3` | `Low` / `Medium` / `BrightIndirect` / `Direct` |
| `LightThresholds` | `:10` | `lowMax 500`, `mediumMax 2500`, `brightMax 10000`, `lightHourMinLux 500` |
| `Spot` / `Sample` / `Session` | `:17/:24/:53` | core records |
| `LogType` | `:36` | duration buckets + `historyOrder` + `fromDurationMinutes` |
| `Session.logType` | `:70` | planned value, else recorded-span inference |
| `ZoneBreakdown` / `SessionStats` | `:84/:91` | per-zone minutes + summary stats |
| `SessionAnalyzer.analyze` | `SessionAnalyzer.kt:15` | the statistics |

**Statistics contract** [Verified] (`SessionAnalyzer.kt:20-59`):

- empty input → all zeros, category `Low`;
- `peak` = max lux, `average` = arithmetic mean;
- `lightHours` = count of samples ≥ `lightHourMinLux` × interval / 3600;
- `saturatedCount` = samples with `isSaturated`;
- **median** is computed over *daytime* samples (lux ≥ 10), falling back to all
  samples if none qualify — so dark overnight hours do not skew the category;
- `category` derives from that **median**, not the peak (brief sun spikes do not
  reclassify a session);
- `ZoneBreakdown` minutes = per-bucket count × `intervalSeconds / 60`.

**LogType mapping** [Verified]: `-1→Quick30s`, `0→Manual`, `60→OneHour`,
`240→FourHours`, `720→TwelveHours`. Legacy sessions with no planned value infer
from span: ≤90s→Quick30s, ≤70min→OneHour, ≤5h→FourHours, ≤13h→TwelveHours, else
Manual (`DomainModels.kt:74-80`).

**Tests.** `SessionLogTypeTest.kt` covers both the planned mapping and the legacy
span inference, plus analyzer peak/average/median/category and the empty case.

**Breaks / debt.** `analyze` recomputes on every call; there is no cache. The
median's ≥10 lx floor is a magic number.

<!-- verified: 2026-12-11 · no-git · android/app/src/main/kotlin/com/plant/lightlogger/domain/SessionAnalyzer.kt, android/app/src/main/kotlin/com/plant/lightlogger/domain/model/DomainModels.kt, android/app/src/test/kotlin/com/plant/lightlogger/domain/SessionLogTypeTest.kt -->
