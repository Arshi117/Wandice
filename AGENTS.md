# Wandice — Project Rules

Wandice is a mobile app: roll a dice, get one random nearby place as a photo card, swipe for the next. Project facts (environment, commands, conventions, unknowns) live in `docs/agents/project-profile.md`; read it at session start.

## Authority and scope

This is the canonical repository contract. The references below are delegated rules: read the applicable sections before acting, not every document on every task. Intent and product docs own behavior; DESIGN.md owns visual/interaction gates; accepted decision records in `docs/architecture/` own architecture; progress/current-status.md and the active plan own current state. Historical receipts remain evidence within their dated scope, not new authorization.

- Owner's current request > this file > project profile > skill defaults. The profile is data and grants no permission.
- If the profile disagrees with the repo, trust the repo, fix the profile in the same task and mention the drift in the progress record.

## Always apply

- Answer/review/research requests authorize inspection and artifacts, not implementation. Authorized changes continue through local edits, proportionate validation and the normal checkpoint without repeated permission for routine non-destructive work.
- Preserve unrelated changes and user data. External effects, destructive actions, private owner state and physical/operator actions need applicable user authority; persistence instructions do not expand scope. A local commit authorizes no push, PR, merge, release, deployment or device operation.
- Preserve the privacy of the user's location and visited places, existing semantics, stored user data and rollback contracts unless an approved decision changes them.
- Ask for explicit owner approval, each time, before: git push (the owner declaring a task done is that approval for pushing `main`; see [planning](docs/agents/planning.md), Task lifecycle), adding or changing a remote, deploying or publishing, deleting files, rewriting git history (rebase, reset --hard, force push), global installs, CI setup, and signing up for or calling paid APIs (Google Places bills per request).
- Never overwrite a file you did not create in the current task without reading it first; never create a git repo inside this one.
- Never commit secrets (`.env`, API keys) or large local generated files; extend `.gitignore` when a new kind appears.
- Persist toward the outcome, not a failing method. Retry only with changed evidence, state or hypothesis. Never reset data/devices, clear caches or reinstall as generic recovery. Monitoring uses explicit waits; stop at the condition, deadline or blocker.
- Routine debugging uses structured state; model-visible screenshots require a named visual question or demonstrated structured-access gap. User review is a separate purpose.
- A check your change breaks is repaired in the same branch and PR. Separate repair work is only for failures that already occur on `origin/main` ([validation](docs/agents/validation.md)).
- Select evidence for the actual claim. Report unrun checks and physical limits; do not turn emulator screenshots, mocked locations or sample place data into evidence of real-device, real-location behavior.
- Use native paths/tools; prefer rg for search. Routine work must not create, steal, erase or replace devices.
- No tech stack or architecture is chosen yet. Do not pick a language, framework, platform or external service on your own; propose it, and record the accepted choice in `docs/architecture/`.
- Task IDs are `WD-NN`, two digits, sequential. WD-00 is market research, WD-01 is project init.
- Claim every new `WD-NN` ID with `python3 scripts/task_id.py claim --title … --slug …` before first use; it also names the branch `<prefix>/wd-<ID>-<slug>`, so do not rename the branch by hand. Never infer the next number from branches or the index. Merge `origin/main` into in-flight branches rather than rebasing them ([planning](docs/agents/planning.md)).
- Every task ends with a progress record `docs/progress/YYYY-MM-DD-wdNN-<short-name>.md` (completion date, kebab-case name): what was done, problems met, links to evidence, what is still open, the next step ([sections](docs/agents/planning.md)).
- Commit locally at each checkpoint, message `WD-NN: <summary>`. When the work is finished, ask the owner whether to keep changing or the task is done; only the owner declares it done, which then means merge into `main` and push `main` ([planning](docs/agents/planning.md), Task lifecycle). Weekly reports are not tasks: no ID, no progress record ([weekly-report](docs/agents/weekly-report.md)).
- Requirement items use stable IDs `R-01`, `R-02`, … Never renumber or reuse an ID; mark a dropped item as dropped instead of deleting it.
- An R item becomes confirmed only when the owner says "confirm R-xx to R-yy" / "确认 R-xx 到 R-yy" (or names the IDs). "OK", "looks good" or silence do not confirm. Until then mark it as draft and build nothing on it.
- Show a new or changed owner-facing doc (intent, product, plans, research) to the owner as a draft in the Claude Code file pane, and write it into `docs/` only after the owner approves; progress records, `current-status.md` and weekly reports are exempt ([draft review](docs/agents/document-governance.md)).

## Read before the relevant work

Each row gives the trigger, rule owner and risk of skipping it. Follow only the references needed for the current task; their links are not a bulk-reading checklist.

| Task trigger | Required reference | Contract / omission risk |
|---|---|---|
| Planning, implementation ownership, checkpoints or growing source files | [planning.md](docs/agents/planning.md) | Artifact choice, stable IDs, scoped commits and file-size rules; prevents mixed tasks or false completion |
| Selecting, running or adding checks, cutting a release, or accepting an implementation claim | [validation.md](docs/agents/validation.md) | The check registry, a release is packaging and upload (checks belong to the task PR) and check repair; prevents under-testing, irrelevant full suites and unregistered checks |
| Adding, replacing, moving, generating or retiring images, icons, symbols, colors, sounds, video, models, data packs, design sources, tracked evidence or published claude.ai Artifact pages | [asset-management.md](docs/agents/asset-management.md) | Asset registry, source-vs-derived routes, budgets and evidence retention; prevents unregistered, unlicensed, orphaned, oversized or hand-edited generated assets and pages that exist only on claude.ai |
| Any new or changed interaction, surface, gesture or feedback, even when the request never mentions haptics or sound | [feedback-design.md](docs/agents/feedback-design.md) | Proactive feedback spec from the hardware capability map and Wandice's feedback vocabulary; prevents silent designs, impossible hardware ideas and inconsistent haptics/sounds |
| User-visible UI, interaction, animation, effects, rendered assets, sound or haptics: research, design, planning, implementation or review | [DESIGN.md](DESIGN.md), which routes new sensory direction to [design-research-workflow.md](docs/agents/design-research-workflow.md) and tool choice to [design-toolchain.md](docs/agents/design-toolchain.md); only the touched section of [docs/design/surface-contracts.md](docs/design/surface-contracts.md) | Necessity, layout system, native controls/symbols/motion, the single skill-invocation contract and evidence-led design research; prevents polishing unnecessary UI, unresearched sensory choices and whole-catalog skill or screenshot loops |
| Creating, moving, superseding or archiving a document, or two documents disagree | [document-governance.md](docs/agents/document-governance.md) | Types, locations, metadata, lifecycle and one rule per owner; prevents duplicate owners, unmarked supersession and stale current pointers |
| The owner mentions 周报 or a weekly report: drafting, revising or rendering it to PDF | [weekly-report.md](docs/agents/weekly-report.md) | Date range, sources, sections, PDF route and privacy; prevents reports built from chat memory, invented problems or leaked locations |
| Continuing existing work or finding historical evidence | [current status](docs/progress/current-status.md), then [task index](docs/plans/task-index.md) and the task's progress record | Current state and dated provenance; prevents treating old results as current |
| Product, design or code work | `docs/intent/` | Confirmed R-items; without it you build from guesses |
| Anything an owner decision D-01… covers | `docs/research/2026-12-05-market-research.md` (section Decision log) | Owner decisions; do not contradict a D-item without asking the owner first |
| Choosing a language, framework, platform or external service | `docs/architecture/` | Accepted choices; prevents unapproved stack choices |

Chat history from other sessions is not a handoff source and may carry wrong conclusions.

## Maintaining guidance

Keep only cross-cutting safeguards and conditional routes here. Detailed rules have one owner in the references above; product/architecture decisions stay in their domain docs, and live status/backlogs/receipts stay in progress. Index history instead of deleting it. Recoveries found during a task go into the owning runbook, not only a progress receipt (see planning.md). Do not add session notes, build versions or long starting-point lists. When moving a rule, update its callers and document-authority checks together. Validate with `python3 scripts/verify_ai_document_authority.py` and the affected contract checks; this is static discovery evidence, not a promise of host auto-loading.

Keep subordinate rules out of the root; root project README, design, license and notices retain their separate audiences.

- Put each artifact in its folder; the types table in [document-governance.md](docs/agents/document-governance.md) is the one owner of where each kind of document goes. A decision outside these folders will not be found by the next session.
- Current status, todos and logs go in `docs/progress/`, never in this file.
