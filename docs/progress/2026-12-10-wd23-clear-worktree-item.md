# WD-23 · Remove stale worktree item from current status

- Date: 2026-12-10
- Status: done.
- Owner sign-off: "确认" (2026-12-11, answering whether WD-23 is done). Merged into `main` and `main` pushed.

## What was done

- Background: [current status](current-status.md) listed "Whether to remove the WD-20 and WD-21 worktrees" under Waiting on you, but `git worktree list` showed only the main checkout, so both worktrees were already gone. The owner asked to remove the item ("先删掉这个").
- Waiting on you now reads "Nothing."; this record replaces WD-18 in Recent progress records (WD-18 stays in the [task index](../plans/task-index.md)).

## Problems met

- None.

## Evidence / checks

- `git worktree list` before the change: only `A:/Frank/AI/Wandice` on `main`.
- `python3 scripts/verify_ai_document_authority.py`: passed (102 references in 11 files).

## Still open

- None.

## Next step

Architecture step, starting with Q-16 (platform).
