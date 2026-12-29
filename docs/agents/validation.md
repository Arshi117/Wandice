# Validation

Which checks exist, how to run them, what each one proves, and how evidence is chosen and reported. AGENTS.md links here for selecting, running, adding or repairing checks and for accepting a claim that something works.

## Checks

Each check is listed as: name, command, what it proves, when to run it.

### check (the gate)

- Command: `python3 scripts/check.py` (exit 0 = pass). It uses Android Studio's own Java and the SDK in its default folder, whatever the shell has set.
- Proves:
  - documents: document-authority below passes;
  - format: every Kotlin file follows ktlint's rules (`.editorconfig`); `gradlew.bat ktlintFormat` repairs most of them;
  - lint: Android lint finds nothing in `app`, warnings included; the switched-off rules and why are in `app/build.gradle.kts`;
  - tests: the `core` and `app` unit tests pass, without reaching any server: cards stay in range and in the two lists of kinds (I-5), none repeats before all were shown (I-6), going back shows the same cards in reverse, a new start point or distance counts from the next card, every card lies within the distance, the slider stops at its 0.1 km and whole km steps, a large range stops loading at 50 waiting places but not before 24 squares, refusing the location gives cards from around the world and nothing loads before the first answer, saved map tiles are used and then deleted after 7 days, no request carries the start point (I-1), a broken map tile is skipped, a lost one is asked for again, a slow drag and a short flick each move one card, and a lost network recovers by itself. Style A's colours and card corners in code equal those in [themes.md](../design/themes.md).
- Does not prove: how a page looks or feels, or anything on a device.
- Run: before every commit that touches code. A failing check blocks the commit. For documents alone, document-authority is enough.
(source: architecture v2 section 5; WD-46 steps 1 to 5, 2026-12-29)

### live tiles (by hand)

- Command: `gradlew.bat :core:liveTiles`, with the shell set as for the build in the project profile (exit 0 = pass; about 20 s)
- Proves: OpenFreeMap's tiles can still be read, and no count of places for Kuala Lumpur or Guilin fell by more than 30% below `contracts/tiles/live-counts.properties`. It also prints 30 random cards per city and category, to be judged by eye.
- Does not prove: that a place still exists, or how fast a phone loads it.
- Run: after changing the lists of kinds or the tile reader, and when cards look wrong. Not part of the gate: it loads about 18 tiles from a public server.
(source: WD-46 step 2, 2026-12-22)

### live cities (by hand)

- Command: `gradlew.bat :core:liveCities`, set up like live tiles (exit 0 = pass; about a minute)
- Proves: the centre of each of the 119 cities of the world mode has at least 20 places in the live tiles.
- Run: after changing the list of cities or the lists of kinds. Not part of the gate: it loads several hundred tiles from a public server.
(source: WD-46 step 4, 2026-12-22)

### document-authority

- Command: `python3 scripts/verify_ai_document_authority.py` (exit 0 = pass)
- Proves:
  - every relative link and backticked repo path in AGENTS.md, DESIGN.md, `docs/agents/*.md` and `docs/design/*.md` exists;
  - `CLAUDE.md` only imports AGENTS.md;
  - every `docs/agents/*.md` and `docs/design/*.md` file is reachable from AGENTS.md by following links through those files (it need not be linked from AGENTS.md directly);
  - AGENTS.md stays within its size cap (4500 bytes), so detailed rules move down instead of piling up in the root;
  - `docs/progress/current-status.md` stays a short snapshot (sections in order, line and item limits, links exist; rules in [planning.md](planning.md), Current status);
  - truth against the [decision log](../plans/decision-log.md): its rows parse; every item an open decision changes is marked "Changed by D-NN" where the newest canonical doc defines it; no intent, product, architecture, design or legal doc, DESIGN.md, the project profile or current status names a ruled-out term unless the line names the decision or the file carries its banner ([planning.md](planning.md), Owner decisions);
  - every task the index lists as in progress appears under Waiting on you in current status, and every index status is in progress, parked or done.
  - every decision document and progress record starts with valid frontmatter ([document-governance.md](document-governance.md), Frontmatter): its keys, type, status, date, task and supersedes links; files in the baseline written before WD-44 are skipped.
- Static discovery evidence only: it does not prove that a host loads these files.
- Run: after creating, moving, renaming or deleting a doc, after editing AGENTS.md, DESIGN.md, `docs/agents/` or `docs/design/`, and after updating `docs/progress/current-status.md`.

## Repairing checks

A check your change breaks is repaired in the same branch and PR. Separate repair work is only for failures that already occur on `origin/main`.

## Evidence

- Select evidence for the actual claim. Report checks that were not run and physical limits.
- Do not turn emulator screenshots, mocked locations or sample place data into evidence of real-device, real-location behavior.

## Working on failures

- Persist toward the outcome, not a failing method. Retry only with changed evidence, state or hypothesis.
- Never reset data or devices, clear caches or reinstall as a generic recovery.
- Monitoring uses explicit waits; stop at the condition, the deadline or the blocker.
- Use native paths and tools; prefer `rg` for search.

## Running the app

(moved from AGENTS.md in WD-16)

- Routine debugging uses structured state (logs, accessibility trees, test output). A screenshot the model looks at needs a named visual question or a shown gap in structured access; screenshots for the owner's review are a separate purpose.
- Routine work must not create, steal, erase or replace devices or emulators.
