# Project profile

verified: 2026-12-09 (WD-15) · owner rules: AGENTS.md

## Identity
- Wandice (wander + dice, read "WAN-dice"): a mobile app; roll a dice, get one random nearby place as a photo card, swipe for the next (source: docs/research/2026-12-05-market-research.md D-01, D-05)
- Requirements: R-01…R-22, confirmed 2026-12-08 (R-12 reconfirmed 2026-12-09; R-08 reworded in WD-15 and awaiting reconfirmation); product facts live there, not here (source: docs/intent/2026-12-08-intent-v2.md header)

## Stack
- None chosen: no app code, package manifest or build files; platform, stack and services are decided in the architecture step and recorded in `docs/architecture/` (source: repo tree 2026-12-09; AGENTS.md)
- Repo tools are Python 3 scripts; `python3` is C:\msys64\mingw64\bin\python3.exe, Python 3.12 (source: checked 2026-12-07)

## Commands
- check (the gate): `python3 scripts/verify_ai_document_authority.py` (source: docs/agents/validation.md)
- claim a task ID: `python3 scripts/task_id.py claim --title … --slug … [--prefix …]` (source: scripts/task_id.py)
- weekly report PDF: `python3 scripts/weekly_report_pdf.py docs/research/weekly-report/<date>-weekly-report.md`; uses Edge at C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe (source: scripts/weekly_report_pdf.py, checked 2026-12-08)
- build and test: none until app code exists (source: repo tree 2026-12-09)

## Conventions
- language: follows the owner's global CLAUDE.md; weekly reports stay Chinese (source: owner decision 2026-12-09, WD-14)
- commits: `WD-NN: <summary>`; weekly reports `Weekly: YYYY-MM-DD report` (source: AGENTS.md, docs/agents/weekly-report.md)
- branches: one per task, `claude/wd-NN-<slug>`, named by the claim script; base branch `main` (source: scripts/task_id.py)
- commit identity: Arshi117 with the GitHub noreply email; history was rewritten on 2026-12-08, so commit IDs older than that no longer match old notes (source: WD-11)

## Delivery
- remote: `origin` is the public repo github.com/Arshi117/Wandice, default branch `main` (source: `git remote -v`, WD-11)
- license, CI, release, deploy: none yet; do not add CI without the owner asking (source: repo tree; AGENTS.md)

## Skill applicability
- clarify-intent (user level, in ~/.claude/skills, not in git): apply to the product doc and to new or large features; not for small changes (source: WD-09)

## Boundaries
- repo folder `A:\Frank\AI\Wandice`, renamed from `travel-app` on 2026-12-06; records before that use the old path (source: WD-01)
- local-only refs `refs/backup/pre-email-rewrite/*` and `refs/original/*` still hold the old school email: never push them (source: WD-11)

## Unknowns
- platform (Q-16), place data and photo source and cost (Q-17), translation (Q-20), accounts and cloud storage (Q-22): for the architecture step (source: intent v2 section 7)
- interaction details Q-10…Q-15, Q-18, Q-19, Q-23, Q-24: for the product doc (source: intent v2 section 7)
- whether Google works abroad on a Chinese SIM (source: research Appendix D)
- Wandice trademark: a trademark agent search is needed before filing (source: intent v2 section 6)
- user validation (interviews, manual draws) has not run; H2 "one at a time" has no evidence (source: research Appendix B, C)
