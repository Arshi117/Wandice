# Planning

How a task runs: its ID, branch, commits, progress record and the current-status snapshot. AGENTS.md links here for any task work.

## Task IDs and commits

- Task IDs are `WD-NN`, two digits, sequential. WD-00 is market research, WD-01 is project init. Never infer the next number from branches or the index; claim it (below) before first use.
- Commit locally at each checkpoint, message `WD-NN: <summary>`.
- Weekly reports are not tasks: no ID, no progress record ([weekly-report.md](weekly-report.md)).
(source: AGENTS.md, moved here in WD-16)

## Claiming a task ID

- Command: `python3 scripts/task_id.py claim --title "<short title>" --slug <short-name> [--prefix <prefix>]`
- Run it from the main checkout while on branch `main`; it refuses to run on any other branch, so every session sees the claim.
- What it does: appends a row to `docs/plans/task-index.md` (ID, title, branch, date, status `in progress`), commits only that file on `main` with message `WD-NN: Claim task ID (<slug>)`, then creates the branch `<prefix>/wd-NN-<slug>` in a new worktree at `.claude/worktrees/wd-NN-<slug>` (ignored by git). The main checkout stays on `main`.
- `--prefix` defaults to `claude`. Slugs are lowercase words joined by hyphens.
- The index is the only source of task numbers. A row's status changes only as Task lifecycle below says; never edit its ID or branch.
- At most 3 tasks are in progress at a time (`MAX_OPEN` in the script): claim refuses a fourth. Finish one, park one (Task lifecycle), or claim with `--over-limit "<owner's words>"` when the owner says to go over. Each open branch is a private copy of the truth; fewer of them keep `main` close to it.
(source: owner decision, 2026-12-18, WD-40)

## Task lifecycle

A task is done only when the owner says so; saying so also approves merging it into `main` and pushing `main`.
(source: owner decision, 2026-12-09, WD-15)

- Statuses: `in progress`, `parked` and `done`. Approving a draft, confirming R items, approving a merge or a commit is not sign-off.
- Parking: on the owner's word ("暂停 WD-NN", "park WD-NN"), run `python3 scripts/task_id.py park WD-NN --words "<owner's words>"` from the main checkout on `main`; `resume WD-NN` sets it back, within the limit. A parked task keeps its branch and worktree; its owner decisions are already on `main` (Owner decisions).
- When the requested work is finished: commit locally, then ask the owner one question with two answers: keep changing, or the task is done. Do not mark it done, merge it or push it before the answer.
- On "done" (for example "完成", "WD-NN 完成", "done"), in order:
  1. Set the status to `done` in the task index, the progress record (its frontmatter `status`, plus an "Owner sign-off" line quoting the owner's words) and current status; commit.
  2. If `origin/main` has commits `main` lacks, merge it into `main`. Then merge the task branch into `main`, as a merge commit when it cannot fast-forward.
  3. Run the checks in [validation.md](validation.md) on `main`.
  4. Push `main` to `origin`. Push nothing else: not the task branch, never `refs/backup/*` or `refs/original/*`.
  5. Tell the owner it was pushed: the commit range, and any commits from other tasks that went with it.
- Stop and ask instead of going on when a merge conflicts outside the task index and current status, a check fails, or the push is rejected.
- Do not commit after the push only to record it; the remote is the evidence.
- Every other push (a task branch, deleting a remote branch, force push) still needs the owner's explicit approval each time.

## Owner decisions

An owner decision that changes or rules out something `main` already says (an accepted or confirmed item, a chosen service, a page, a rule) goes to `main` the day it is made, whether or not its task is done.
(source: owner decision, 2026-12-18, WD-40: dropping Amap on 2026-12-11 and the map on 2026-12-17 stayed on unfinished task branches while `main`, the legal texts and later tasks kept the old facts)

- From the main checkout on `main`: `python3 scripts/decision_log.py add --task WD-NN --words "<owner's exact words>" --decision "<one or two sentences>" [--supersedes A-03,P-07] [--rule-out "<term>,<term>"]`. It appends D-NN to the [decision log](../plans/decision-log.md), marks each changed item "⚠ Changed by D-NN" in the newest canonical doc that defines it, adds a banner to every checked doc that names a ruled-out term, and commits only those files. If one of them has uncommitted changes it refuses: ask the owner instead of cleaning the main checkout.
- Then go on in the task branch; quote the decision in the progress record as well. Merge `main` into the branch before building on it.
- Approving a draft the task itself writes, or confirming its R items, needs no entry: those land with the task.
- The canonical rewrite (a new intent, product or architecture version) may come later in its own task. When it lands, it sets the entry's status to `applied` and removes the markers and banners it makes obsolete.
- An open decision wins over the items it changes ([document-governance.md](document-governance.md), When two documents disagree). The document-authority check fails while a changed item is unmarked or a ruled-out term is named unflagged ([validation.md](validation.md)).

## Branches

- One branch per task, named by the claim command.
- Merge `origin/main` into an in-flight branch to pick up new work; do not rebase it.
- One worktree per task, made by the claim command; the task's work, checks and commits happen inside it. It sits inside the repo folder, so the Claude app's file pane can open its files.
- The main checkout (`A:\Frank\AI\Wandice`) stays on `main`: several sessions share it, and switching its branch changes the files every one of them sees. Use it only to claim IDs and to merge a done task (Task lifecycle). If it is not on `main` or has uncommitted changes, ask the owner instead of switching it.
- After a task is pushed, ask the owner before removing its worktree (`git worktree remove`); removing it deletes the folder.
(source: owner decision, 2026-12-09, WD-16; replaces switching branches in the shared folder)

## Current status

`docs/progress/current-status.md` is a snapshot of now, not a log. History lives in `docs/plans/task-index.md` and the progress records.
(source: owner decision, 2026-12-09, WD-12)

- Sections, in this order: Where we are (stage, key state, active plan), Waiting on you (only items still open: every task in progress, drafts, pending confirmations), Next steps (at most 3), Recent progress records (at most 5, newest first).
- Before rewriting it at the end of a task, merge `main` into the task branch, so the snapshot starts from what `main` says now and not from the branch's older copy. (source: WD-40: WD-37 rewrote it from a branch that lacked WD-31's Amap decision and put Amap back)
- At the end of a task, rewrite the lines the task affects; never append a line per task. Remove an item once it is done and no longer shapes what comes next: its progress record keeps the details.
- Limits: at most 30 non-blank lines. `scripts/verify_ai_document_authority.py` enforces the line limit and the counts above.

## Progress records

Every task ends with a progress record `docs/progress/YYYY-MM-DD-wdNN-<short-name>.md` (completion date, kebab-case name). Owner-facing. It starts with the frontmatter and first heading in [document-governance.md](document-governance.md) (Frontmatter); its `status` follows the task index. Sections, in this order:

- What was done — what was done, with links.
- Problems met — every problem met during the task, even ones solved on the spot. One block each:
  - Problem: what went wrong.
  - Status: solved / open.
  - How it was solved: the method, or what was tried.
  - Ask the instructor: yes / no — whether the owner may want to ask the course instructor.
  Write "None" when there were none. The weekly report reads this section ([weekly-report.md](weekly-report.md)), so a problem missing here is missing from the report.
- Evidence / checks — checks run and their result; checks not run.
- Still open — open items.
- Next step — the next step.

Records written before 2026-12-08 have no Problems met section; do not backfill them from memory. Records written before WD-44 have no frontmatter (the check's baseline lists them).
(source: owner decision, 2026-12-08, WD-05)

## Recoveries

A recovery found during a task (a workaround, a fix for a broken tool or environment) goes into the doc that owns that area, not only into the task's progress record. Record which doc it went to in the progress record.

- Shared-folder branch switching (WD-07, replaced in WD-16 by one worktree per task): recorded under Branches above.
