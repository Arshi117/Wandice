# WD-04 · Promo images: footprints and overview

- Date: 2026-12-07
- Status: done

## What was done

- Made a promo image for the footprint feature (Travel Tracker) in the same style and size as the existing dice promo: a lit-up world map, photos and a travel diary.
  → [HTML source](../research/promo/wandice-promo-travel-tracker.html), [PNG](../research/promo/wandice-promo-travel-tracker.png)
- Made an overview promo image: two phones side by side, ① "Roll the dice, set off" ② "Record as you go, light up your footprints", with the tagline "Roll a dice and wander; wherever you go lights up." The footprint pair is labelled "planned".
  → [HTML source](../research/promo/wandice-promo-overview.html), [PNG](../research/promo/wandice-promo-overview.png)
- Owner's request: the copy should not say "record it when you're back" but record along the way during the trip; all four pieces of copy were changed to the wording the owner approved.
- The original dice promo was not touched.
- Both new images are registered in the [asset table](../agents/asset-management.md), with the headless Chrome command to re-render them (3200×1800, 2× pixels).
- The images' on-screen copy is in Chinese, because the v1 app UI is Chinese only (D-03).

## Evidence

- Both PNGs were rendered from HTML with headless Chrome and checked by eye after rendering (no overflowing or overlapping text).
- The places, numbers, diary and photos in the images are samples; the photos are CSS-drawn placeholders, not real photos, and not the app's actual UI.

## Still open

- Footprints (Travel Tracker) are not in v1 per the research (six questions §5, D-01); the promo images are concepts only and don't mean it goes into v1.
- Where the promo images will be posted is undecided.

## Next step

Back to WD-03: intent doc v1 (branch `claude/wd-03-intent`).
