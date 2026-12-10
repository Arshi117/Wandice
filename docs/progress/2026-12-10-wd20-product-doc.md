# WD-20 · Product doc (step 3)

- Date: 2026-12-10
- Status: done. P-01…P-16 and R-01…R-03 confirmed.
- Owner sign-off: "WD-20 完成" (2026-12-10). Merged into `main` and `main` pushed.
- Owner confirmation: asked "确认 P-01 到 P-16、R-01 到 R-03 吗？", the owner answered "确认全部" (2026-12-10).

## What was done

- Product doc v1 written with the clarify-intent skill: [2026-12-10-product-v1.md](../product/2026-12-10-product-v1.md), P-01…P-16, confirmed. Three pages (card, map, Me); opening the app shows a card at once; left = next, right = back without limit, down = "visited" stamp; a navigation icon on the card; start point, range circle and category on the map page; settings and login on the Me page.
- Questions answered by the owner: Q-10…Q-15, Q-18, Q-19, Q-23, Q-24 from intent v2, and Q-25…Q-34 raised here. Q-33 (haptics and sound) deferred until the platform choice (Q-16).
- [Intent v2](../intent/2026-12-08-intent-v2.md): R-01 (world mode with no start point), R-02 (always a background image; items with no data hidden) and R-03 (navigation icon; right swipe goes back) changed by the owner's answers and were reconfirmed; the product-doc questions are marked answered.
- [Surface contracts](../design/surface-contracts.md) rewritten per page with gestures and the states to design.
- [Market research](../research/2026-12-05-market-research.md): one line under D-01 noting the R-03 change.
- [DESIGN.md](../../DESIGN.md): Figma is the design tool, design drafts come after the product doc and before architecture (from the owner's course notes); minimal style rule. Owner: "可以" (Figma), answers to Q-29 and Q-10 (style).
- [document-governance.md](../agents/document-governance.md): product doc naming `YYYY-MM-DD-product-vN.md`.
- [Current status](current-status.md): weekly report sent; WD-16 proposal 4 deferred by the owner ("目前先不做").
- Drafts shown in the scratchpad and approved by the owner: "批准，写入" (2026-12-10).

## Problems met

- Problem: the owner's answers put two gestures on "swipe up" (visited on the card, map page from the bottom), which the app could not tell apart.
  - Status: solved
  - How it was solved: asked as Q-27; the owner moved "visited" to swipe down and kept the map on an upward swipe from the page's bottom area, above the phone's own gesture strip (Q-31, Q-32).
  - Ask the instructor: no
- Problem: swiping up from the very bottom of the screen is the system "go home" gesture on iOS and on Android gesture navigation.
  - Status: open
  - How it was solved: the swipe starts just above the system strip, as in Apple Maps' bottom sheet (P-07); still to be checked in the design drafts and after the platform choice.
  - Ask the instructor: yes, if the design drafts show it is awkward
- Problem: the owner's course notes page is password protected; the headless fetch only got the password form.
  - Status: solved
  - How it was solved: opened it in ego-browser at the owner's request, where the device was already remembered; no password was entered by the agent.
  - Ask the instructor: no
- Problem: printing Chinese text from Python failed with `UnicodeEncodeError` (the console used cp1252).
  - Status: solved
  - How it was solved: set `PYTHONIOENCODING=utf-8` for the command.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed after writing the docs.
- Not checked: no gesture has been tried on a device; nothing is drawn yet.

## Still open

- Q-33 haptics and sound, deferred until Q-16.
- Illustrations for P-02 must be licensed for use in a free app and registered as assets; where they come from is part of Q-17.

## Next step

Low-fidelity design drafts in Figma covering every state in the surface contracts; then the architecture step.
