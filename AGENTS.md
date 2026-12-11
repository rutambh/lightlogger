# Light Logger

Offline Android ambient-light (lux) spot profiler with Lite and Pro editions.
Pure Kotlin/Jetpack Compose app: one Gradle module, no app-authored native code.

<!-- BEGIN: project-docs-protocol:v2 -->
## Docs — read this before any task

**Route first:** open `docs/INDEX.md`. Its "Read when" column says which docs
this task needs — open only those, never the whole set.

**Freshness:** every as-built doc ends with `<!-- verified: date · commit · files -->`.
This repo has no git history, so the commit field reads `no-git` — use file
mtimes to judge staleness.

**After every task that changed code or behaviour**, append to `CHANGELOG.md`
at the repo root (never edit the docs themselves):
### YYYY-MM-DD — <title>
**Task:** <what was asked> · **Changed:** <what changed> · **Files:** <paths>

**Update immediately, not at merge:** `decisions.md` for a real decision.

**Prompts the user may type:**
- `update the docs` — treat the existing docs as a hypothesis, re-check every
  path, symbol, route, and command against code, patch only what is false, and
  stamp each doc you verified. Old prose is never the source.
- `merge the docs` — take the unmerged CHANGELOG entries oldest→newest, put each
  fact into the doc that owns it, print the doc→change summary, then delete only
  the entries you merged. Contradictions get flagged, never overwritten.
- `ask the supervisor: <task>` — read this conversation, then fully rewrite
  `docs/supervisor.md` as one paste-ready handoff: problem, what was tried and
  why it failed, the exact ask, constraints, and what done looks like.

**Never:** write secret values · rewrite `decisions.md` or `roadmap.md`
(append-only) · let one doc pass its cap — split it by topic and add an INDEX row.
<!-- END: project-docs-protocol:v2 -->
