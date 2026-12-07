# Script performance

Rules for scripts under `scripts/` or `tools/` that compile, run other programs in bulk, loop over builds or keep a cache, and for job counts and the check runner. AGENTS.md links here for that work.

## Current state

- The only script is `scripts/task_id.py`, which runs a few git commands once per call; no build, bulk or cached script exists.
  (source: repo tree, 2026-12-07)
- No check runner exists.
  (source: docs/agents/validation.md)

## To fill in when the first heavy script appears

- Shared job count and how scripts split it, so parallel checks do not oversubscribe the machine.
- Content-keyed caches: what they key on and where they live.
- When timing measurements are allowed.
