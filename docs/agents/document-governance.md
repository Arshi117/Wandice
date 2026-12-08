# Document governance

Document types, locations, metadata, lifecycle, and one owner per rule. AGENTS.md links here when a document is created, moved, superseded or archived, or when two documents disagree.

## Types and locations

| Type | Location | Naming |
|---|---|---|
| Rules for agents | `AGENTS.md` (root); `CLAUDE.md` only imports it | fixed |
| Agent reference docs | `docs/agents/` | kebab-case `.md` |
| Intent (confirmed understanding, R-items) | `docs/intent/` | `YYYY-MM-DD-intent-vN.md`; a new version supersedes the old one and keeps its R-IDs |
| Product decisions | `docs/product/` | not set yet |
| Visual and interaction rules | `DESIGN.md` (root); details in `docs/design/` | fixed / kebab-case |
| Architecture decisions | `docs/architecture/` | not set yet |
| Task plans and the task register | `docs/plans/`; register is `docs/plans/task-index.md` | fixed register |
| Evidence | `docs/evidence/` | not set yet |
| Progress records and current status | `docs/progress/` | `YYYY-MM-DD-wdNN-<short-name>.md`; `current-status.md` |
| Research | `docs/research/` | `YYYY-MM-DD-<name>.md` |
| Weekly reports to the instructor | `docs/research/weekly-report/` | `YYYY-MM-DD-weekly-report.md` (last day covered) plus its rendered `.pdf`; process in [weekly-report.md](weekly-report.md) |

(source: folder README.md files; AGENTS.md)

## Language

Owner-facing docs are in Simplified Chinese; agent-facing docs, code and commit messages are in English.
(source: AGENTS.md, Always apply)

## Draft review

An owner-facing Chinese document is shown to the owner as a draft first and written into `docs/` only after the owner approves it.
(source: owner decision, 2026-12-08, WD-06)

- Covers: creating or changing an owner-facing Simplified Chinese document in `docs/intent/`, `docs/product/`, `docs/plans/` or `docs/research/`, or any other Chinese document under `docs/` written for the owner.
- Does not cover: progress records and `current-status.md` (written directly at the end of a task), `docs/plans/task-index.md` (maintained by `scripts/task_id.py`), agent-facing English docs (`AGENTS.md`, `docs/agents/`, folder READMEs), code, and weekly reports, which keep their own Claude Doc draft route ([weekly-report.md](weekly-report.md)).
- Steps:
  1. Write the draft to the session's scratchpad directory under the file name it will have in `docs/`. For a change to an existing document, the draft is the whole new version, not a fragment.
  2. Open the draft in the Claude Code app's file pane for the owner (`mcp__ccd_view__show_pane`). For a change, also list in chat which sections changed.
  3. Revise the draft in the scratchpad while the owner asks for changes in chat.
  4. Only when the owner approves (for example 确认, 可以写入, 存吧) copy the draft into `docs/`, then go on with the task's normal checks and commit.
- Approving a draft only approves writing the file. It does not confirm any R-item in it; that still needs "确认 R-xx 到 R-yy" (AGENTS.md).
- The scratchpad may be cleared by a reboot. A draft not yet approved when a session ends is lost unless the task's progress record says so under 还没解决的; never write an unapproved draft into `docs/` to keep it.
- If the file pane is not available in the session, show the draft's path and say so; the owner still approves before it is written.

## To fill in

- Metadata each document carries (status, date, owner, supersedes).
- Lifecycle: draft → confirmed → superseded → archived, and how supersession is marked.
- How to resolve two documents that disagree.
