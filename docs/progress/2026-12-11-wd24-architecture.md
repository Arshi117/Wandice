# WD-24 · Architecture

- Date: 2026-12-11 (started 2026-12-10)
- Status: done.
- Owner sign-off: "WD-24 完成" (2026-12-11).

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
- Revision, same day: Google's billing asked for a prepayment the owner cannot make ("google要我预付，我没钱"); Amap's service abroad starts at ¥12,000. First moved abroad to Tripadvisor ("用 Tripadvisor", draft approved "确认，存吧"); opening its sign-up page showed that the free Content API ended on 2026-08-31 and its successor Terra gives only 1,000 free places per account. Abroad then moved to OpenStreetMap for places, Wikimedia Commons for photos where a place links to one, and MapLibre with OpenFreeMap for the map; Google and Tripadvisor are "later, with a budget" (owner: "先用这个吧", draft approved "确认，存吧"). A-03, A-04, A-05, A-06, A-07, A-08, A-09 and sections 1, 2, 5, 6 and 7 rewritten; new open question Q-41 (photo places first abroad?).
- [Surface contracts](../design/surface-contracts.md): card and map rules for places abroad settled (photo credit line, "来源" page, "—" for rating and cost, several illustrations per category, OpenStreetMap credit on the map); draft approved ("设计提案确认，存吧").
- [Design canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o): five artboards drawn for places abroad at the owner's request ("这个打开画布，我们画一下吧"): two card states, the map credit, the bottom of 显示 and the 来源 page; the repo copy in `docs/design/canvas/` refreshed (sha256 matched). Main merged into this branch first to bring in WD-23 and WD-25.
- Category illustrations: the owner decided "插画我们自己画" in the one-line style of the in-app icons (2026-12-11). Three breakfast samples were drawn; the owner approved them ("可以") and asked for lunch, dinner and 耍起 too ("还有中餐，晚餐，耍起"), so twelve were drawn. The owner then found them too specific ("如果我抽到的是卡丁车呢": a 摩天轮 picture cannot stand for every 耍起 place) and approved redrawing them as generic scenes ("可以，按这个重画"): meals told apart by time of day (sunrise, noon, moon) with generic tableware and shopfronts (晚餐 3 redrawn as a lamp-lit table after the comment "我看不出来是晚餐", and 晚餐 2 as a restaurant with cutlery on its sign after "我看不出来这是晚餐店"; 午餐 3 as a noon clock over a hot bowl after "看不出来是菜单，换个描述吧，不要画菜单"; 午餐 2 first as a lunch box, then as a busy eatery under the noon sun with a waiter carrying dishes, as the owner described; 早餐 2 as a clerk handing a paper bag marked 早餐 across the counter, as the owner described; 早餐 3 as a fried egg, toast and a hot drink by a sunrise window after "早餐3也看不出来"; 早餐 1 as a steaming breakfast cart at sunrise after "和三重叠了"), 耍起 as going out (a person shopping along a street, at the owner's canvas comment "变成小人逛街吧"; a map with a marker, footprints to a flag). The owner signed off the twelve as final ("定稿", 2026-12-11); they are on the canvas ("插画 · 早餐/午餐/晚餐/耍起 1/3…3/3") and in the repo copy. Place-type-specific pictures are left for later.
- [Product v1](../product/2026-12-10-product-v1.md) P-02 revised: we draw the illustrations ourselves, three general scenes per category in the icons' one-line style, picked at random; under 全部 a food place uses the meal that fits the time of day and any other place uses 耍起. The owner approved the draft ("Approve draft") and confirmed it ("确认 P-02", 2026-12-11). Following it, the "插画" row was removed from the 来源 board and the surface contracts now say our illustrations need no credit line.
- App package name `app.wandice` (owner: "可以"); needed with the debug signature fingerprint for the Amap Android key.
- Set-up with the owner: Android Studio installed by winget (owner: "搞吧") and opened for its first-run setup; Supabase organization `Wandice` and project `wandice` (Free, Singapore) created: the form filled in at the owner's request ("你帮我选好来吧"), the database password set and the project created by the owner, RLS on new tables turned on; Amap personal developer certified by the owner; Google Cloud project `wandice` created, the auto-made unrestricted key deleted, billing not linked.
- [Intent v2](../intent/2026-12-08-intent-v2.md): Q-16, Q-17, Q-20 and Q-22 marked answered, with the two architecture risks pointing to their decisions; no R item changed (owner approved: "同意", 2026-12-11).
- Agent docs brought in line: [AGENTS.md](../../AGENTS.md) (the "no stack chosen" red line now points to `docs/architecture/`; route table links v1; the paid-API example names Google Places and Tripadvisor), [document-governance.md](../agents/document-governance.md) (architecture naming and A-IDs), [project-profile.md](../agents/project-profile.md) (stack, local tools, accounts, unknowns).
- Q-41 answered: abroad, places with a photo do not come first; the order stays random under the existing search rule (owner: "不，都是随机的，遵循我们之前规定的搜索rule"). The Amap test app (WD-26, done) passed its three checks.

## Problems met (revision)

- Problem: Google Maps Platform's billing account showed "Your free trial requires a prepayment" and "This billing account is closed"; the owner cannot prepay.
  - Status: solved by changing the source abroad
  - How it was solved: rechecked the screened sources for one that is free with no prepayment; Amap abroad is paid from ¥12,000; Tripadvisor's legacy FAQ was read first and was out of date; the Terra pricing and migration pages showed the change. The owner chose OpenStreetMap after seeing what its cards lack.
  - Ask the instructor: no
- Problem: architecture commit a0c46e3 recorded Tripadvisor as free from its outdated legacy FAQ.
  - Status: solved
  - How it was solved: replaced by the OpenStreetMap revision in the next commit; Terra's own pricing page is now the source.
  - Ask the instructor: no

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
- Kuala Lumpur OpenStreetMap sample: one Overpass count query on 2026-12-11 (numbers in architecture v1 A-03).
- Not done: no paid API called; Supabase not signed up for; Android SDK not downloaded; no app code.

## Still open

- Amap Android key: the owner finished Android Studio's first-run setup (SDK in the default folder). No debug keystore existed yet, so one was made with Android's standard debug settings at `%USERPROFILE%\.android\debug.keystore` (outside the repo; Android Studio signs debug builds with it). Its SHA1 is `6E:86:08:CC:40:B4:84:75:11:56:7F:07:9A:97:15:F1:D7:DA:2C:8A`. The key "wandice-android" was created in Amap's console on 2026-12-11 under the app "wandice" (Android platform, package `app.wandice`, this SHA1 for both debug and release): the agent filled the form at the owner's request, the owner ticked the terms and submitted. The key value stays with the owner and goes into a local, uncommitted config when the test app exists, never into git. The form notes that without a paid licence the key is for short, small-scale testing only; app-store listing or public availability counts as unlicensed use.
- Amap terms for a free personal app (read 2026-12-11: [service agreement](https://lbs.amap.com/pages/terms/) dated 2025-12-03, [quotas and licence](https://lbs.amap.com/upgrade), [licence agreement](https://lbs.amap.com/pages/authorization)): the personal free quota is for "个人研究学习目的" and non-commercial use; "commercial" includes any direct or indirect "收益或利益", so a free trial for friends is not clearly covered; the paid licence is ¥50,000 a year. Also: Amap content (POI data, photos, reviews) may be shown only through the service and must not be stored, cached or screenshotted (3.5, 4.12); no ads anywhere near it (6.1); a user agreement and privacy policy are required before SDKs that collect personal data (8.3); the service is meant for developers and end users in mainland China, and use elsewhere without written permission is at our own risk (14.1). Open: ask Amap by ticket whether the trial counts as non-commercial; liked places from Amap should keep only the POI ID and fetch the rest again; the test app, run from outside mainland China, is such use.
- Supabase: the owner signed up (2026-12-11). Reachability from mainland China is not tested: this machine is outside mainland China (no proxy; `supabase.com` and `api.supabase.com` answer in under 0.6 s from here, which says nothing about the mainland). A test needs someone or a test service inside mainland China and the project's URL. Public reports (2021–2026) describe access from the mainland as unstable rather than fully blocked.

## Next step

The test app is done (WD-26). Next: build the place service and the first real card (architecture v1 section 5, step 4).
