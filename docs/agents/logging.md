# Logging

Rules for logging, telemetry, profiling and diagnostics: typed data, privacy, and bounded non-blocking work. AGENTS.md links here for that work.

## Current state

- No app code, logging or telemetry exists.
  (source: docs/agents/project-profile.md)
- AGENTS.md requires preserving the privacy of the user's location and visited places.
  (source: AGENTS.md, Always apply)

## To fill in once code exists

- What may be logged, and in what typed form; what must never be logged (raw location, visited-place lists).
- Where logs and telemetry go, and who can read them.
- Limits that keep logging off the hot paths (rolling, swiping, card rendering).
