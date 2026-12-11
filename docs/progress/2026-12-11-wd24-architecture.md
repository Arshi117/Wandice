# WD-24 · Architecture

- Date: 2026-12-11 (started 2026-12-10)
- Status: in progress (written; waiting for the owner's sign-off).

## What was done

- Background: the owner asked to write the architecture doc ("写架构文档"), then went through the questions one at a time ("我们一个一个问题来").
- [Architecture v1](../architecture/2026-12-10-architecture-v1.md): A-01…A-09, each accepted by the owner on 2026-12-11; the owner's words are quoted under each decision. Draft reviewed in the scratchpad and approved ("确认，存吧").
  - A-01 Android only, no iPhone version planned ("先做 Android", then "我们不做iphone版的也行", "可以").
  - A-02 Kotlin + Jetpack Compose ("可以"). First proposed React Native + Expo; the owner chose Kotlin after learning the Expo Amap package has one maintainer.
  - A-03 place data screened by the owner's three tests (reachable, free, photos) across 13 sources; Amap and Google in v1, Baidu and Tripadvisor as second sources ("可以，先接两家").
  - A-04 random draw by Google Nearby Search with no search words, small circles in random order, full circles split; rating filter on the phone, R-04 unchanged ("保持现在的规则", "可以"). Rewritten twice after the owner asked for fewer searches and pointed out that search words in any language change results.
  - A-05 and A-07 Supabase (Singapore) for the place service, login and sync ("就用 Supabase"); email code login only (Q-39, "可以").
  - A-06 no translation service in v1 ("可以").
  - A-08 maps: Amap in mainland China, Google elsewhere, MapLibre with OpenStreetMap as the fallback abroad ("先接谷歌和高德").
  - A-09 six rules to keep providers switchable ("我觉得这些提议不错").
- [Intent v2](../intent/2026-12-08-intent-v2.md): Q-16, Q-17, Q-20 and Q-22 marked answered, with the two architecture risks pointing to their decisions; no R item changed (owner approved: "同意", 2026-12-11).
- Agent docs brought in line: [AGENTS.md](../../AGENTS.md) (the "no stack chosen" red line now points to `docs/architecture/`; route table links v1), [document-governance.md](../agents/document-governance.md) (architecture naming and A-IDs), [project-profile.md](../agents/project-profile.md) (stack, local tools, unknowns).

## Problems met

- Problem: several official pages could not be read by the web fetch tool (Google's terms pages came back empty; Baidu's Place API doc returned 404; Foursquare's field-tier page returned 404).
  - Status: solved for Google, open for Baidu and Foursquare
  - How it was solved: Google's terms and search docs were read with obscura (`obscura fetch … --dump text`), which confirmed Places API terms 15.1 and 15.2 and the Nearby and Text Search parameters. Baidu's photo fields stay unconfirmed until one free test call after sign-up; Foursquare failed on other tests anyway.
  - Ask the instructor: no
- Problem: the first two versions of A-04 would have let the user's language or search words decide which places come back, which the owner spotted.
  - Status: solved
  - How it was solved: switched to Nearby Search, which takes no search text; the test app compares Chinese and local-language answers for the same circles.
  - Ask the instructor: no
- Problem: some prices and terms conflict between sources or are not stated (Amap licence for a free personal app, Tripadvisor's API change, Foursquare's free allowance, Supabase function limits).
  - Status: open
  - How it was solved: each is marked unconfirmed in architecture v1 and listed under its risks; Amap's terms are checked before the trial.
  - Ask the instructor: no

## Evidence / checks

- Sources for every price and rule are listed in architecture v1 section 7 (checked 2026-12-10 and 2026-12-11).
- `python3 scripts/verify_ai_document_authority.py`: passed (104 references in 11 files).
- Not done: nothing installed, signed up for or called; no app code.

## Still open

- DESIGN.md: a small photographer credit line on cards with Google photos (A-03), to be proposed separately.
- Installing Android Studio and the owner's sign-ups for Amap, Google Maps Platform and Supabase each need approval.

## Next step

Install Android Studio and build the throwaway test app (architecture v1 section 5).
