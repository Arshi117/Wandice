# Surface contracts

> ⚠ Changed by D-06 (2026-12-11): Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. Lines here that name Amap, 高德, gaode are out of date; revision: WD-31.

One section per surface: what it looks like, which states it has, which gestures it supports. The overall rules are in the root `DESIGN.md`; what each surface does is in the [product doc](../product/2026-12-10-product-v1.md) (P-xx). When changing, touch only the relevant section.

- Status: **draft**. Every state below has a low-fidelity artboard in the [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) (WD-21), shaped by the owner's canvas comments. The P-items it cites were confirmed on 2026-12-10 (WD-21); the WD-22 changes (visited mark moved to a later version) were confirmed on 2026-12-10; the colour-style choice in "显示" (P-21, R-24) was confirmed on 2026-12-10; the category wheel on the card page, the swipe strip above the card and the red like heart (P-07, P-10, P-11, P-17) were confirmed on 2026-12-10. WD-37 (P-02, P-10, P-11, P-22 confirmed 2026-12-17): the wheel by place source, the Google card, the failed key and the 地点来源 pages are drawn and signed off on the canvas (owner, "确认", 2026-12-17).

## Card page

- Settled:
  - The app opens on this page with a card already rolled; no dice screen, no roll button. (source: P-01)
  - One card at a time, inset from the screen edges with rounded corners; background is the place's photo or a category illustration; name, introduction, distance (or "City · Country" with no start point), rating and cost. An item with no data shows a short stand-in (the category in words, or "—"). (source: R-02, P-02, P-03, P-13)
  - Text sits straight on the picture with no box behind it; its colour adapts to the background. The name follows DESIGN.md's name rule. (source: DESIGN.md, WD-21 comments)
  - The card's only tappable element: a small, see-through navigation icon in its top-right corner that adapts to the picture. (source: R-03, P-06, WD-21 comments)
  - Besides the card, only two icons at the bottom right of the screen: "我的", and the category icon just above it; the rest is left free for later icons: no tags, no tab bar, no grab handle. (source: DESIGN.md minimal style, P-10, P-11)
  - A strip just above the card, below the status bar, is where the swipe down to the map starts. (source: P-07, WD-22 comment)
- Gestures:
  - Finger left: the card flies off left and the next random card shows beneath it. Finger right: the card flies off right and the previous card shows beneath it, with no limit. On the first card since opening, a right swipe moves the card a little and it springs back on release, with no vibration. (source: P-04)
  - Finger down inside the card: nothing happens in v1; the gesture is kept for the visited mark (Later version below). (source: P-04, WD-22)
  - Double-tap the picture: a solid red heart pops up in the middle, grows a little, settles and fades in under a second; the place is liked. Double-tap a liked card again: a dashed white heart does the same and the like is removed. (source: P-17, WD-22 comments)
  - Swipe down in the strip just above the card: opens the map page. (source: P-07)
  - Press the category icon: it turns at once into a quarter wheel (radius about 96 pt, on a frosted disc in the ground colour) with the place source's category icons spread evenly along the arc: three (吃饭, 耍起, 全部) with the free source, five (早餐, 午餐, 晚餐, 耍起, 全部) with Google (P-10, WD-37). Keep the finger down and slide: the icon under the finger grows and turns the accent colour, and its name shows inside the arc. Release: that category is chosen and the corner icon becomes its icon; releasing near the centre keeps the old choice. With more than five categories, holding the finger near either end of the arc turns the wheel at about 40° a second (about two categories a second), fading icons out at one end and in at the other. (source: P-10, WD-22 comments; the speed was tried and approved by the owner)
- States drawn: choosing a category with the free source (three icons) and with Google (five icons), both working prototypes; the category chosen; the wheel turning with ten example categories (a working prototype); double-tap like (a working prototype); loading (skeleton, no dice); no photo (category illustration and stand-ins); no place in range (one "扩大范围" icon that opens the map page); every place in range already seen (a left swipe vibrates once and shows "重来" and "扩大范围", P-20); no location permission (world mode, P-13); offline; a Google card; the Google key no longer working.
- Open: the card transition (whether it hints at a dice); final icons (visual design step).
- Settled for places abroad (WD-24, after [architecture v1](../architecture/2026-12-10-architecture-v1.md) A-03 and A-08 moved places abroad to OpenStreetMap; owner: "设计提案确认", 2026-12-11; drawn as "卡片 · 海外 · 有照片（署名）" and "卡片 · 海外 · 没有照片", with "我的 · 显示 · 拉到底" and "我的 · 来源" for the 来源 page):
  - Photo credit: when the picture is a Wikimedia Commons photo, one line of small soft text in the card's bottom-left corner names the author and the licence, for example "摄影 Ahmad Z · CC BY-SA 4.0". It sits on the picture like other text (no box, colour adapts) and is not tappable, so the navigation icon stays the card's only tappable element. Amap photos and our own illustrations (P-02) need no line. (source: Commons reuse rules, architecture v1 A-03)
  - Licence links: the card line names the licence only; the full licences (OpenStreetMap's and each photo's) are in the "授权" group of the 地点来源 page (Me page). Until WD-37 they were on a separate "来源" page reached from the bottom of 显示; the owner had the two merged (canvas comment, 2026-12-17: "这俩个统一起来"). (source: OpenStreetMap attribution guidelines, Commons reuse rules)
  - Rating and cost abroad: OpenStreetMap has neither, so on cards abroad both show "—" like any missing item; P-03 is unchanged. (source: P-03, architecture v1 A-03)
  - More illustrations per category: abroad nearly every food card and most 耍起 cards fall back to an illustration (central Kuala Lumpur: 7 of 3,173 food places link to a photo). So each category gets several illustrations, picked at random and never the same on two cards in a row. We draw them ourselves: three general scenes per category, signed off on the canvas as "插画 · 早餐/午餐/晚餐/耍起 1/3…3/3" (P-02, confirmed 2026-12-11). (source: P-02, architecture v1 A-03)
  - Feedback: none of these adds or changes an interaction, so no new feedback. (source: DESIGN.md standing rule)
- Place source (WD-37, P-22; drawn as "卡片 · 选类别（免费数据：三个）", "卡片 · Google 来源" and "卡片 · Google key 用不了"; signed off (owner, "确认", 2026-12-17)):
  - With Google the card shows the photo author in the bottom-left corner ("照片 Mei L.") and Google's own logo, unchanged, in the bottom-right corner. The navigation icon opens the place in Google Maps, which is the link Google asks for, so it stays the card's only tappable element.
  - Rating comes from Google; cost shows "人均 —" until architecture v2 settles what Google's price data can show.
  - When the key stops working, one line at the top of the card page ("Google key 用不了，已换回免费数据") with a halo and no box fades after a few seconds; it shows once, and the app is back on the free source with 吃饭 in place of the meals.

## Map page

- Settled:
  - Opens from a swipe down in the strip just above the card; a swipe up returns to the cards. (source: P-07)
  - The range is a circle around the start point, shown as an outlined pin; pinch to resize; 0.5–50 km, default 3 km. The radius shows only while pinching, updating live (0.1 km steps under 10 km, whole km above) as bold text with a halo and no box, then fades after release. (source: P-09, WD-21 comments)
  - Start point: located automatically; search a place name or drag the map to move it; a relocate icon returns to the current location. Search remembers the last five start points, kept only on the device. (source: P-08)
  - Icons (search, relocate, 我的) are line drawings with a soft halo and no filled disc. (source: DESIGN.md, backgrounds blend in)
  - The category is no longer chosen here; it moved to the card page. (source: P-10, WD-22)
- States drawn: default; pinching; search; search with no results; locating; location refused (empty start point, world view).
- Open: check that the swipe-down strip above the card does not clash with the system notification or control-centre pull-down (Q-32, after Q-16); offline.
- Settled (WD-24; owner: "设计提案确认", 2026-12-11; drawn as "地图 · 海外（OSM 署名）"): abroad, the MapLibre map shows "© OpenStreetMap contributors" in small text with a soft halo and no box in its bottom-left corner, where the attribution guidelines ask for it; inside mainland China the Amap map keeps its own logo. The relocate and other icons keep clear of that corner. (source: OpenStreetMap attribution guidelines, architecture v1 A-08)

## Me page

- Settled: a close icon returns to the cards. Rows: login (no subtitle), "喜欢" with a count, and "显示" showing the language and colour style. (source: P-11, P-15, P-18, P-21)
- Liked (喜欢): folders as full-width banners; city folders are made automatically, users can add their own with a "+" icon. A banner's picture is the cover the user set, or else the place ranked first in the folder; its name sits on the picture in small, soft text with no icon. (source: P-18)
- Inside a folder: rows of places, newest first until reordered; tap opens the card; swipe left shows a grey "删除"; press and drag reorders; press and release opens a menu: "设为封面", "移到…", "也放进…". A place can sit in several folders and always stays in its city folder. (source: P-19, Q-35, Q-36)
- Place source (地点来源, WD-37, P-22; drawn as "我的 · 地点来源" and "我的 · 地点来源 · 填 Google key"; signed off (owner, "确认", 2026-12-17)): a row on the Me page under 显示, showing the current source. The page has two choices, 免费数据 (default, checked) and Google, each with a line naming its categories; then a "授权" group with the current source's licence links (OpenStreetMap and Commons photos; with Google, one row for Google Maps' terms); then a short note on Google's map, credits, free monthly use and mainland China. With Google chosen (drawn as "我的 · 地点来源（用 Google 时）"), the Google row is checked and shows the key's last digits, and "授权" holds one row for Google Maps' terms in place of the OpenStreetMap and Commons rows. Tapping Google opens the key page: one field, a check icon to save, and a link "怎么拿 Google key". Saving tries the key once: if it works the app switches to Google from the next card and the row shows the last digits of the key; if not, one line under the field says why and nothing switches.
- Display (显示, called 语言和地名 until WD-22): at the top, a real place card drawn in the chosen colour style and name setting, so a change shows at once; then 配色, 地名怎么显示 and 我的语言; "我的语言" lists only 简体中文 in v1, other languages are added when built; "地名怎么显示": both (default), only the Chinese name, or only the original; "配色": two tiles, 地中海 (default, selected with a check and an ink border) and 复古海报, each with a small card thumbnail in its own style; a tap switches the whole app and the preview card at once. (source: P-21, R-18, R-24; colour styles in [themes.md](themes.md))

## Later version (not in v1)

Drawn on the canvas in the "以后版本" row, kept for when the visited mark returns (R-08, R-09):

- Visited mark: finger down inside the card tilts it slightly and a narrow dark band with small "去过" words (no brackets) fades in at the top, in the style of the game Reigns; release marks visited and shows the next card; letting go early cancels. (source: P-05)
- A "去过" row on the Me page opens a list of visited places, newest first; tap opens the card; swipe left shows "取消去过"; an empty list shows one line on how to mark. The "don't roll places I've visited" toggle sits on the Me page, default on. (source: P-12; the list was sketched in WD-22, not decided)

## Feedback (standing rule)

- Proposed, deferred until the platform choice (Q-16, Q-33): light haptic tap on next and previous (none on the first-card spring-back); firmer tap for the like; one vibration when every place in range has been seen; on the category wheel, a very light tick each time the finger moves onto another category and a light tap on release; sound off by default.
- Proposed for the place source (WD-37, same deferral): a light tap when a key is saved and the source switches; a double light tap when a key is refused; no vibration for the failed-key line on the card page, which appears without the user acting.
