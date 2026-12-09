# WD-01 · Project home (project-init)

- Date: 2026-12-06
- Status: done, committed locally; no remote, not pushed

## What was done

- Ran `git init` in `A:\Frank\AI\travel-app`, branch `main`.
- Created `intent`, `product`, `architecture`, `plans`, `evidence`, `progress` and `research` under `docs/`, each with a one-line `README.md`.
- Moved the step 0 material from `research/` to `docs/research/` (file names and the `weekly-report/` and `promo/` subfolders unchanged) and deleted the empty `research/`.
  - Check: the two HTML files reference no external or relative resources (no src, href, url(), link, script or img), so the move does not affect rendering.
- Wrote the root `AGENTS.md` (long-term rules and pointers) and `CLAUDE.md` (a single line, `@AGENTS.md`).
- Wrote the project profile `docs/agents/project-profile.md`: every fact has a source; unknowns go under Unknowns.
- Wrote `.gitignore`: OS junk files, caches, `.env`, large locally generated files.
- Added the WD-00 progress record.
- Later adjustments (owner decisions, 2026-12-06):
  - The folder `A:\Frank\AI\travel-app` was renamed to `A:\Frank\AI\Wandice`. The WD-01 session held the folder open, so the owner renamed it by hand.
  - Document language: briefly switched to English, then the owner chose to revert: owner-facing docs (intent, product, plans, progress, research, reports) in Simplified Chinese; code, commit messages, AGENTS.md, the project profile and agent prompts in English. (Superseded on 2026-12-09 by WD-14: everything in English except weekly reports.)
  - AGENTS.md was adjusted after another project's (ReRime) rules file (2026-12-07): 3 general rules copied verbatim; the rest proposed as P-01…P-14 and confirmed one by one by the owner, on the principle of "change the original wording as little as possible".
    - Written in: P-01, P-03, P-05, P-06, P-07, P-08, P-09, P-10, P-11; P-14 reordered under the original's 4 headings.
    - Not added: P-02 (banned tools, we have none), P-04 (covered by the global browser guide); P-12 is already covered by P-11; P-13 removed our own "read-only requests" rule in favour of the copied one.
    - Created so the copied sentences hold: `DESIGN.md`, `docs/progress/current-status.md`, `docs/design/`, `tools/`, 13 reference docs under `docs/agents/`, the claim script `scripts/task_id.py` and register `docs/plans/task-index.md`, and the check script `scripts/verify_ai_document_authority.py`.
    - Verification: both scripts were tested on a temporary copy for normal and error cases; the check script passes on the repo.

## Deliberately not done

- No tech stack or architecture chosen (left for the architecture step).
- No remote added, nothing pushed.

## Still open

- The only check is the doc check `python3 scripts/verify_ai_document_authority.py`; app build and test commands come once there is code.
- Most of the new reference docs are drafts marked "To fill in", to be completed at the matching stage.
- Step 0 items to verify are in the [WD-00 progress record](2026-12-06-wd00-market-research.md).

## Next step

WD-02: write intent doc v1 with Clarify Intent in `docs/intent/`, claiming the ID first with `scripts/task_id.py claim`; best in a new session that picks up from AGENTS.md and this folder. Requirement items are numbered R-01…, and count as confirmed only when the owner says "确认 R-xx 到 R-yy" (confirm R-xx to R-yy).
