# WD-21 · Low-fidelity design drafts

- Date: 2026-12-10
- Status: in progress; drafts await the owner's review.

## What was done

- Low-fidelity wireframes on the Claude design canvas: [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) (private to the owner). 17 artboards, one per state in the [surface contracts](../design/surface-contracts.md):
  - Card page (9): default; swipe left for next; swipe down with the "去过" stamp; right swipe on the first card bouncing back; no photo (category illustration, missing items hidden); loading; no place in range; no location (world mode, "City · Country"); offline.
  - Map page (7): default (circle, radius label, search, category and relocate icons); pinch to change the radius; category dial; search with the 5 recent start points; search with no results; locating; no location permission.
  - Me page (1): login (optional) and the exclude toggle, on by default.
- Grayscale with Noto Sans SC; blue marks are annotations, not UI. Place names and numbers on the cards are made-up samples.
- [DESIGN.md](../../DESIGN.md): the design tool is now the Claude design canvas (owner: "改用 Claude 画布"), and the canvas link is listed there.

## Problems met

- Problem: Figma's MCP refused to draw: the owner's Figma account is on the Starter plan with a View seat, whose MCP call allowance is only a few calls a month. Reading Figma's own skill files, checking the account and fonts used it up before the first drawing call. An empty file "Wandice · v1 wireframes" was left in the owner's Figma drafts.
  - Status: solved
  - How it was solved: the owner chose the Claude design canvas instead of upgrading Figma. Lesson: on a Figma Starter plan, each MCP call (reads included) counts, so plan the calls before starting.
  - Ask the instructor: yes, whether the course expects a paid Figma plan for design drafts
- Problem: the first canvas draft had an annotation over the card's info text on the default card.
  - Status: solved
  - How it was solved: moved it into the bottom area beside the "我的" icon.
  - Ask the instructor: no

## Evidence / checks

- Each artboard was checked by reading its layout (sizes, wrapped lines, overlaps), not by rendering; the owner has not reviewed the drafts yet.
- `python3 scripts/verify_ai_document_authority.py`: passed.

## Still open

- Owner review of the 17 artboards.
- Icons are placeholders; stamp, navigation icon and category icons get their own design later.
- Haptics and sound (Q-33) wait for the platform choice.
- The empty Figma file can be deleted by the owner in Figma if unwanted.

## Next step

Revise the drafts from the owner's comments; then the architecture step (Q-16, Q-17, Q-20, Q-22).
