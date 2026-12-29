# Project profile

verified: 2026-12-11 (WD-24); Stack, Commands and Unknowns rechecked 2026-12-18 (WD-40), Stack and Unknowns again 2026-12-22 (WD-43), Stack and Commands 2026-12-22 (WD-46); Identity and Skill applicability 2026-12-18 (WD-41) · owner rules: AGENTS.md

## Identity
- Wandice (wander + dice, read "WAN-dice"): a mobile app; roll a dice, get one random nearby place as a photo card, swipe for the next (source: docs/research/2026-12-05-market-research.md D-01, D-05)
- Requirements: R-01…R-25 confirmed (R-23 and R-24 added 2026-12-10, R-25 added 2026-12-17 in WD-37); product facts live there, not here (source: docs/intent/2026-12-08-intent-v2.md header)

## Stack
- App code since WD-46 (`core/` plain Kotlin rules, `app/` Android; the service is not started). Chosen: Android only, Kotlin with Jetpack Compose; free places from OpenStreetMap, read by the phone from OpenFreeMap's public map tiles, with Overture's places added in the background through our service; Wikimedia Commons photos for 耍起; Google as an option with each user's own key (R-25); no map in the app (D-08); a Supabase function in Singapore for Overture, opening hours, photos and place-name search; login by Google account only (D-10) and sync on Supabase; free services only, no budget. Amap and Tencent are ruled out (D-06, D-07). Accepted in [architecture v2](../architecture/2026-12-19-architecture-v2.md) (source: WD-43, 2026-12-22)
- The WD-26 Amap test app (Amap since ruled out, D-06) is a throwaway Android test (Kotlin, Compose, Amap SDK), not the app; it lives only on the owner's machine in the git-ignored prototypes folder (source: WD-26, WD-34)
- Local tools: Node.js 24 and Java 24 installed; Android Studio 2026.2 installed at `C:\Program Files\Android\Android Studio` with its own Java 25; the Android SDK is in its default folder after the first-run setup (source: WD-24, WD-26, checked 2026-12-11)
- App package name (Android application ID): `app.wandice` (source: owner, "可以", 2026-12-11)
- Accounts: Amap personal developer (certified, unused since D-06); Google Cloud project `wandice` without billing, unused in v1; Supabase organization `Wandice` (Free) with project `wandice` in Singapore, signed in with the owner's GitHub; RLS on new tables on, automatic API access for new tables off; database password kept by the owner only; OpenStreetMap needs no account (source: WD-24, 2026-12-11)
- Repo tools are Python 3 scripts; `python3` is C:\msys64\mingw64\bin\python3.exe, Python 3.12 (source: checked 2026-12-07)

## Commands
- check (the gate): `python3 scripts/check.py`; documents alone: `python3 scripts/verify_ai_document_authority.py` (source: docs/agents/validation.md)
- claim, park or resume a task: `python3 scripts/task_id.py claim --title … --slug … [--prefix …]`, `… park WD-NN`, `… resume WD-NN` (source: scripts/task_id.py)
- record an owner decision on `main`: `python3 scripts/decision_log.py add --task WD-NN --words "…" --decision "…" [--supersedes …] [--rule-out …]` (source: scripts/decision_log.py)
- weekly report PNG pages: `python3 scripts/weekly_report_png.py A:/Frank/AI/Wandice-private/reports/weekly/<date>-weekly-report.md` (reports live in the private repo since WD-29); uses Edge at C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe (source: scripts/weekly_report_png.py, checked 2026-12-09)
- build: `gradlew.bat :app:assembleDebug` with `JAVA_HOME` set to Android Studio's `jbr` and `ANDROID_HOME` to the SDK folder; the app file is app-debug.apk, below the app module's build folder in outputs/apk/debug (it exists only after a build). Android 8.0 (API 26) or newer; library versions in `gradle/libs.versions.toml`, held to those that build against SDK 37.0 (source: WD-46 step 1, 2026-12-22)
- run: the `Medium_Phone_API_37.0` emulator; Wandice and the WD-26 test app share the package name, so installing one replaces the other (source: WD-46 step 1)
- set the emulator's position: `adb emu geo fix <longitude> <latitude>`, then wait about 10 s, because Android reuses a position younger than that; with only the approximate position allowed it updates about every 10 minutes (source: WD-46 step 4)
- time from start point to card: `adb logcat -s Wandice` after a start; measure the release build (`gradlew.bat :app:assembleRelease`, then signed with the local debug certificate), as the debug build is about half a second slower (source: WD-46 step 2)
- the WD-26 test app's build and emulator notes (Amap, ruled out by D-06): in the [WD-26 record](../progress/2026-12-11-wd26-amap-test-app.md)

## Conventions
- language, commits, branches: owned by [document-governance.md](document-governance.md) (language) and [planning.md](planning.md) (commits, branches); base branch `main`
- commit identity: Arshi117 with the GitHub noreply email; history was rewritten on 2026-12-08, so commit IDs older than that no longer match old notes (source: WD-11)

## Delivery
- remote: `origin` is the public repo github.com/Arshi117/Wandice, default branch `main` (source: `git remote -v`, WD-11)
- private companion repo: github.com/Arshi117/Wandice-private (private), local `A:\Frank\AI\Wandice-private` beside this repo, default branch `main`; holds weekly reports and the private material listed in [document-governance.md](document-governance.md); pushing it needs the owner's go-ahead like any push (source: WD-29, 2026-12-11)
- license, CI, release, deploy: none yet; do not add CI without the owner asking (source: repo tree; AGENTS.md)

## Skill applicability
- User-level skills live in ~/.claude/skills, not in git. Chain: clarify-intent (new or large features; not small changes) → product-design → system-architecture → build-core (first real code and refactors); beside them prototype, fix-prompts, agents-md, git-workflow and init-project (source: WD-09, WD-33, WD-39)

## Boundaries
- repo folder `A:\Frank\AI\Wandice`, renamed from `travel-app` on 2026-12-06; records before that use the old path (source: WD-01)
- local-only refs `refs/backup/pre-email-rewrite/*` and `refs/original/*` still hold the old school email: never push them (source: WD-11)

## Unknowns
- OpenStreetMap tag lists, photo share, Chinese names and place-name search were measured in WD-30 (Kuala Lumpur and Berlin samples); Overpass is no longer used (source: WD-30; architecture v2 A-05)
- whether OpenFreeMap's tiles and Supabase (Singapore) are reachable from mainland China without a VPN; tile speed on a phone and on mobile data; whether Overture's biggest squares fit a Supabase function's 2 s of computing (source: architecture v2 sections 6 and 7)
- interaction details Q-10…Q-15, Q-18, Q-19, Q-23, Q-24: for the product doc (source: intent v2 section 7)
- whether our service (Supabase, Singapore) is reachable abroad on a Chinese SIM (source: research Appendix D, architecture v2 A-05)
- Wandice trademark: a trademark agent search is needed before filing (source: intent v2 section 6)
- user validation (interviews, manual draws) has not run; H2 "one at a time" has no evidence (source: research Appendix B, C)
