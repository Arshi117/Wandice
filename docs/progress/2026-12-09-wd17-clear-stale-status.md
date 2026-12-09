# WD-17 · Clear stale items from current status

- Date: 2026-12-09
- Status: done.
- Owner sign-off: "WD-17 完成" (2026-12-09). Merged into `main` and `main` pushed.

## What was done

- [Current status](current-status.md), Waiting on you: removed two items left over from WD-16, at the owner's request.
  - Proposal 1 (rename `planning.md` to `task-lifecycle.md`): an earlier attempt made the rename and then rolled it back at the owner's request; the owner had that attempt's task ID returned (its claim commit was dropped from local `main` before any push, its worktree and branch deleted), so `planning.md` keeps its name and the proposal is closed. This task reuses that ID.
  - Removing the old WD-16 worktree `A:\Frank\AI\Wandice-wd16`: the folder is no longer on disk and `git worktree list` no longer shows it, so nothing is left to approve. Its branch `claude/wd-16-agent-docs-layering` still exists.
- Proposal 4 (decision log as its own file) stays in Waiting on you.

## Problems met

- Problem: the WD-16 worktree `A:\Frank\AI\Wandice-wd16` disappeared without a record of who removed it; it was not removed in this task or the returned one.
  - Status: open (cause unknown; no data lost, since WD-16 is merged into `main` and its branch still exists).
  - How it was solved: checked the folder and `git worktree list`; removed the stale item instead of asking for an approval that no longer applies.
  - Ask the instructor: no.

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed.
- `git worktree list` on 2026-12-09 shows only the main checkout and this task's worktree.

## Still open

- Proposal 4 (move the D-01… decision log into its own file): awaiting the owner's decision.

## Next step

The owner decides on proposal 4 (decision log as its own file).
