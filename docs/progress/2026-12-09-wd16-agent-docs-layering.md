# WD-16 · Layered agent docs

- Date: 2026-12-09
- Status: in progress; the owner has not signed it off as done. All approved work is committed on `claude/wd-16-agent-docs-layering` (worktree `A:\Frank\AI\Wandice-wd16`); not merged, not pushed.

## What was done

- Background: the owner asked whether the doc structure follows an interface-segregation idea (a small root that routes down, one file per job). The review found: a heavy AGENTS.md that repeats lower-level rules; routing rows that promise content their files lack; rules with more than one home; planning.md named for something it does not hold; non-research files in `docs/research/`; design stubs with no content; and a check that forces every agent doc to hang off the root. Four file moves or deletes were proposed; the owner approved two ("先做第二跟第三项", do items 2 and 3 first), then approved the plan for the text changes ("按方案做").
- Item 2: deleted `feedback-design.md`, `design-research-workflow.md` and `design-toolchain.md` from `docs/agents/`; they held only open items. Their content is now in [DESIGN.md](../../DESIGN.md): a "Standing rule" (every new interaction states its feedback) and "Open: needs the platform choice first (Q-16)".
- Item 3: moved weekly reports to [docs/reports/weekly/](../reports/weekly/) and promo pages to [docs/assets/promo/](../assets/promo/) with `git mv`; updated every path in `docs/agents/`, added a visual-assets row to the types table, rewrote the research README and added one-line READMEs for the two new folders. Older progress records keep the old paths: they are dated receipts.
- [AGENTS.md](../../AGENTS.md) slimmed from 9,866 to about 3,900 bytes: a one-line pitch, precedence, nine red lines and a route table whose "It holds" column says only what each file holds now. Rules moved down, each to one owner:
  - task IDs, commit format, progress-record file name → [planning.md](../agents/planning.md);
  - who owns what, conflict rules (fills the empty "two documents disagree" section), R-ID stability, how to maintain agent docs → [document-governance.md](../agents/document-governance.md);
  - check repair, evidence, working on failures, and the template rules about devices and screenshots (under "When app code exists", not deleted) → [validation.md](../agents/validation.md).
- One owner per rule: [project-profile.md](../agents/project-profile.md) and [weekly-report.md](../agents/weekly-report.md) now link to the owners of language, commit and branch rules instead of repeating them. DESIGN.md keeps only global rules; the place card and per-surface open questions live only in [surface-contracts.md](../design/surface-contracts.md).
- The document-authority check ([script](../../scripts/verify_ai_document_authority.py), described in validation.md) now also checks DESIGN.md and `docs/design/`, requires agent and design docs to be reachable from AGENTS.md through links instead of linked from it directly, and caps AGENTS.md at 4,500 bytes.
- Recorded the worktree claim route in planning.md, Branches.

## Problems met

- Problem: the main checkout was on WD-15's branch with two live sessions in the folder, so switching to `main` to claim an ID would have changed their files.
  - Status: solved
  - How it was solved: created a separate worktree `A:\Frank\AI\Wandice-wd16` on `main` and ran the claim there. Recorded in planning.md, Branches.
  - Ask the instructor: no
- Problem: the document-authority check read the old folder paths in a backticked provenance note as broken links.
  - Status: solved
  - How it was solved: reworded the note without paths.
  - Ask the instructor: no
- Problem: while WD-16 was open, WD-15 (not yet in `main`) added a "Task lifecycle" rule to AGENTS.md and planning.md, the same files WD-16 restructures.
  - Status: open until both merge
  - How it was solved: WD-16 leaves that rule to WD-15 and does not touch the planning.md lines WD-15 changed; its AGENTS.md keeps a matching red line ("only the owner declares a task done"). Merging the second branch will conflict in AGENTS.md: keep WD-16's version and add WD-15's push clause ("the owner declaring a task done is that approval for pushing `main`") to the push red line.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (86 references in 10 files).
- Negative test on a scratch copy: an unlinked `docs/design/orphan.md` and an 8,812-byte AGENTS.md each failed the check as intended.
- `rg` for the deleted file names and old folder paths outside older progress records: only provenance notes remain.

## Still open

- Item 1 (rename planning.md to task-lifecycle.md) and item 4 (move the D-01… decision log into its own file): not approved.
- The AGENTS.md conflict with WD-15 described above, at merge time.
- This week's weekly report draft is open in another session. If it is finalised before WD-16 merges, it lands in the old `docs/research/weekly-report/` folder and must be moved.
- document-governance.md still has no metadata or lifecycle rules (To fill in).

## Next step

The owner decides whether to keep changing (items 1 and 4) or whether WD-16 is done.
