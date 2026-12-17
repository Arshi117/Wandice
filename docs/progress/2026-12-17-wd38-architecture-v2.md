# WD-38 · Architecture v2: swappable place source, Google option

- Date: 2026-12-17
- Status: in progress.

## What was done

- Asked by the owner after WD-37: "开始架构 v2". Run with the system-architecture skill.
- Read upstream: architecture v1, intent v2 (R-07, R-25), product v1 (P-02, P-10, P-13, P-20, P-22), and the records of WD-30, WD-31 and WD-32 (still in progress on their branches) and WD-36.
- Checked on Google's own pages (2026-12-17, no sign-up, no calls): Maps SDK for Android takes its key only from the app's manifest, so a Google map cannot use each user's own key; Places SDK for Android takes a key at run time; Nearby Search (New) field-to-SKU mapping, free amounts and prices; terms 15.2 (no non-Google map) and 15.3 (coordinates cached up to 30 days).
- Draft architecture v2 written to the session scratchpad for the owner's review (draft-review route), state `proposed`: A-03, A-04, A-05, A-08, A-09 replaced; A-10 (Google source) and A-11 (data build) added; open questions Q-42 (feasibility gate: the Google map) to Q-46.

## Problems met

- Problem: the Google map in R-25 ("the map page shows a Google map") cannot use each user's own key on Android.
  - Status: open (owner's choice, Q-42).
  - How it was solved: taken back to the owner as a feasibility gate with three options in the draft.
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

- The owner's review of the draft and answers to Q-42 to Q-46; approval of decisions by ID.

## Next step

Revise the draft with the owner, then write it to `docs/architecture/` after approval.
