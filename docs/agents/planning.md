# Planning

How task IDs and branches work. AGENTS.md links here from the task-ID rule.

## Claiming a task ID

- Command: `python3 scripts/task_id.py claim --title "<short title>" --slug <short-name> [--prefix <prefix>]`
- Run it from the main checkout while on branch `main`; it refuses to run on any other branch, so every session sees the claim.
- What it does: appends a row to `docs/plans/task-index.md` (ID, title, branch, date, status 进行中), commits only that file on `main` with message `WD-NN: Claim task ID (<slug>)`, then creates and switches to `<prefix>/wd-NN-<slug>`.
- `--prefix` defaults to `claude`. Slugs are lowercase words joined by hyphens.
- The index is the only source of task numbers. Update a row's status by hand when the task ends; never edit its ID or branch.

## Branches

- One branch per task, named by the claim command.
- Merge `origin/main` into an in-flight branch to pick up new work; do not rebase it.

## Recoveries

A recovery found during a task (a workaround, a fix for a broken tool or environment) goes into the doc that owns that area, not only into the task's progress record. Record which doc it went to in the progress record.

None recorded yet.
