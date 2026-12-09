# Project profile

verified: WD-01 initial commit (2026-12-06); product facts updated in WD-07 (2026-12-08)

## Product

- Confirmed requirements: R-01…R-22 in `docs/intent/2026-12-08-intent-v2.md`, confirmed by the owner on 2026-12-08; it supersedes intent v1.
  (source: docs/intent/2026-12-08-intent-v2.md section 9)

- Name: Wandice (wander + dice), read "WAN-dice".
  (source: docs/research/2026-12-05-market-research.md D-05)
- v1 core: roll a dice, get one random nearby place on a photo card (photo background, name, intro, distance, rating, cost); no buttons on the card, swipe for the next place; start point defaults to current location, can be any chosen place; user picks the "nearby" range; roll by category (breakfast, lunch, dinner, attractions, any); prefer places rated 3.0+ and open now, fall back to lower-rated and unrated.
  (source: research D-01; intent v2 R-01…R-07, R-20)
- Validation cities for R-10: Kuala Lumpur and Guilin.
  (source: intent v2 Q-09, owner answer 2026-12-08, WD-08)
- v1 also: mark a place "visited" by swiping the card in a fixed direction, plus a toggle that excludes visited places.
  (source: research D-02; intent v2 R-08, R-09)
- Place names show the local original name with the user-language name in brackets; other text in the user's language.
  (source: intent v2 R-21)
- Login is optional: without login data stays on the device; with login it is stored in the cloud and synced across devices.
  (source: intent v2 R-22)
- Users: global, any region or language; v1 ships in Chinese only; no monetization for now.
  (source: research D-03)
- Out of v1: Travel Tracker (map, photos), day itineraries, guides/reviews/community, AI chat, non-Chinese languages, payments and booking.
  (source: research Six questions §5, D-01)

## Repository

- Git repo, branch `main`; remote `origin` is the public GitHub repo https://github.com/Arshi117/Wandice, all local branches pushed (WD-11).
  (source: `gh repo create`, `git push -u origin --all`, 2026-12-08)
- Commit identity is the GitHub noreply address of `Arshi117` (global git config); history was rewritten on 2026-12-08 to drop the earlier school address, so commit IDs before that date no longer match.
  (source: owner request 2026-12-08, WD-11)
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
  (open item: research Appendix D, To verify)
- Which swipe direction marks "visited" and which means next; whether the exclude toggle defaults on or off; range control and default; other interaction details.
  (open item: intent v2 Q-10…Q-15, Q-18, Q-19, Q-23, for the product doc)
- Translation service, account and cloud storage service, and their cost.
  (open item: intent v2 Q-20, Q-22, for the architecture step)
- Name "Wandice": no same-name trademark or app found in a first check on 2026-12-08; wandice.com is registered by someone else, wandice.app and getwandice.com were unregistered; a trademark agent search is still needed before filing.
  (source: intent v2 section 6)
- User validation (interviews, manual dice test, experiments A–D) has not run; hypothesis H2 ("one place at a time" is accepted) has no evidence.
  (source: research Appendix B, Appendix C)
