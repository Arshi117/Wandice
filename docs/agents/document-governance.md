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
| Research (market and user research only) | `docs/research/` | `YYYY-MM-DD-<name>.md` |
| Weekly reports to the instructor | `docs/reports/weekly/` | `YYYY-MM-DD-weekly-report.md` (last day covered) plus its rendered `.pdf`; process in [weekly-report.md](weekly-report.md) |
| Visual assets not owned by another type (promo pages and their renders) | `docs/assets/<kind>/` | kebab-case; every file registered in [asset-management.md](asset-management.md) |

This table is the one owner of where each kind of document goes. Folder README.md files give one line each for readers browsing the repo; keep them in step with this table.
(source: owner decision, 2026-12-09, WD-14: project-map.md removed as a duplicate)

Language follows the owner's global CLAUDE.md (in ~/.claude) (English for docs; weekly reports to the instructor stay in Chinese at the owner's request). This repo sets no other language rule.
(source: owner decision, 2026-12-09, WD-14)

## Draft review

An owner-facing document is shown to the owner as a draft first and written into `docs/` only after the owner approves it.
(source: owner decision, 2026-12-08, WD-06)

- Covers: creating or changing an owner-facing document in `docs/intent/`, `docs/product/`, `docs/plans/` or `docs/research/`, or any other document under `docs/` written for the owner.
- Does not cover: progress records and `current-status.md` (written directly at the end of a task), `docs/plans/task-index.md` (maintained by `scripts/task_id.py`), agent-facing docs (`AGENTS.md`, `docs/agents/`, folder READMEs), code, and weekly reports, which keep their own Claude Doc draft route ([weekly-report.md](weekly-report.md)).
- Steps:
  1. Write the draft to the session's scratchpad directory under the file name it will have in `docs/`. For a change to an existing document, the draft is the whole new version, not a fragment.
  2. Open the draft in the Claude Code app's file pane for the owner (`mcp__ccd_view__show_pane`). For a change, also list in chat which sections changed.
  3. Revise the draft in the scratchpad while the owner asks for changes in chat.
  4. Only when the owner approves (for example "approved", "write it", 确认, 存吧) copy the draft into `docs/`, then go on with the task's normal checks and commit.
- Approving a draft only approves writing the file. It does not confirm any R-item in it; that still needs "confirm R-xx to R-yy" (AGENTS.md).
- The scratchpad may be cleared by a reboot. A draft not yet approved when a session ends is lost unless the task's progress record says so under Still open; never write an unapproved draft into `docs/` to keep it.
- If the file pane is not available in the session, show the draft's path and say so; the owner still approves before it is written.

## To fill in

- Metadata each document carries (status, date, owner, supersedes).
- Lifecycle: draft → confirmed → superseded → archived, and how supersession is marked.
- How to resolve two documents that disagree.
