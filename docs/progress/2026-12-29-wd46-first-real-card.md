---
type: progress
status: done
date: 2026-12-29
task: WD-46
scope: "The first working app: real nearby or worldwide places as cards, swiped one by one, with a distance slider"
topics: [app, cards, map-tiles, location, slider]
---

# WD-46 · First real card: app scaffold, draw engine, map tiles

- Date: 2026-12-29 (started 2026-12-22)
- Status: done.
- Owner sign-off: "完成了" (2026-12-29).

## What was done

- Asked by the owner: "写计划草稿", then "批准，开始" on the [plan](../plans/2026-12-22-wd46-first-real-card.md) and one go-ahead per step. The plan's Found section holds the measurements and small choices of each step.
- Step 1: the Android project with its two parts, `core/` (the rules, plain Kotlin) and `app/` (screens, network, location), and one check command, `python3 scripts/check.py`.
- Step 2: real places read live from OpenFreeMap's tiles; the first card with name, kind, distance and our own illustrations.
- Step 3: swipe left for the next card, right for the previous ones; the end card with 重来; vibrations.
- Step 4: cards around the phone's position, or from 119 cities around the world when the location is refused, switched off or not found; the location notice before Android's own question; the map squares of recent areas kept for 7 days, so a familiar place opens without a network.
- Step 5: the band below the card with the start point icon and the distance slider, 0.5 to 50 km; 扩大范围 on the end cards.
- Owner decisions recorded on `main`: D-13 (fonts), D-14 (haptics), D-15 (no places of worship) ("可以", "可以", "先不算").

## Problems met

- Problem: with location allowed later in the phone's settings, the app went on showing the world.
  - Status: solved
  - How it was solved: a quick trip to the settings pauses the app without stopping it; the app now looks at the permission on every return.
  - Ask the instructor: no
- Problem: at 10 or 50 km, up to ten cards in a row came from the same 2.4 km, because one dense map square already filled the approved stop of 50 waiting places (A-04).
  - Status: solved for 10 km, better but not gone at 50 km
  - How it was solved: at least 24 squares are read before the stop counts. Reading more would cost more mobile data.
  - Ask the instructor: no
- Problem: 50 km without a single place (a desert, the open sea) shows the loading card for over two minutes.
  - Status: open
  - How it was solved: not solved; measured only. It takes about 1,560 empty squares to know that nothing is there.
  - Ask the instructor: no
- Problem: an end card about the old position ("500 米内没有合适的地方") stayed after the right position was found.
  - Status: solved
  - How it was solved: a new start point now replaces an end card at once; only a new distance keeps it until the next swipe.
  - Ask the instructor: no
- Problem: the emulator reported old positions after a move, which looked like an error in the app.
  - Status: solved
  - How it was solved: Android reuses a position a few seconds old; wait about 10 s after setting one. Written into the [project profile](../agents/project-profile.md).
  - Ask the instructor: no

- Problem: after sign-off, the check command failed on `main` although it had passed in the task's worktree: ktlint also read the old experiment code that lies only in the main folder, and the project profile named the built app file, which a fresh folder does not have.
  - Status: solved
  - How it was solved: stopped and asked; at the owner's word ("可以，修好推送") ktlint now leaves out the experiments, and the profile describes where the app file lies instead of naming its path.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/check.py`: ok (2026-12-29): documents, format, lint, tests. The tests hold that the exact start point is never sent, that every card is within the distance, and that no place repeats.
- By hand against the live tiles: `:core:liveTiles` (Kuala Lumpur, Guilin; 2026-12-22) and `:core:liveCities` (at least 49 places in each of the 119 cities; 2026-12-22).
- On the emulator with set positions (public city centres and a desert, mocked): allowed, refused, allowed later, location off, flight mode, nothing in range, all seen, 1 km, 50 km, the distance after reopening.
- Speed of the release build on the emulator: first card at a familiar place about 0.35 s, a new one 0.8 s, around the world 1.1 s; the next card after choosing 50 km 0.2 s in Kuala Lumpur and 0.9 s in Guilin (medians; slowest 2.2 s).
- Not checked: a real phone, a real position, mobile data, how the vibrations feel, a screen reader, the tiles from mainland China without a VPN.

## Still open

- For the owner: whether D-15 also covers other place sources; whether artwork, castles, playgrounds, sports centres and libraries stay out of 耍起; the light tap of 重来 and the silent buttons of the location notice.
- The location notice lost its clause about choosing a start point on the map (D-08). After 暂不 only the phone's settings can allow the location, until the start point search is built.
- The first-launch notice (N-1) still describes Amap; it has to be rewritten and built before friends get the app.

## Next step

- The next piece of the app, chosen by the owner from the architecture's build order; the open points above go with the tasks that touch them.
