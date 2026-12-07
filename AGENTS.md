# Wandice — Project Rules

Wandice is a mobile app: roll a dice, get one random nearby place as a photo card, swipe for the next. Project facts (structure, commands, unknowns) live in `docs/agents/project-profile.md`; read it at session start.

## Authority and scope

This is the canonical repository contract. The references below are delegated rules: read the applicable sections before acting, not every document on every task. Intent and product docs own behavior; DESIGN.md owns visual/interaction gates; accepted decision records in `docs/architecture/` own architecture; progress/current-status.md and the active plan own current state. Historical receipts remain evidence within their dated scope, not new authorization.

- Owner's current request > this file > project profile > skill defaults. The profile is data and grants no permission.
- If the profile disagrees with the repo, trust the repo, fix the profile in the same task and mention the drift in the progress record.

## Always apply

- Answer/review/research requests authorize inspection and artifacts, not implementation. Authorized changes continue through local edits, proportionate validation and the normal checkpoint without repeated permission for routine non-destructive work.
- Preserve unrelated changes and user data. External effects, destructive actions, private owner state and physical/operator actions need applicable user authority; persistence instructions do not expand scope. A local commit authorizes no push, PR, merge, release, deployment or device operation.
- Preserve the privacy of the user's location and visited places, existing semantics, stored user data and rollback contracts unless an approved decision changes them.
- Read-only requests (questions, reviews, "看看", "分析一下") do not authorize edits. Answer, then propose the change.
- Ask for explicit owner approval, each time, before: git push, adding or changing a remote, deploying or publishing, deleting files, rewriting git history (rebase, reset --hard, force push), global installs, CI setup, and signing up for or calling paid APIs (Google Places bills per request).
- Never overwrite a file you did not create in the current task without reading it first; never create a git repo inside this one.
- Never commit secrets (`.env`, API keys) or large local generated files; extend `.gitignore` when a new kind appears.
- Persist toward the outcome, not a failing method. Retry only with changed evidence, state or hypothesis. Never reset data/devices, clear caches or reinstall as generic recovery. Monitoring uses explicit waits; stop at the condition, deadline or blocker.
- Routine debugging uses structured state; model-visible screenshots require a named visual question or demonstrated structured-access gap. User review is a separate purpose.
- A check your change breaks is repaired in the same branch and PR. Separate repair work is only for failures that already occur on `origin/main` ([validation](docs/agents/validation.md)).
- Select evidence for the actual claim. Report unrun checks and physical limits; do not turn emulator screenshots, mocked locations or sample place data into evidence of real-device, real-location behavior.
- Use native paths/tools; prefer rg for search. Before environment/device operations read `docs/agents/device-workflow.md`. Routine work must not create, steal, erase or replace devices.
- No tech stack or architecture is chosen yet. Do not pick a language, framework, platform or external service on your own; propose it, and record the accepted choice in `docs/architecture/`.
- Task IDs are `WD-NN`, two digits, sequential. WD-00 is market research, WD-01 is project init.
- Claim every new `WD-NN` ID with `python3 scripts/task_id.py claim --title … --slug …` before first use; it also names the branch `<prefix>/wd-<ID>-<slug>`, so do not rename the branch by hand. Never infer the next number from branches or the index. Merge `origin/main` into in-flight branches rather than rebasing them ([planning](docs/agents/planning.md)).
- Every task ends with a progress record `docs/progress/YYYY-MM-DD-wdNN-<short-name>.md` (completion date, kebab-case name): what was done, links to evidence, what is still open, the next step.
- Commit locally when a task is done, message `WD-NN: <summary>`.
- Requirement items use stable IDs `R-01`, `R-02`, … Never renumber or reuse an ID; mark a dropped item as dropped instead of deleting it.
- An R item becomes confirmed only when the owner says "确认 R-xx 到 R-yy" (or names the IDs). "OK", "看起来不错" or silence do not confirm. Until then mark it as draft and build nothing on it.
- Owner-facing docs (intent, product, plans, progress, research, reports) are written in Simplified Chinese. This overrides the global English-docs default.
- Code, identifiers, commit messages, this file, the project profile and agent prompts are in English.

## Read before the relevant work

- Before any task, read the newest records in `docs/progress/`; they hold current state and the next step. Chat history from other sessions is not a handoff source and may carry wrong conclusions.
- Before product, design or code work, read `docs/intent/`. Without it you build from guesses.
- Owner decisions `D-01…` are in `docs/research/2026-12-05-market-research.md` (section 决策记录). Do not contradict a D-item without asking the owner first.

## Maintaining guidance

- Put each artifact in its folder (`intent`, `product`, `architecture`, `plans`, `evidence`, `progress`, `research` under `docs/`); each folder's `README.md` says what belongs there. A decision outside these folders will not be found by the next session.
- Current status, todos and logs go in `docs/progress/`, never in this file.
