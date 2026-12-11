# Project profile

verified: 2026-12-11 (WD-24) · owner rules: AGENTS.md

## Identity
- Wandice (wander + dice, read "WAN-dice"): a mobile app; roll a dice, get one random nearby place as a photo card, swipe for the next (source: docs/research/2026-12-05-market-research.md D-01, D-05)
- Requirements: R-01…R-22, confirmed 2026-12-08 (R-08 and R-12 reconfirmed 2026-12-09, WD-15); product facts live there, not here (source: docs/intent/2026-12-08-intent-v2.md header)

## Stack
- Chosen, no app code yet: Android only, Kotlin with Jetpack Compose; place data from Amap (mainland China) and OpenStreetMap with Wikimedia Commons photos (elsewhere); maps from Amap (mainland China) and MapLibre with OpenFreeMap (elsewhere); login, sync and the place service on Supabase, Singapore; free services only, no budget. Details and reasons in [architecture v1](../architecture/2026-12-10-architecture-v1.md) (source: WD-24, owner 2026-12-11)
- `prototypes/amap-test-app/` is a throwaway Android test (Kotlin, Compose, Amap SDK), not the app (source: WD-26)
- Local tools: Node.js 24 and Java 24 installed; Android Studio 2026.2 installed at `C:\Program Files\Android\Android Studio` with its own Java 25; the Android SDK is in its default folder after the first-run setup (source: WD-24, WD-26, checked 2026-12-11)
- App package name (Android application ID): `app.wandice` (source: owner, "可以", 2026-12-11)
- Accounts: Amap personal developer (certified); Google Cloud project `wandice` without billing, unused in v1; Supabase organization `Wandice` (Free) with project `wandice` in Singapore, signed in with the owner's GitHub; RLS on new tables on, automatic API access for new tables off; database password kept by the owner only; OpenStreetMap needs no account (source: WD-24, 2026-12-11)
- Repo tools are Python 3 scripts; `python3` is C:\msys64\mingw64\bin\python3.exe, Python 3.12 (source: checked 2026-12-07)

## Commands
- check (the gate): `python3 scripts/verify_ai_document_authority.py` (source: docs/agents/validation.md)
- claim a task ID: `python3 scripts/task_id.py claim --title … --slug … [--prefix …]` (source: scripts/task_id.py)
- weekly report PNG pages: `python3 scripts/weekly_report_png.py A:/Frank/AI/Wandice-private/reports/weekly/<date>-weekly-report.md` (reports live in the private repo since WD-29); uses Edge at C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe (source: scripts/weekly_report_png.py, checked 2026-12-09)
- build and test: none until app code exists (source: repo tree 2026-12-11)
- test app build (WD-26): in `prototypes/amap-test-app/`, set `JAVA_HOME` to `C:\Program Files\Android\Android Studio\jbr`, run `gradlew.bat assembleDebug`; the Amap key goes in its git-ignored `local.properties` as `AMAP_KEY=` (source: WD-26)
- OpenStreetMap data checks (WD-30): `python3 prototypes/osm-checks/osm_check.py places|search --out <folder outside the repo>`; calls free public servers only; public Overpass servers may take 40 s or fail, the script falls back to a second one (source: WD-30)
- test app on the emulator (WD-26): Amap's map library is ARM-only, so the APK keeps only `arm64-v8a` and the x86_64 emulator translates it; with only Android API 37.0 installed, Compose BOM 2026.12.00 does not build, 2026.09.00 does (source: WD-26, checked 2026-12-11)

## Conventions
- language, commits, branches: owned by [document-governance.md](document-governance.md) (language) and [planning.md](planning.md) (commits, branches); base branch `main`
- commit identity: Arshi117 with the GitHub noreply email; history was rewritten on 2026-12-08, so commit IDs older than that no longer match old notes (source: WD-11)

## Delivery
- remote: `origin` is the public repo github.com/Arshi117/Wandice, default branch `main` (source: `git remote -v`, WD-11)
- private companion repo: github.com/Arshi117/Wandice-private (private), local `A:\Frank\AI\Wandice-private` beside this repo, default branch `main`; holds weekly reports and the private material listed in [document-governance.md](document-governance.md); pushing it needs the owner's go-ahead like any push (source: WD-29, 2026-12-11)
- license, CI, release, deploy: none yet; do not add CI without the owner asking (source: repo tree; AGENTS.md)

## Skill applicability
- clarify-intent (user level, in ~/.claude/skills, not in git): apply to the product doc and to new or large features; not for small changes (source: WD-09)

## Boundaries
- repo folder `A:\Frank\AI\Wandice`, renamed from `travel-app` on 2026-12-06; records before that use the old path (source: WD-01)
- local-only refs `refs/backup/pre-email-rewrite/*` and `refs/original/*` still hold the old school email: never push them (source: WD-11)

## Unknowns
- OpenStreetMap tag lists, photo share, Chinese names and place-name search were measured in WD-30 (Kuala Lumpur and Berlin samples); open: the owner's choices listed in [its record](../progress/2026-12-11-wd30-osm-checks.md), and Overpass speed from Singapore (source: WD-30)
- whether Amap's free personal key may be used in a free trial app; Supabase reachability from mainland China (source: architecture v1 section 6)
- interaction details Q-10…Q-15, Q-18, Q-19, Q-23, Q-24: for the product doc (source: intent v2 section 7)
- whether our place service (Supabase, Singapore) is reachable abroad on a Chinese SIM (source: research Appendix D, architecture v1 A-05)
- Wandice trademark: a trademark agent search is needed before filing (source: intent v2 section 6)
- user validation (interviews, manual draws) has not run; H2 "one at a time" has no evidence (source: research Appendix B, C)
