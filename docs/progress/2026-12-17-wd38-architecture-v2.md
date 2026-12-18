# WD-38 · Architecture v2: swappable place source, Google option

- Date: 2026-12-17
- Status: done (closed at the owner's word before review ended; the draft architecture v2 was not written to `docs/`, and Q-43 to Q-46 stay unanswered; the no-map decision is D-08 in the decision log).
- Owner sign-off: "把这些任务标记成完成，合并到main，并且删除分支"; "WD-38 和 WD-39 都完成" (2026-12-18, WD-40 session).

## What was done

- Asked by the owner after WD-37: "开始架构 v2". Run with the system-architecture skill.
- Read upstream: architecture v1, intent v2 (R-07, R-25), product v1 (P-02, P-10, P-13, P-20, P-22), and the records of WD-30, WD-31 and WD-32 (still in progress on their branches) and WD-36.
- Checked on Google's own pages (2026-12-17, no sign-up, no calls): Maps SDK for Android takes its key only from the app's manifest, so a Google map cannot use each user's own key; Places SDK for Android takes a key at run time; Nearby Search (New) field-to-SKU mapping, free amounts and prices; terms 15.2 (no non-Google map) and 15.3 (coordinates cached up to 30 days).
- Draft architecture v2 written to the session scratchpad for the owner's review (draft-review route), state `proposed`: A-03, A-04, A-05, A-08, A-09 replaced; A-10 (Google source) and A-11 (data build) added; open questions Q-42 (feasibility gate: the Google map) to Q-46.
- Owner decision on Q-42, 2026-12-17: no map in the app: "我们不显示地图了，直接换成一个拉条，上面可以拉动调整距离"; for both sources ("两种来源都不要地图"); the start point can still be changed by searching a place name ("保留搜地名换起点"); the slider sits below the card on the same page and the map page goes ("就在卡片下方，同一个页面，地图页就不要了"). The draft's A-08 now drops the map (no MapLibre, OpenFreeMap or Protomaps), keeps Nominatim search through the place service, and lists the product, intent and design changes this needs.

## Problems met

- Problem: the Google map in R-25 ("the map page shows a Google map") cannot use each user's own key on Android.
  - Status: solved.
  - How it was solved: taken back to the owner as a feasibility gate; the owner dropped the map altogether (above).
  - Ask the instructor: no.
- Problem: the draft could not be opened in the file pane because the session was not open in any window.
  - Status: solved.
  - How it was solved: gave the owner the draft's full path in chat.
  - Ask the instructor: no.

## Evidence / checks

- Google facts: the pages listed in the draft's section 8, read 2026-12-17.
- `python3 scripts/verify_ai_document_authority.py`: see the commit.
- Not checked: Supabase's free-plan amounts today; Google's JavaScript map free amount; reachability from mainland China.

## Still open

- The owner's review of the draft and answers to Q-43 to Q-46; drafts of the product, intent and design changes for the no-map decision; approval of decisions by ID.

## Next step

Revise the draft with the owner, then write it to `docs/architecture/` after approval.
