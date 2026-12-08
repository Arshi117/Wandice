# Project profile

verified: WD-01 initial commit (2026-12-06)

## Product

- Name: Wandice (wander + dice), read "WAN-dice".
  (source: docs/research/2026-12-05-market-research.md D-05)
- v1 core: roll a dice, get one random nearby place on a photo card (photo background, intro, distance, rating); no buttons on the card, swipe for the next place; start point defaults to current location, can be any chosen place; roll by category (breakfast, lunch, dinner, attractions).
  (source: research D-01)
- v1 also: mark a place "去过了", plus a toggle that excludes visited places.
  (source: research D-02)
- Users: global, any region or language; v1 ships in Chinese only; no monetization for now.
  (source: research D-03)
- Out of v1: Travel Tracker (map, photos), day itineraries, guides/reviews/community, AI chat, non-Chinese languages, payments and booking.
  (source: research 六个问题 §5, D-01)

## Repository

- Local git repo, branch `main`, no remote.
  (source: `git init -b main`, `git remote -v` empty, 2026-12-06)
- Repo folder is `A:\Frank\AI\Wandice` (renamed from `travel-app` on 2026-12-06).
  (source: owner request 2026-12-06; repo path)
- No app source code, package manifest or build files exist; only docs and three repo tools in Python, `scripts/task_id.py`, `scripts/verify_ai_document_authority.py` and `scripts/weekly_report_pdf.py`.
  (source: repo tree, 2026-12-08)
- Task register: `docs/plans/task-index.md`, maintained by `scripts/task_id.py`.
  (source: scripts/task_id.py INDEX_REL)
- Rules: AGENTS.md; CLAUDE.md only imports it.
  (source: AGENTS.md, CLAUDE.md)

## Commands

- claim task ID: `python3 scripts/task_id.py claim --title … --slug … [--prefix …]`
  (source: scripts/task_id.py; `python3` resolves to C:\msys64\mingw64\bin\python3.exe, Python 3.12, on the owner's machine, checked 2026-12-07)
- check docs: `python3 scripts/verify_ai_document_authority.py`
  (source: scripts/verify_ai_document_authority.py; docs/agents/validation.md)
- render weekly report PDF: `python3 scripts/weekly_report_pdf.py docs/research/weekly-report/<date>-weekly-report.md`
  (source: scripts/weekly_report_pdf.py; uses Microsoft Edge at `C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe`, checked 2026-12-08)
- No build or test command yet, because there is no app code.
  (source: repo tree, 2026-12-07)

## Unknowns

- Tech stack, target platforms (iOS / Android / both) and architecture: not chosen; decided in the architecture step.
- Single validation command: none until code exists.
- Place data and photo source, and its cost (Google Places bills per photo load); whether Google is usable for users abroad on Chinese SIMs.
  (open item: research 待核实)
- How "去过了" is marked on a button-less card; whether the exclude toggle defaults on or off.
  (open item: research D-02)
- Trademark, App Store / Google Play name and domain availability for "Wandice".
  (open item: research D-05)
- User validation (interviews, manual dice test, experiments A–D) has not run; hypothesis H2 ("one place at a time" is accepted) has no evidence.
  (source: research 附录 B, 附录 C)
