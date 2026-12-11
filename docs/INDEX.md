# INDEX — read this first

Route by task. Open only the docs a task needs.

| Doc | Read when |
|---|---|
| `overview.md` | you need what the app is, its editions, status, or scope |
| `architecture.md` | you need the stack, module boundaries, state model, or tech debt |
| `flows.md` | you are changing how any capability runs end to end |
| `structure/INDEX.md` | you need the module → doc map |
| `structure/app.md` | changing navigation, tabs, back handling, overlays |
| `structure/data.md` | changing persistence, CRUD, or the store format |
| `structure/domain.md` | changing models, statistics, categories, `LogType` |
| `structure/sensor.md` | changing sampling, saturation, averaging, battery |
| `structure/ui.md` | changing screens, components, or the theme |
| `product.md` | changing free/Pro limits, categories, or product promises |
| `ui.md` | changing tokens, typography, components, or assets |
| `data.md` | changing the store schema or compatibility rules |
| `build.md` | changing Gradle, flavors, signing, or the release path |
| `decisions.md` | you need *why* (append-only; never edited) |
| `roadmap.md` | you need what is planned but not built (append-only) |

**Other sources (left in place, not part of this set):**

| File | Contains |
|---|---|
| `DESIGN.md` | full "Warm Meadow Editorial" design spec + contrast report |
| `ARCHITECTURE.md` | earlier package map and dependency notes |
| `plant.txt` | original requirements document (v0.1); historical — plant-specific parts superseded 2026-12-11 |
| `tokens.json` | colour token source of truth |
| `reference/*.md` | understand-first, UI revamp, editions report, a11y audit, release checklist |
| `reference/*.html`, `reference/fonts/`, `reference/licenses/` | browser QA mirrors, fonts, OFL texts |

**Freshness.** Every as-built doc ends with
`<!-- verified: date · commit · files -->`. This repo is **not a git repo**, so
commits are recorded as `no-git`; rely on file mtimes instead.

**Store identity.** Final as of 2026-12-11: package IDs `com.rutambh.lux` /
`com.rutambh.lux.pro`, display names "Light Logger - Lux Meter" / "Light Logger
Pro - Lux Meter". Code matches; the Kotlin namespace stays `com.plant.lightlogger`
internally.

<!-- verified: 2026-12-11 · no-git · docs/ (this set) -->

