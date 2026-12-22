# Document governance

Document types, locations, metadata, lifecycle, and one owner per rule. AGENTS.md links here when a document is created, moved, superseded or archived, or when two documents disagree.

## Types and locations

| Type | Location | Naming |
|---|---|---|
| Rules for agents | `AGENTS.md` (root); `CLAUDE.md` only imports it | fixed |
| Agent reference docs | `docs/agents/` | kebab-case `.md` |
| Intent (confirmed understanding, R-items) | `docs/intent/` | `YYYY-MM-DD-intent-vN.md`; a new version supersedes the old one and keeps its R-IDs |
| Product decisions (P-items) | `docs/product/` | `YYYY-MM-DD-product-vN.md`; a new version supersedes the old one and keeps its P-IDs |
| Visual and interaction rules | `DESIGN.md` (root); details in `docs/design/` | fixed / kebab-case |
| Design canvas source copy | `docs/design/canvas/` | the canvas's own file names, unchanged; registered in [asset-management.md](asset-management.md) |
| Architecture decisions | `docs/architecture/` | `YYYY-MM-DD-architecture-vN.md`; decisions carry stable IDs A-01, A-02, …; a new version supersedes the old one and keeps its A-IDs |
| Task plans and the task register | `docs/plans/`; register is `docs/plans/task-index.md` | fixed register |
| Owner decisions | `docs/plans/decision-log.md` (D-06 on; D-01…D-05 in the market research) | register written by `scripts/decision_log.py` ([planning.md](planning.md), Owner decisions) |
| Evidence | `docs/evidence/` | not set yet |
| Experiments (throwaway test apps and spikes) | code: a subfolder of the prototypes folder at the repo root, which git ignores, so it stays on the machine that ran it; conclusion: its own file in docs/architecture/prototype/, made by the first experiment that needs it (not in backticks, so the doc check does not require it before then), linked from the task's progress record and from the decision it served | conclusion `YYYY-MM-DD-<question>.md`; code is never committed and product code never imports it (owner, "听讲师的", 2026-12-15, WD-34; conclusion file: D-11, WD-44) |
| User-facing legal texts (privacy policy, user agreement, in-app notices) | `docs/legal/` | kebab-case `.md`; text shown to users in Chinese (R-11) |
| Progress records and current status | `docs/progress/` | `YYYY-MM-DD-wdNN-<short-name>.md`; `current-status.md` |
| Research (market, user and technical research; technical = tests of services, data sources and their terms) | `docs/research/` | `YYYY-MM-DD-<type>-<name>.md`, type `market`, `user` or `tech` (owner, 2026-12-12, WD-32); files made before then keep their names; findings without names or places only, raw interview notes go to the private repo |
| Weekly reports to the instructor | private repo, `Wandice-private:reports/weekly/` (WD-29) | `YYYY-MM-DD-weekly-report.md` (last day covered) plus its rendered PNG pages; process in [weekly-report.md](weekly-report.md) |
| Private material: user interview notes and manual-draw results, tests with real locations, messages with service providers, account set-up details | private repo Wandice-private, folders listed in its README (WD-29) | never in this public repo; secrets go in neither repo |
| Visual assets not owned by another type (promo pages and their renders) | `docs/assets/<kind>/` | kebab-case; every file registered in [asset-management.md](asset-management.md) |

This table is the one owner of where each kind of document goes. Folder README.md files give one line each for readers browsing the repo; keep them in step with this table.
(source: owner decision, 2026-12-09, WD-14: project-map.md removed as a duplicate)

### Frontmatter

Every decision document (intent, product, architecture, design, experiment conclusion) and every progress record starts with a frontmatter block, so one search for a task ID or a status finds the documents. The document-authority check enforces it ([validation.md](validation.md)).
(source: owner request and choices, 2026-12-22, WD-44: the standard's status words; design documents included; partial changes by pointer line)

```yaml
---
type: product
status: proposed
date: 2026-12-22
task: WD-44
scope: What v2 promises, leaves out and shows on each screen
topics: [cards, place-source]
supersedes: 2026-12-10-product-v1.md
---
```

| type | Folder | status |
|---|---|---|
| intent | docs/intent | proposed, confirmed, compiled, superseded |
| product | docs/product, its subfolders included | proposed, approved, superseded |
| product-spec | docs/design (surface contracts, colour styles and other per-surface details), and docs/product subfolders | proposed, approved, superseded |
| architecture | docs/architecture | proposed, accepted, superseded |
| experiment | docs/architecture/prototype | supports, refutes, inconclusive, not tested (the verdict) |
| progress | docs/progress, except README.md and current-status.md | in progress, parked, done (as in the task index) |

- Required: `type`, `status`, `date`, `task`, `scope`, `topics`.
- `date`: the day it was written (a progress record: the day it was completed), as YYYY-MM-DD, the same date as the file name when the name starts with one.
- `task`: the task that wrote it, exactly as in the task index.
- `scope`: one line saying what it decides or records. `topics`: at least one short lowercase word.
- `supersedes`: the document it replaces, if any. `superseded_by`: required once `status` is `superseded`. Both are paths relative to the document's folder.
- A progress record's first heading is `# <task> · <title as in the task index>`.
- When a later document changes part of an accepted one without replacing it, the accepted text is not edited and its status stays; add one quoted line right under its frontmatter: `> <task> (<date>): <what changed>; see <link to the document that now holds it>.` An owner decision's "⚠ Changed by D-NN" banner is separate and still follows [planning.md](planning.md) (Owner decisions).
- Documents written before WD-44 carry no frontmatter and are listed in `FRONTMATTER_BASELINE` in the check script. They are not backfilled: documents of finished tasks stay as they are, and the list never grows (owner, "不补，已经标记为完成的文档我们就不要动了", 2026-12-22, D-12).
- Add another required key only on the owner's word.

### Public or private

Before committing a file or a change that may be private, ask the owner whether it goes to this public repo or to Wandice-private; commit nothing of it until they answer.
(source: owner request, 2026-12-11, WD-29)

- May be private: names or words of real people other than public sources (friends, interviewees, the instructor), places the owner visited, real locations or coordinates of the owner or testers, phone screenshots, account and login details (which accounts, organisation and project names, signing fingerprints), messages with service providers, course material and feedback.
- Not private: product, design and architecture content, sample data, public city names used as product requirements, public sources and their links. When unsure, ask.
- Ask once per item, naming the file and the private parts, with three answers: public repo, Wandice-private, or public with the private parts left out. A change mixing both can be split: findings here, raw material there.
- Secrets (passwords, API keys, tokens, keystores) go in neither repo; that needs no question.
- The answer covers that item only; record it in the task's progress record.

Language follows the owner's global CLAUDE.md (in ~/.claude) (English for docs; weekly reports to the instructor stay in Chinese at the owner's request). This repo sets no other language rule.
(source: owner decision, 2026-12-09, WD-14)

## Who owns what

- Behavior: `docs/intent/` (confirmed R-items) and `docs/product/`. Visual and interaction rules: `DESIGN.md`. Architecture: accepted records in `docs/architecture/`. Owner decisions D-01…: the Decision log in `docs/research/2026-12-05-market-research.md`. Current state: `docs/progress/current-status.md` and the active plan.
- Progress records and other dated receipts are evidence within their date, not new authorization.
- Precedence between the owner, AGENTS.md, the profile and skill defaults is set in AGENTS.md. The profile is data and grants no permission.
(source: AGENTS.md "Authority and scope", moved here in WD-16)

## When two documents disagree

1. An open decision in the decision log wins over the items it changes, until the canonical rewrite applies it.
1. The owner of that kind of fact (list above) wins; fix the other document in the same task, or link to the owner instead of repeating it.
2. Between two documents of the same kind, the newer confirmed one wins; mark the older one superseded.
3. If the project profile disagrees with the repo, trust the repo, fix the profile in the same task and mention the drift in the progress record.
4. If an owner decision (D-xx or a confirmed R-item) would be contradicted, ask the owner first.

## Requirement IDs

Requirement items use stable IDs `R-01`, `R-02`, … Never renumber or reuse an ID; mark a dropped item as dropped instead of deleting it. Confirmation needs the owner's words (AGENTS.md).
(source: AGENTS.md, moved here in WD-16)

## Maintaining agent docs

- AGENTS.md keeps only red lines (rules any task can break) and routes; every detailed rule has one owner below it, and other files link to that owner instead of repeating the rule. The document-authority check caps AGENTS.md's size ([validation.md](validation.md)).
- Route in layers: AGENTS.md → a file in `docs/agents/` or DESIGN.md → its detail files. A file needs to be reachable by links, not linked from the root.
- A route's description says only what the target file holds now; mark planned content as not written yet.
- When moving a rule, update its callers and the document-authority check together.
- Recoveries found during a task go into the owning doc, not only a progress record ([planning.md](planning.md), Recoveries).
- No session notes, build versions or long starting-point lists. Current status, todos and logs go in `docs/progress/`.
(source: AGENTS.md "Maintaining guidance", moved here in WD-16)

## Draft review

An owner-facing document is shown to the owner as a draft first and written into `docs/` only after the owner approves it.
(source: owner decision, 2026-12-08, WD-06)

- Covers: creating or changing an owner-facing document in `docs/intent/`, `docs/product/`, `docs/plans/` or `docs/research/`, or any other document under `docs/` written for the owner.
- Does not cover: progress records and `current-status.md` (written directly at the end of a task), `docs/plans/task-index.md` (maintained by `scripts/task_id.py`), `docs/plans/decision-log.md` (maintained by `scripts/decision_log.py`; the owner's words are the approval), agent-facing docs (`AGENTS.md`, `docs/agents/`, folder READMEs), code, and weekly reports, which keep their own Claude Doc draft route ([weekly-report.md](weekly-report.md)).
- Steps:
  1. Write the draft to the session's scratchpad directory under the file name it will have in `docs/`. For a change to an existing document, the draft is the whole new version, not a fragment.
  2. Open the draft in the Claude Code app's file pane for the owner (`mcp__ccd_view__show_pane`). For a change, also list in chat which sections changed.
  3. Revise the draft in the scratchpad while the owner asks for changes in chat.
  4. Only when the owner approves (for example "approved", "write it", 确认, 存吧) copy the draft into `docs/`, then go on with the task's normal checks and commit.
- Approving a draft only approves writing the file. It does not confirm any R-item in it; that still needs "confirm R-xx to R-yy" (AGENTS.md).
- The scratchpad may be cleared by a reboot. A draft not yet approved when a session ends is lost unless the task's progress record says so under Still open; never write an unapproved draft into `docs/` to keep it.
- If the file pane is not available in the session, show the draft's path and say so; the owner still approves before it is written.

## To fill in

- Lifecycle after `superseded`: when and how an old document is archived (statuses and supersession are in Frontmatter above).
