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
- Several sessions may share this folder, and switching branches changes the files every one of them sees. Before switching (including for `claim`), check `git status` and whether another session is working here; if one is, ask the owner or use a separate worktree.

## Current status

`docs/progress/current-status.md` is a snapshot of now, not a log. History lives in `docs/plans/task-index.md` and the progress records.
(source: owner decision, 2026-12-09, WD-12)

- Sections, in this order: 现在在哪一步 (stage, key state, active plan), 等你处理的 (only items still open: unmerged branches, drafts, pending confirmations), 下一步 (at most 3), 最近的进度记录 (at most 5, newest first).
- At the end of a task, rewrite the lines the task affects; never append a line per task. Remove an item once it is done and no longer shapes what comes next: its progress record keeps the details.
- Limits: at most 30 non-blank lines. `scripts/verify_ai_document_authority.py` enforces the line limit and the counts above.

## Progress records

Owner-facing, Simplified Chinese. Sections, in this order:

- 做了什么 — what was done, with links.
- 遇到的问题 — every problem met during the task, even ones solved on the spot. One block each:
  - 问题: what went wrong.
  - 状态: 已解决 / 未解决.
  - 怎么解决的: the method, or what was tried.
  - 要请教: 是 / 否 — whether the owner may want to ask the course instructor.
  Write 无 when there were none. The weekly report reads this section ([weekly-report.md](weekly-report.md)), so a problem missing here is missing from the report.
- 证据 / 检查 — checks run and their result; checks not run.
- 还没解决的 — open items.
- 下一步 — the next step.

Records written before 2026-12-08 have no 遇到的问题 section; do not backfill them from memory.
(source: owner decision, 2026-12-08, WD-05)

## Recoveries

A recovery found during a task (a workaround, a fix for a broken tool or environment) goes into the doc that owns that area, not only into the task's progress record. Record which doc it went to in the progress record.

- Shared-folder branch switching (WD-07): recorded under Branches above.
