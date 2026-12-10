# Surface contracts

One section per surface: what it looks like, which states it has, which gestures it supports. The overall rules are in the root `DESIGN.md`; what each surface does is in the [product doc](../product/2026-12-10-product-v1.md) (P-xx). When changing, touch only the relevant section.

- Status: **draft**. Layout below is settled in words only; nothing has been drawn yet. Design drafts in Figma cover every state listed here.

## Card page

- Settled:
  - The app opens on this page with a card already rolled; no dice screen, no roll button. (source: P-01)
  - One full-screen card at a time; background is the place's photo or a category illustration; name, introduction, distance (or "City · Country" with no start point), rating and cost, each hidden when it has no data. (source: R-02, P-02, P-03, P-13)
  - The card's only tappable element: a small round navigation icon in its top-right corner. (source: R-03, P-06)
  - Besides the card, only the "我的" icon at the bottom of the screen: no tags, no tab bar. (source: DESIGN.md minimal style, P-11)
- Gestures:
  - Finger left: next random card. Finger right: previous card, with no limit. No stamp on either. On the first card since opening, the card springs back. (source: P-04)
  - Finger down inside the card: a "去过" stamp fades in on the photo as the finger moves; release marks visited and shows the next card; letting go early cancels. (source: P-05)
  - Swipe up from the page's bottom area, starting just above the phone's own gesture strip: opens the map page. The strip itself stays the system's. (source: P-07)
- States to design: loading the first card; loading the next card; photo failed to load (falls back to the category illustration); no place in range (suggests widening the range, R-01); no location permission (world mode, P-13); offline.
- Open: the stamp's look; the card transition (whether it hints at a dice); the navigation icon's look.

## Map page

- Settled:
  - Opens from the card page's bottom-area swipe; swipe down returns to the cards. The "我的" icon sits at the bottom of the screen. (source: P-07, P-11)
  - The range is a circle around the start point; pinch to resize; radius shown in a corner; 0.5–50 km, default 3 km. (source: P-09)
  - Start point: located automatically; search a place name or drag the map to move it; a relocate icon returns to the current location. (source: P-08)
  - Category: one small round icon that opens our category icons. (source: P-10)
- States to design: locating; location refused (empty start point, world view); search with no results; offline.
- Open: check in the design drafts that the bottom-area swipe does not clash with the system home gesture (Q-32); the look of the relocate, category and "我的" icons.

## Me page

- Settled: holds the "don't roll places I've visited" toggle (default on) and login. (source: P-11, P-12, P-15)
- Open: layout; how the user returns to the previous page.

## Feedback (standing rule)

- Proposed, deferred until the platform choice (Q-16, Q-33): light haptic tap on next and previous; firmer tap when the stamp lands; sound off by default.
