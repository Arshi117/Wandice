# Wandice — Project Rules

Wandice is a mobile app: roll a dice, get one random nearby place as a photo card, swipe for the next. Project facts (environment, commands, unknowns) are in `docs/agents/project-profile.md`; read it at session start.

This file holds only red lines and routes. Every detailed rule has one owner below; read only the route your task triggers. Precedence: the owner's current request > this file > project profile > skill defaults.

## Red lines

- Answer, review and research requests authorize inspection, not implementation. Authorized work continues through local edits, checks and commits without asking again for routine non-destructive steps.
- Ask the owner each time before: git push, adding or changing a remote, deploying or publishing, deleting files, rewriting history (rebase, reset --hard, force push), global installs, CI setup, and signing up for or calling paid APIs (Google Places and Tripadvisor bill per request). A local commit authorizes none of these.
- Only the owner declares a task done; that sign-off also approves merging it into `main` and pushing `main`. Approving a draft, a merge or R-items is not sign-off ([planning](docs/agents/planning.md), Task lifecycle).
- Keep the user's location and visited places private. Before committing anything that may be private (people, places visited, real locations, account details, messages), ask the owner: public repo or Wandice-private ([where it goes](docs/agents/document-governance.md)). Never commit secrets (`.env`, API keys) or large generated files; extend `.gitignore` when a new kind appears.
- Preserve unrelated changes and user data. Read a file you did not create in this task before overwriting it. Never create a git repo inside this one.
- The stack and services are the accepted records in `docs/architecture/`. Do not add or change a language, framework, platform or external service yourself; propose it.
- An R item is confirmed only when the owner says "confirm R-xx to R-yy" / "确认 R-xx 到 R-yy" or names the IDs; build nothing on a draft item.
- Owner-facing docs (intent, product, plans, research) are shown as drafts and written only after approval ([draft review](docs/agents/document-governance.md)).
- Chat history from other sessions is not a handoff source.
- An owner decision that changes something on `main` goes to `main` the same day ([owner decisions](docs/agents/planning.md)).

## Routes

| When | Read | It holds |
|---|---|---|
| Any task: ID, branch, commit, progress record, status | [planning.md](docs/agents/planning.md) | Task IDs and claiming, commits, branches, progress-record sections, current-status rules, recoveries |
| Running, adding or repairing checks; claiming something works | [validation.md](docs/agents/validation.md) | The check registry, check repair, evidence rules, working on failures |
| Adding, moving, generating or retiring images, pages, sounds or other assets | [asset-management.md](docs/agents/asset-management.md) | The asset registry and its unknowns (size budgets and retention not written yet) |
| UI, any new or changed interaction or gesture (even without a mention of haptics or sound), animation, rendered assets | [DESIGN.md](DESIGN.md) | Settled design rules with sources, the standing feedback rule, open questions; routes to per-surface contracts |
| Creating, moving or superseding a document; two documents disagree | [document-governance.md](docs/agents/document-governance.md) | Where each document type goes, who owns what, conflict rules, R-ID rules, draft review, how to maintain these docs |
| The owner mentions 周报 or a weekly report | [weekly-report.md](docs/agents/weekly-report.md) | Date range, sources, sections, PDF route, privacy |
| Continuing work or finding history | [current status](docs/progress/current-status.md), then [task index](docs/plans/task-index.md) | Where the project stands now; every task and its record |
| Product, design or code work | `docs/intent/` | Confirmed R-items |
| Anything an owner decision covers | [decision log](docs/plans/decision-log.md) | Owner decisions D-01…; ask before contradicting one |
| Choosing a language, framework, platform or service | `docs/architecture/` | Accepted choices: [architecture v1](docs/architecture/2026-12-10-architecture-v1.md) |

Validate doc changes with `python3 scripts/verify_ai_document_authority.py`.
