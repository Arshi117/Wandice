# Validation

Which checks exist, how to run them, what each one proves, and how evidence is chosen and reported. AGENTS.md links here for selecting, running, adding or repairing checks and for accepting a claim that something works.

## Checks

Each check is listed as: name, command, what it proves, when to run it.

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

There is no app code, so there is no build, test or lint check yet.
(source: repo tree, 2026-12-07)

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

## When app code exists

These rules came from the project template; they apply once there is an app to run. (moved from AGENTS.md in WD-16)

- Routine debugging uses structured state (logs, accessibility trees, test output). A screenshot the model looks at needs a named visual question or a shown gap in structured access; screenshots for the owner's review are a separate purpose.
- Routine work must not create, steal, erase or replace devices or emulators.
