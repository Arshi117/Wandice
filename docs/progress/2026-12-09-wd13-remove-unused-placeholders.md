# WD-13 · Remove unused placeholder docs

- Date: 2026-12-09
- Status: done (on branch `claude/wd-13-remove-unused-placeholders`, merged into the WD-14 branch; not merged into `main`, not pushed)

## What was done

- Owner's request: keep files that have content, delete the empty ones for now; the next step is the product doc, so keep the product and design files. The deletion list was approved by the owner ("照清单删", delete per the list).
- Checked the step order: the repo documents step 0 research → step 1 intent doc → step 3 product doc, plus an unnumbered "architecture step" (sources: [intent v2](../intent/2026-12-08-intent-v2.md) section 7, [current status](current-status.md)). Design is not a separate step: design questions such as swipe direction, haptics and empty card states (Q-11, Q-13, Q-14) belong in the product doc. The repo has no definition of a "step 2".
- Deleted 6 files that only said "to fill in later": product-architecture, software-design, device-workflow, logging and script-performance under `docs/agents/`, and `tools/README.md` (the `tools/` folder went with it).
- Removed only the 6 places in [AGENTS.md](../../AGENTS.md) that pointed to these files (5 routing-table rows plus two in-sentence links); the rest of AGENTS.md was untouched. One mention of the device workflow in project-map.md was changed to match.
- Kept: the design-related feedback-design, design-research-workflow and design-toolchain; `docs/product/` and `docs/design/`; `docs/architecture/` (referenced by core rules); `docs/evidence/` (for interview notes, and referenced by the design guide).

## Problems met

- Problem: before this task, the same ID WD-13 had been used for "slim down AGENTS.md"; the owner asked for a full rollback and deleted that branch, so this claim got WD-13 again.
  - Status: solved
  - How it was solved: the rollback undid that claim (commit `12209e8`), so the task register had no old WD-13; this claim went through normally.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (102 references in 11 files).
- Searched AGENTS.md, DESIGN.md, `docs/agents/`, the folder READMEs and `scripts/`: no links to the deleted files remain. Mentions of these files in older progress records were left alone as history.

## Still open

- The removed topics (architecture components, code splitting, devices, logging, script performance) get new files when they are actually needed.
- The branch is not merged into `main`.

## Next step

Merge into `main` once the owner approves; then step 3, the product doc.
