# WD-16 · Layered agent docs

- Date: 2026-12-09
- Status: in progress; the owner has not signed it off as done. Items 2 and 3 of the review are done and committed on `claude/wd-16-agent-docs-layering`; not merged, not pushed.

## What was done

- Background: the owner asked whether the doc structure follows an interface-segregation idea (a small root that routes down, one file per job). The review found: a heavy AGENTS.md that repeats lower-level rules; routing rows that promise content their files lack; rules with more than one home; planning.md named for something it does not hold; non-research files in `docs/research/`; design stubs with no content; and a check that forces every agent doc to hang off the root. Four file moves or deletes were proposed; the owner approved two ("先做第二跟第三项", do items 2 and 3 first).
- Item 2: deleted `feedback-design.md`, `design-research-workflow.md` and `design-toolchain.md` from `docs/agents/`; they held only open items. Their content is now in [DESIGN.md](../../DESIGN.md): a "Standing rule" (every new interaction states its feedback) and "Open: needs the platform choice first (Q-16)". DESIGN.md now routes down to [surface-contracts.md](../design/surface-contracts.md). AGENTS.md's two design rows became one, and its description now matches what DESIGN.md holds.
- Item 3: moved weekly reports to [docs/reports/weekly/](../reports/weekly/) and promo pages to [docs/assets/promo/](../assets/promo/) with `git mv`. Updated paths in [weekly-report.md](../agents/weekly-report.md), [asset-management.md](../agents/asset-management.md), [project-profile.md](../agents/project-profile.md) and [document-governance.md](../agents/document-governance.md) (new row for visual assets; research limited to market and user research). Rewrote the research README and added one-line READMEs for `docs/reports/` and `docs/assets/`.
- Recorded the worktree claim route in [planning.md](../agents/planning.md), Branches.
- Older progress records keep the old paths: they are dated receipts.

## Problems met

- Problem: the main checkout was on WD-15's branch with two live sessions in the folder, so switching to `main` to claim an ID would have changed their files.
  - Status: solved
  - How it was solved: created a separate worktree `A:\Frank\AI\Wandice-wd16` on `main` and ran the claim there. Recorded in planning.md, Branches.
  - Ask the instructor: no
- Problem: the document-authority check read the old folder paths in a backticked provenance note as broken links.
  - Status: solved
  - How it was solved: reworded the note without paths.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (75 references in 7 files).
- `rg` for the deleted file names and old folder paths outside older progress records: only provenance notes remain.

## Still open

- Item 1 (rename planning.md to task-lifecycle.md) and item 4 (move the D-01… decision log into its own file): not approved.
- Not started: slimming AGENTS.md to red lines and routes; one owner per duplicated rule (commit format, language, draft review, progress-record naming); routing rows that still promise missing content (validation, asset-management, document-governance's empty conflict section); changing the check from "referenced from AGENTS.md" to "reachable from AGENTS.md".
- This week's weekly report draft is still open in another session. If it is finalised before WD-16 merges, it lands in the old `docs/research/weekly-report/` folder and must be moved.
- `current-status.md` is not updated yet, to avoid conflicts with WD-15 while this task is still going.

## Next step

The owner decides whether to continue with the remaining text changes and items 1 and 4, and whether WD-16 is done.
