# WD-36 · Spike: the card page with the current data sources

- Date: 2026-12-17
- Status: done.
- Owner sign-off: "WD-36 完成" (2026-12-17).

## What was done

- Asked by the owner: "我们用spike探一下，目前这个功能做出来会是什么样的". The evidence contract below was shown first and approved: "按契约开做".
- A throwaway phone-sized card page in the ignored folder `prototypes/card-spike/` (`build.py` builds `index.html` from `page.html`). Not in git; it shows other people's photos.
  - Opens on a card; swipe left for the next, right to go back (the first card only gives a little); a plain category list instead of the P-10 wheel; navigation and 我的 do nothing.
  - The twelve signed-off illustrations and the card-page icons are taken from `docs/design/canvas/`; the card layout follows the "海外 · 有照片 / 无照片" artboards.
  - Places: the WD-32 cached OpenStreetMap and Overture files (fetched 2026-12-11), 3 km around the public centres of Kuala Lumpur and Guilin. Rules from WD-30/31/32: Overture confidence ≥ 0.7, duplicates within 60 m with similar names removed, small memorials removed, plus a new name filter for housing (residence, condo, apartment, 小区, 公寓 …). Food never gets a photo (owner, WD-32); 耍起 gets a Commons photo linked to the place or found within 30 m. No rating or cost ("★ — · 人均 —", P-03). No Wikivoyage introductions (about 1% of places in WD-32), so every introduction is the category in words.
  - Evaluation tools outside the phone frame: city switch, data-source tags, a "不是地点" mark and a summary.
- New network calls: Wikidata and Commons only (free, no account, generic client name, 5 s between calls, answers cached).

### Evidence contract (approved before any code)

```
Question: With the current data rules, is swiping through the card page good enough to start the real build?
          (serves the architecture v2 data-source decision and WD-30's open "food abroad has almost no photos")
If good enough → draft architecture v2 on these sources and build the place service and the first real card.
If not → no real code yet; revisit the photo source or the v1 scope.
Hypothesis: about half of 耍起 cards get a real photo; food is all illustrations; illustration repetition and junk places cost the most.
Control: the WD-32 static card preview (same two cities, same sources).
Measure: 30 cards per city and category: real photo, illustration, obvious non-place, missing Chinese name; plus the owner's verdict.
Success means: the owner says "good enough" and non-place cards ≤ 10%.
Failure means: the owner says "not good enough", or non-place cards > 10%.
Stop when: both cities swiped and the owner's verdict given; at most half a day of spike work.
Real: place data, photos and filter rules; the feel of next, back and category switching.
Fake: fixed start points (two public city centres, 3 km); place data fetched once and cached.
Skipped: map page, login and sync, 我的, navigation, double-tap like, a native Android build.
```

### Results (30 cards per city and category)

| | real photo (linked / within 30 m) | illustration | from Overture | non-place |
|---|---|---|---|---|
| Kuala Lumpur 吃饭 | 0 | 30 | 17 | 0 |
| Kuala Lumpur 耍起 | 13 (1 / 12) | 17 | 23 | 8 |
| Kuala Lumpur 全部 | 0 | 30 | 16 | 2 |
| Guilin 吃饭 | 0 | 30 | 7 | 0 |
| Guilin 耍起 | 12 (3 / 9) | 18 | 13 | 2 |
| Guilin 全部 | 7 (0 / 7) | 23 | 11 | 2 |
| **All 180** | **32 (18%)** | **148** | | **14 (7.8%)** |

- Non-place, judged by the agent from names and kinds (the owner marked none): a building or housing estate (KSK Land, Klcc Tower, Duta Vista, Menara Puteri@Brickfields, Le Chateau 2, 清湖苑), a district or township (Xiangshan District twice, 海洋鄉), a school (SK Methodist 2), or a place far outside the 3 km range that Overture puts in the city (LEGOLAND Malaysia and Kota Tinggi in Johor, Jeriau Waterfall at Fraser's Hill, Batu Caves). All 14 come from Overture. Two doubtful ones were not counted: Jalan Hang Kasturi (a pedestrian street, OpenStreetMap tags it as an attraction) and Istana Darul Aman Kedah (OpenStreetMap, not checked). Kuala Lumpur 耍起 alone is 8 of 30 (27%).
- Meals: only 323 of 4,980 food places in Kuala Lumpur and 9 of 122 in Guilin have opening hours the script could read, and unknown hours stay in (R-04). So 早餐, 午餐 and 晚餐 drew from almost the same places, and bars came up as breakfast under a breakfast illustration. Free data cannot say which places suit which meal. Owner decision, 2026-12-17: "合成一个吃饭"; the spike then showed 吃饭, 耍起 and 全部, with the meal illustration chosen by the time of day.
- Guilin's food pool is small (122 places), so chains repeat: 星巴克 5 times and 肯德基 twice in 30 吃饭 cards.
- Chinese names: almost none in Kuala Lumpur (28–30 of 30 cards per category show the original name only); Guilin names are Chinese already.
- Duplicates the 60 m name rule missed in Guilin 耍起: 南溪山公园 twice (one with an English name added), 象鼻山 and 象鼻山公园.

### Verdict: supports

The owner's verdict after swiping: "够格". Non-place cards are 14 of 180 (7.8%), under the 10% line. So the contract's success condition holds: draft architecture v2 on these sources. What it carries into v2: Overture's 耍起 records need a stricter rule than confidence alone (wrong positions far away, buildings and districts under historic_site, mountain and monument), since all non-places came from there.

### After the spike: users' own Google key (2026-12-17)

- The owner proposed letting users plug in their own API, such as Google. Google's terms and pricing were read on Google's own pages (no sign-up, no calls): Maps Platform Terms (last modified 2026-08-26), Service Specific Terms (2026-12-16), Places API and Places SDK for Android policies, Prohibited Territories, pricing, and the Places and Maps SDK for Android usage-and-billing pages. Not legal advice.
  - China is a prohibited territory: no distributing or marketing an app using Google's core services there.
  - Places content may not be shown "with or near a non-Google Map"; only Places UI Kit is exempt.
  - Place IDs may be stored indefinitely, coordinates for up to 30 days; names, ratings and photos may not be cached, so a Google source is queried live, never stored in our place service.
  - Attribution: the Google Maps logo, each photo's author, and a link to the place on Google Maps.
  - The licence is non-transferable and non-sublicensable; end users bringing their own keys is not addressed.
  - Billing must be enabled even within the free use. Free per key each month: Nearby Search Pro 5,000 and Enterprise 1,000 calls, Place Photos 1,000; after that $32, $35 and $7 per 1,000. The Maps SDK for Android is unlimited and free on mobile; Street View is billed (not used).
- Owner decisions:
  - Scope: "就自己做着玩吧，给自己和身边朋友用一用". The place-data source is to be switchable in the app, with the current free sources and options such as Google; the design draft gets that setting.
  - Google cards get their own style with the Google Maps logo and photo author credit: "可以".
  - Each friend uses their own Google key, no shared key: "各用各的".
  - Architecture v2 makes place data a swappable interface, free sources by default and Google optional: "可以".
  - With Google as the source, the map page switches to a Google map too: "一起换".

## Problems met

- Problem: Commons answered 429 (too many requests) partway through Guilin; a failed lookup would have counted as "no photo".
  - Status: solved.
  - How it was solved: stopped the run; every answer is now cached, a lookup that fails all retries is recorded as failed instead of empty, and calls are 5 s apart. The rerun reported 0 failed lookups.
  - Ask the instructor: no.
- Problem: the browser pane opens a local HTML file as a `data:` URL, so the page could not use storage or load its local photos.
  - Status: solved.
  - How it was solved: served the spike folder with Python's built-in web server on localhost through the pane's `.claude/launch.json`, which the pane reads only from the main checkout; that file is left untracked there.
  - Ask the instructor: no.
- Problem: the per-category "no Chinese name" count reads 30 of 30 for Guilin, because names already in Chinese do not get a separate Chinese name.
  - Status: open (affects only that count).
  - How it was solved: noted here; the count is not used for Guilin.
  - Ask the instructor: no.

## Evidence / checks

- `build.py` runs on 2026-12-17 from the owner's computer: 0 failed lookups, 29 photos downloaded; numbers above from its `stats.json` and `draws.json` (kept in the ignored folder).
- The page checked in the browser pane at a 375 × 812 phone size: illustration card, photo card with credit line, category menu.
- `python3 scripts/verify_ai_document_authority.py`: see the commit.
- Not checked: whether each 30 m photo shows its place (not judged photo by photo in this spike; WD-32 found about 9 of 15 did for 耍起); other cities or start points; a real phone; Overture's newer releases.

## Still open

- 吃饭 replaces 早餐, 午餐 and 晚餐 (owner: "合成一个吃饭"): changes to R-07 and to P-02 and P-10 are to be drafted for the owner's review; nothing is built on it until confirmed.
- A stricter rule for Overture's 耍起 records, to set in architecture v2.
- The WD-30 and WD-32 open items still stand (place-name search, nearby-photo rules, Foursquare, User-Agent contact).

## Next step

Draft architecture v2 and the R-07 / product-doc changes for the owner's review, citing this record.
