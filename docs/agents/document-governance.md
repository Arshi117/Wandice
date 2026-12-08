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

## To fill in

- Metadata each document carries (status, date, owner, supersedes).
- Lifecycle: draft → confirmed → superseded → archived, and how supersession is marked.
- How to resolve two documents that disagree.
