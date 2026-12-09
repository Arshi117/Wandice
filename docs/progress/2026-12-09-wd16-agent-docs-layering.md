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
- One worktree per task (owner: "在 WD-16 里改", after asking whether the sibling-folder worktree was the best engineering fix): [task_id.py](../../scripts/task_id.py) `claim` now creates the task branch in a new worktree at `.claude/worktrees/wd-NN-<slug>` instead of switching the main checkout, which stays on `main`. `.claude/worktrees/` is now in `.gitignore` (it was only in this machine's `.git/info/exclude`). planning.md, Claiming and Branches, describe it and replace the old "check before switching" rule; removing a done task's worktree needs the owner's approval. The WD-16 worktree itself stays at `A:\Frank\AI\Wandice-wd16` (see Problems met).

## Problems met

- Problem: the main checkout was on WD-15's branch with two live sessions in the folder, so switching to `main` to claim an ID would have changed their files.
  - Status: solved
  - How it was solved: first a one-off worktree `A:\Frank\AI\Wandice-wd16` beside the repo folder. The owner could not open its files in the file pane (it was outside the session's folders) and asked whether that was the best engineering fix; it was not. Replaced by one in-repo worktree per task, made by `claim` (What was done).
  - Ask the instructor: no
- Problem: the document-authority check read the old folder paths in a backticked provenance note as broken links.
  - Status: solved
  - How it was solved: reworded the note without paths.
  - Ask the instructor: no
- Problem: while WD-16 was open, WD-15 (not yet in `main`) added a "Task lifecycle" rule to AGENTS.md and planning.md, the same files WD-16 restructures.
  - Status: solved
  - How it was solved: WD-16 left that rule to WD-15. After WD-15 was merged into `main`, merging `main` into WD-16 conflicted in AGENTS.md and current status as expected: kept WD-16's slim AGENTS.md with WD-15's push clause added to the sign-off red line, and took both tasks' status lines.
  - Ask the instructor: no

- Problem: `git worktree move` of the WD-16 worktree into `.claude/worktrees/` failed with "Permission denied".
  - Status: open
  - How it was solved: not moved. The folder was in use: this session had it added as a working folder. It stays where it is; when WD-16 is done and pushed, ask the owner before removing it (`git worktree remove`). Tasks claimed from now on get in-repo worktrees and do not need a move.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (86 references in 10 files).
- Claim test on a scratch clone: `claim` created `.claude/worktrees/wd-17-test-claim` on a new branch; the main checkout stayed on `main` with a clean `git status`, and the index row and claim commit were written on `main`.
- Negative test on a scratch copy: an unlinked `docs/design/orphan.md` and an 8,812-byte AGENTS.md each failed the check as intended.
- `rg` for the deleted file names and old folder paths outside older progress records: only provenance notes remain.

## Still open

- Item 1 (rename planning.md to task-lifecycle.md) and item 4 (move the D-01… decision log into its own file): not approved.
- This week's weekly report draft is open in another session. If it is finalised before WD-16 merges, it lands in the old `docs/research/weekly-report/` folder and must be moved.
- document-governance.md still has no metadata or lifecycle rules (To fill in).

## Next step

The owner decides whether to keep changing (items 1 and 4) or whether WD-16 is done.
