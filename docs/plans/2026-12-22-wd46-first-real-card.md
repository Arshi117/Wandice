# WD-46 plan · First real card: app scaffold, draw engine, map tiles

- Date: 2026-12-22 · Task: WD-46 · Status: **approved** by the owner on 2026-12-22 ("批准，开始")
- Branch: `claude/wd-46-first-real-card`, one worktree, one session, one commit or more per step.
- Builds on [architecture v2](../architecture/2026-12-19-architecture-v2.md) (build order 1 and 2), [product v1](../product/2026-12-10-product-v1.md) and the card page in [surface contracts](../design/surface-contracts.md).

## Goal

Open the app and swipe through real nearby places, anywhere, with no server of ours.

**In this plan:** the card page in colour style A, the free source from OpenFreeMap's tiles, category fixed to 全部, swiping, current location, world mode, the distance slider.

**Not in this plan (each comes later):** category wheel, start point search, navigation icon, 我的 page, likes, colour style B, photos, opening hours, Overture, Google source, login, giving the app to friends. Icons whose feature is not built are not shown.

## Is everything decided?

| Needed | Where | State |
|---|---|---|
| What the page promises | P-01…P-04, P-09, P-13, P-14, P-20 | confirmed |
| How each state looks | canvas: 默认, 没有照片, 加载中, 没有网络, 都滑完了, 范围内没有地方, 没有定位, 正在定位, 拖动距离拉条 | drawn |
| How it is built | A-01…A-05, A-09, invariants I-1, I-5, I-6 | accepted |
| Haptics | Q-33 | decided 2026-12-22, decision 1 |
| Places of worship in 耍起 | A-03 leaves the OpenStreetMap list to `core/` | decided 2026-12-22, decision 2 |
| Name font for Chinese | themes.md | decided 2026-12-22, decision 3 |
| Test and format tools, oldest Android version | not named in v2 | decided 2026-12-22, decision 4 |

### Decisions (owner, 2026-12-22)

1. **Haptics (Q-33), for what this plan builds:** a light tap on next and on back; nothing on the first card's spring-back; one vibration when the end card appears; while dragging the slider, a very light tick at each whole km below 10 km and every 5 km above, a firmer one at either end; no sound. ("可以"; D-14)
2. **Places of worship do not count as 耍起 for now.** In the nine squares around central Kuala Lumpur the tiles hold about 340 named ones against about 270 museums, parks, gardens and attractions. A-03's Overture list names temples; whether they return is asked again when Overture is built. ("先不算"; D-15)
3. **Name font:** Playfair Display is bundled for Latin names; Chinese names use the phone's own font until a size limit for the app is set, then Noto Serif SC. ("可以"; D-13)
4. **Tools:** Android 8.0 (API 26) or newer; `kotlin.test` with JUnit for tests; ktlint for format; all downloaded into the project by Gradle, no global install. ("可以")

## Order

```mermaid
flowchart LR
  s1[1 Scaffold and check] --> s2[2 First real card] --> s3[3 Swipe] --> s4[4 Current location] --> s5[5 Distance slider]
```

- Every step ends with something to see on the screen, passes the check command, and can be reverted on its own while nothing after it is built.
- **Step 2 carries the most risk** (reading live tiles on a phone, fast enough, with real places in them), so it comes as early as it can.
- The steps share `CardPage` and the draw engine, so they run one after another, not in parallel sessions.

## Steps

### Step 1 · App scaffold and one check command

- [x] **Now:** done 2026-12-22; checked on the emulator only
- **Waits for:** nothing
- **Files:** `settings.gradle.kts`, `gradle/`, `gradlew`, `gradlew.bat`, `core/`, `app/`, `scripts/check.py`; docs: `docs/agents/validation.md`, `docs/agents/project-profile.md`, `docs/agents/asset-management.md` (font)
- **What changes:** an Android project `app.wandice` with two modules, `core` (plain Kotlin, no Android) and `app` (Compose); the card page with the loading state, in style A colours. `scripts/check.py` runs the document check, format, lint and tests in one go.
- **Done when:** the app opens on the emulator and shows the empty loading card from the canvas, on the 石灰白 ground, with no dice and no text. `python3 scripts/check.py` passes, and fails when a test is broken on purpose.
- **Checked with:** `python3 scripts/check.py`; a screenshot beside the canvas artboard 卡片 · 加载中.
- **In parallel:** no, everything waits for it.

### Step 2 · A real card from live map tiles (most risk)

- [x] **Now:** done 2026-12-22; checked on the emulator only
- **Waits for:** step 1
- **Files:** `core/` (place format, map squares, tile reader, category lists, draw), `app/` (tile adapter, `CardPage`, illustrations), three saved tiles as test samples in `contracts/`; docs: `docs/agents/asset-management.md` (illustrations, samples)
- **What changes:**
  - Fixed start point, central Kuala Lumpur, 3 km. The app reads OpenFreeMap's current tile address at start (it carries the build date and changes weekly), shuffles the nine squares, loads four at a time and draws from the first four (A-04).
  - Unnamed places, kinds outside the two lists, and places beyond 3 km are dropped.
  - The card shows the name, with the Chinese one beside it when the tile has it; the category in words; the distance; "★ — · 人均 —"; one of the twelve illustrations, never the same twice in a row.
  - Without a network: the 没有网络 state, which goes on by itself once connected.
- **Done when:**
  - Opening the app shows a real place; opening it again usually shows another.
  - The median of 10 starts on the emulator is at most 1 second from start point to card (A-05).
  - Of 30 cards each for Kuala Lumpur and Guilin, at most 10% are not places (the WD-36 line).
  - Flight mode shows 没有网络; turning it off brings a card without a tap.
- **Checked with:** tests on saved tiles: range (I-5), category lists, no request carries the start point (I-1), a broken tile is skipped; a by-hand command that loads live tiles for both cities and prints counts and 30 draws; timings from the app's log, which never holds the start point.
- **If it fails:** slower than 3 seconds, or more than 10% non-places after one round of fixing the lists: stop and bring the numbers to the owner before step 3.
- **In parallel:** no.

### Step 3 · Swipe to the next, back to the last

- [x] **Now:** done 2026-12-22; checked on the emulator only, vibration not felt yet
- **Waits for:** step 2
- **Files:** `core/` (draw history, end of range), `app/` (card gesture, end card, haptics)
- **What changes:** left for the next card, right for the previous one with no limit; the first card gives a little and springs back; no repeats until every place in range was shown; then the end card with 重来. 扩大范围 joins it in step 5, when there is a slider to point at.
- **Done when:** ten swipes left and ten right show the same ten cards in reverse; slow and fast drags both move exactly one card; with a small saved sample, the end card appears after the last place, and 重来 starts a new shuffle.
- **Checked with:** tests: no repeat (I-6), back order, end card, reshuffle, with a fixed seed; on the emulator, slow and fast drags (WD-26 found slow ones broken); haptics can only be felt on a real phone.
- **In parallel:** no.

### Step 4 · Where I am, or anywhere in the world

- [x] **Now:** done 2026-12-22; checked on the emulator with set positions only, no real location yet
- **Waits for:** step 3
- **Files:** `core/` (start point, world mode), `app/` (location permission and adapter, `CardPage` states, a list of about 100 cities)
- **What changes:** Android's own location service, not Google's (A-08). The draw starts from the last known position while the exact one is being found. Refused: a random city, then a place there, with "吉隆坡 · 马来西亚" where the distance was. Nothing in range: 3 公里内没有合适的地方.
- **Done when:** allowing location shows places near the position set in the emulator; refusing shows five swipes with places from at least three countries; allowing it later in the phone's settings brings nearby cards back.
- **Checked with:** tests with a fake location and a fixed seed; the emulator with a set position, reported as mocked; a by-hand command that checks every city in the list has at least 20 places.
- **In parallel:** no.

### Step 5 · The distance slider

- [x] **Now:** done 2026-12-29; checked on the emulator with set positions only
- **Waits for:** step 4
- **Files:** `core/` (slider scale, loading for large ranges), `app/` (band below the card, saved distance, end card and no-result card)
- **What changes:** the band with the start point icon (it shows the state but opens nothing yet), slider and number; 0.5–50 km, default 3, more room for short distances; applies from the next card; remembered. Large ranges stop loading once 50 unseen places are waiting (A-04). 扩大范围 on the end card and the no-result card pulses the slider's thumb. Hidden in world mode, grey while locating.
- **Done when:** at 1 km the next ten cards are all within 1 km; at 50 km the next card still comes within about a second; the distance is the same after closing and reopening the app; 扩大范围 makes the thumb pulse once.
- **Checked with:** tests: scale both ways, range after a change (I-5), the 50-place stop; on the emulator, the states beside their artboards.
- **In parallel:** no.

## What this plan does not prove

- Speed and swipe feel on a real phone. If the owner has an Android phone, steps 2 and 3 are tried on it as well.
- Whether the tiles load in mainland China without a VPN (architecture v2 section 6). It needs a person there, no code, and can run beside this plan; the result is needed before the service is built.

## Rules while working

- One step at a time: build, check, commit (`WD-46: Step N, …`), tick the box in the same commit, then the next.
- Another problem found on the way goes under Found below; it is not fixed in passing.
- No sign-up, paid call, push or merge without the owner's word. The app is not given to anyone else in this task.
- If a decision changes, the new one is written down with what it replaces; ticked steps stay as they are.

## Found

- Step 1: a cold start of the debug app took 3.0 s on the emulator before any network call. Step 2's one second counts from the start point to the card (A-05), so app start is measured apart from it.
- Step 1: installing the app replaced the WD-26 test app on the emulator (same package name). Its code is still in the prototypes folder.
- Step 2, speed: from start point to card, ten starts of the release build on the emulator took 0.70 to 1.14 s, median 0.82 s (from the tap on the icon: about 1.1 s). The debug build, which Android does not optimise, took a median of about 1.4 s. No real phone and no mobile data yet.
- Step 2, places: of 60 cards per city (30 吃饭, 30 耍起), judged by name only, 2 in Kuala Lumpur and 1 in Guilin are doubtful (such as "Sunlight Plaza", a garden); the line is 10%.
- Step 2, counts within 3 km: Kuala Lumpur 2,112 food places and 147 to go out to, Guilin 92 and 48. With the same chance for every place (A-04), about 93 of 100 cards in Kuala Lumpur are food until the category wheel exists.
- Step 2, left out of 耍起 besides places of worship (D-15): artwork (mostly single statues), castles (in cities mostly mansions nobody can enter), playgrounds, sports centres, libraries. The list is `Kind` in `core`.
- Step 2: the 7-day cache of recent squares (A-05) is not built, so every start loads its tiles again; it belongs with the remembered start point of step 4.
- Step 3, smoothness: on the emulator 15 to 18% of the frames of a swipe come late, about the same as scrolling Android's own Settings there (15%); a real phone has to settle it.
- Step 3, 重来: the end card leaves to the left and a new round starts; the cards seen before stay behind it, and the new round does not begin with the place just seen. Its light tap is our proposal, not in D-14 (surface contracts, Feedback).
- Step 3: map squares the network loses are now asked for again, so the end card comes only when every square in range was read. A range with no place at all still shows the loading card; step 4 draws its own.
- Step 4, speed (release build, emulator, from opening the app's page to the first card, five starts each): a familiar place, from the saved squares, 0.29 to 0.36 s; around the world 0.99 to 1.34 s, median 1.07 s.
- Step 4, first start: the approved location notice (N-2) comes before Android's dialog, once. After 暂不 only the phone's settings can allow the location, until the start point icon is built.
- Step 4, our choices where the documents are silent: a last known position is used at once when it is at most an hour old, otherwise the exact one gets 5 seconds; moving less than 100 m changes nothing; with location switched off the app goes around the world.
- Step 4: the 7-day cache of recent squares (A-05) is built, at most 100 MB; the world mode's squares are not kept.
- Before step 5: 50 km around a point is well over a thousand map squares. The slider needs a limit on how many are loaded; see what A-04 says and measure first.
- Step 5, how much is read (live tiles, 2026-12-29): 50 km is 1,402 squares around Kuala Lumpur, 1,702 around Guilin, 2,269 around Lisbon, 7,105 around Reykjavik. With A-04's stop at 50 waiting places alone, one dense square was enough: up to ten of the next ten cards came from the same 2.4 km. So at least 24 squares are read first, about what 5 km has. At 10 km the ten cards then came from 4 to 9 squares; at 50 km mostly from 3 to 5, now and then still from one or two. The first 24 squares were 2.7 to 5.5 MB at 10 km and 0.4 to 1.2 MB at 50 km.
- Step 5, speed (release build, emulator, from letting go of the slider at 50 km to the next card being ready, five times each): Kuala Lumpur 0.22 to 1.10 s, median 0.23 s; Guilin, mostly mountains, 0.49 to 2.23 s, median 0.92 s. Back to 3 km, from the saved squares: under 0.06 s.
- Step 5, limit: where 50 km hold no place at all (tried in the Sahara), about 1,560 empty squares are read at some ten a second, so the loading card stays for over two minutes (worked out; watched for about 90 s) before the app can say so.
- Step 5, end cards: after a new distance the end card stays until the next left swipe (P-20), and is not kept behind the new cards; after a new start point it is replaced at once, because it speaks of the old place.
- Step 5: the two ways step 4 had not walked on the emulator, tapping 暂不 and allowing the location later on a quick return to the app, both work.
