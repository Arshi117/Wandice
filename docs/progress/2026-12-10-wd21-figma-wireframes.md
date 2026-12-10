# WD-21 · Low-fidelity design drafts

- Date: 2026-12-10
- Status: in progress; the owner says the wireframes are settled ("这版设计图定好了"); the changed P and R items wait for confirmation by ID, and the task waits for the owner's sign-off.

## What was done

- Low-fidelity wireframes on the Claude design canvas: [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) (private to the owner). 25 artboards, one per state in the [surface contracts](../design/surface-contracts.md):
  - Card page (12): default; swipe left for next; swipe right for previous; swipe down to mark visited; double-tap to like; right swipe on the first card springing back; no photo; loading; no place in range; every place in range seen; no location (world mode); offline.
  - Map page (8): default; pinch to change the radius; category dial; the dial as a wheel with more categories; search with recent start points; search with no results; locating; no location permission.
  - Me page (5): Me; liked folders; inside a folder (swipe left to delete); the long-press menu; language and names.
- Grayscale with Noto Sans SC; blue marks are annotations, not UI. Place names and numbers on the cards are made-up samples. The generator script and the canvas index stayed in the session scratchpad; the canvas itself is the source.
- Revised through about 45 of the owner's canvas comments, each answered in its thread. Main changes: no grab handle; "我的" icon at the bottom right; smaller inset card; card text straight on the picture with adaptive colour and no box; names never cut off and without brackets; see-through navigation icon; the map opens with a swipe down at the top; "去过" as a Reigns-style band instead of a stamp; stand-ins for missing data; radius shown only while pinching; outlined pin for the start point; the category name shown briefly; swipe right for the previous card; end-of-range card with "重来" and "扩大范围"; liking with folders; a language and names page.
- Options the owner rejected on the canvas: a category grid, user-made categories, a language list beyond 简体中文 in v1, vibration on the first-card spring-back.
- Owner-approved drafts written (owner: "批准，写入"): [product doc v1](../product/2026-12-10-product-v1.md) (P-03, P-04, P-05, P-07, P-09, P-10, P-11 changed and P-17…P-21 new, all proposed; Q-32 reopened; Q-35 and Q-36 answered on the canvas) and [intent v2](../intent/2026-12-08-intent-v2.md) (R-02 and R-21 changed, R-23 new, all proposed).
- [surface contracts](../design/surface-contracts.md) rewritten to match the canvas; [DESIGN.md](../../DESIGN.md) gains two settled rules (text on pictures; never cutting off place names) and the design tool change (owner: "改用 Claude 画布").

## Problems met

- Problem: Figma's MCP refused to draw: the owner's Figma account is on the Starter plan with a View seat, whose MCP call allowance is only a few calls a month. Reading Figma's own skill files, checking the account and fonts used it up before the first drawing call. An empty file "Wandice · v1 wireframes" was left in the owner's Figma drafts.
  - Status: solved
  - How it was solved: the owner chose the Claude design canvas instead of upgrading Figma. Lesson: on a Figma Starter plan, each MCP call (reads included) counts, so plan the calls before starting.
  - Ask the instructor: yes, whether the course expects a paid Figma plan for design drafts
- Problem: the owner edited the canvas in the browser while comments were being handled, so a publish could overwrite their edits.
  - Status: solved
  - How it was solved: before each publish the live files were read back and compared with the local copy; one moved board in the canvas index was taken over instead of overwritten.
  - Ask the instructor: no
- Problem: two misreadings of comments: the "去过" restyle first missed the Reigns look the owner meant, and the language list was removed when only the translation part was meant to go.
  - Status: solved
  - How it was solved: redone from the owner's follow-up comments and screenshot; ambiguous comments are now answered with a question before a large change.
  - Ask the instructor: no

## Evidence / checks

- Each artboard was checked by reading its generated layout (sizes, wrapped lines, overlaps) and the owner's review on the canvas, not by an automated render.
- `python3 scripts/verify_ai_document_authority.py`: passed ("ok: 93 reference(s) checked in 10 file(s)").

## Still open

- The owner's confirmation by ID: P-03, P-04, P-05, P-07, P-09…P-11, P-17…P-21, R-02, R-21, R-23.
- Q-32 (the top swipe-down against the system pull-down) and Q-33 (haptics and sound) wait for the platform choice.
- Icons, colours and type are placeholders; they belong to the visual design step.
- The empty Figma file can be deleted by the owner in Figma if unwanted.

## Next step

The owner confirms the items and signs off WD-21; then visual design, then the architecture step (Q-16, Q-17, Q-20, Q-22).
