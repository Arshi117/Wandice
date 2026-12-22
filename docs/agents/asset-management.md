# Asset management

Registry and rules for images, icons, symbols, colors, sounds, video, models, data packs, design sources, tracked evidence and published claude.ai Artifact pages. AGENTS.md links here whenever an asset is added, replaced, moved, generated or retired.

## Registry

| Path | Kind | Source or derived | Notes |
|---|---|---|---|
| `docs/assets/promo/wandice-promo.html` | promo page | source | self-contained HTML, no external resources |
| `docs/assets/promo/wandice-promo.png` | promo image | derived from the HTML above | 1.7 MB, 3200x1800; re-rendered in WD-22 after "避开去过的" was removed, with headless Edge: `msedge --headless --hide-scrollbars --force-device-scale-factor=2 --window-size=1600,900 --screenshot=<png> file:///<html>` |
| `docs/assets/promo/wandice-promo-travel-tracker.html` | promo page (Travel Tracker concept) | source | self-contained HTML with inline script, no external resources |
| `docs/assets/promo/wandice-promo-travel-tracker.png` | promo image | derived from the HTML above | 1.7 MB, 3200x1800; regenerate with headless Chrome: `chrome --headless=new --hide-scrollbars --force-device-scale-factor=2 --window-size=1600,900 --screenshot=<png> file:///<html>` |
| `docs/assets/promo/wandice-promo-overview.html` | promo page (overview: dice + Travel Tracker) | source | self-contained HTML with inline script, no external resources; reuses both promo phone screens |
| `docs/assets/promo/wandice-promo-overview.png` | promo image | derived from the HTML above | 1.5 MB, 3200x1800; same headless Chrome command as the Travel Tracker promo |
| `docs/assets/icons/app-icon.svg` | app icon (final, WD-22) | source | 4 KB, 120x120 viewBox, square full bleed; see [themes.md](../design/themes.md), Icons |
| `docs/assets/icons/app-icon-1024.png` | app icon, square full bleed for app stores | derived from the SVG above | 57 KB, 1024x1024; regenerate by wrapping the SVG in an HTML page with no margin and running headless Edge: `msedge --headless --hide-scrollbars --force-device-scale-factor=1 --window-size=1024,1024 --screenshot=<png> file:///<html>` |
| `docs/assets/icons/app-icon-rounded-1024.png` | app icon, rounded preview | derived from the SVG above with a 27/120 corner radius and a faint edge | 77 KB, 1024x1024; same headless Edge command |
| `app/src/main/res/drawable/ic_launcher_foreground.xml` | launcher icon (Android adaptive icon, front layer; the back layer is plain white) | derived from `app-icon.svg` | 12 KB; every shape converted one to one, its 120 units placed on the visible 72 of 108 dp; convert again if the SVG changes (WD-46) |
| `app/src/main/res/font/playfair_display.ttf` | font for Latin place names, bundled with the app (D-13) | source: Google Fonts, `ofl/playfairdisplay` in github.com/google/fonts, fetched 2026-12-22 | 294 KB, variable weight, used at 800; SIL Open Font License, text in `docs/assets/licenses/playfair-display-OFL.txt` |
| `app/src/main/res/drawable/illus_*.xml` | the twelve category illustrations (P-02) | derived from `docs/design/canvas/Illus-*.dc.html` by `python3 scripts/illustrations.py` | about 45 KB in 12 files; never edit by hand; the word 早餐 on the second breakfast drawing is written by the app, because Android drawables hold no text (WD-46) |
| `app/src/main/res/drawable/ic_offline.xml` | icon of the card without a network | derived from `docs/design/canvas/Card-Offline.dc.html`, converted by hand | 1 KB (WD-46) |
| `app/src/main/res/drawable/ic_restart.xml` | 重来 icon on the end card | derived from `docs/design/canvas/Card-AllSeen.dc.html`, converted by hand | 1 KB (WD-46) |
| `core/src/main/kotlin/app/wandice/core/City.kt` | the 119 cities of the world mode: Chinese names, countries, centres | source: Wikidata (CC0), read 2026-12-22; names shortened to their everyday form, the centres of 新加坡 and 墨西哥城 set by hand | 7 KB; check with `:core:liveCities` (WD-46) |
| `contracts/tiles/*.pbf` | three saved map squares the tests read | source: OpenFreeMap, build 20261220, fetched 2026-12-22, cut down to the places layer | 198 KB; data © OpenStreetMap contributors (ODbL); see `contracts/README.md` (WD-46) |
| `docs/design/canvas/*.dc.html`, `docs/design/canvas/canvas.json` | design canvas source: 57 artboards and the board layout | copy of the [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) canvas, which stays the working copy | 634 KB in 58 files; see Design canvas copy below |

(source: repo tree and file sizes, 2026-12-07; promo and weekly reports moved out of the research folder in WD-16, 2026-12-09; weekly reports moved to the private repo Wandice-private in WD-29, 2026-12-11, and are no longer registered here)

## Design canvas copy

`docs/design/canvas/` holds the canvas's own files exactly as the canvas serves them in its project folder, so the design survives if the canvas is lost. No PNG renders are kept (owner: "存源文件", 2026-12-10, WD-25).

- Copied: canvas version `1796901867-d987`, 2026-12-10, WD-25; refreshed at version `1796969183-fb5e`, 2026-12-11, WD-24 (five artboards for places abroad and twelve category illustrations added, final per the owner's "定稿", `canvas.json` updated, every other file unchanged); every file's sha256 matched the canvas's; refreshed at version `1797474555-65ec`, 2026-12-17, WD-37 (five artboards added for the three-icon wheel, the Google card, the failed key and the 地点来源 pages; 吃饭 added to 图标 · 第二版; 我的 and the five-icon wheel changed; `canvas.json` updated; sha256 matched; not signed off yet); then version `1797474809-04bc`, the same day: the Amap row removed from 我的 · 来源 at the owner's canvas comment ("这个去了，咱用不了"), applied to the copy by the same edit; then version `1797474884-bc05`: the 来源 page merged into 地点来源 at the owner's comment ("这俩个统一起来"), the 来源 row removed from 显示, and the old 来源 artboard marked as merged; then version `1797474969-c6af`: that artboard deleted at the owner's word ("删掉"), its copy removed here, and `canvas.json` taken from the canvas (it also carries the owner's own edit to a row title); then version `1797475043-c759`: "我的 · 地点来源（用 Google 时）" added after the owner asked whether the map changes with Google; this version signed off by the owner ("确认", 2026-12-17); refreshed at version `1797670123-2dc9`, 2026-12-19, WD-42 (six artboards added for the distance band and the start point search, seven changed, eight map artboards titled "已撤销（D-08）" and kept, `canvas.json` updated; every file's sha256 matched the canvas's; `Map-Category.dc.html` re-copied, as the canvas editor had re-saved it with other tag closings and the same content), after the owner's "确认" of 2026-12-19; then version `1797670567-e574`, the same day: the eight retired map artboards deleted at the owner's word ("删"), their copies removed here, and the new row moved into their place in `canvas.json`.
- Not copied: the canvas runtime (`support.js` and the type's other files, which belong to the canvas type, not to this canvas) and the canvas comments. Opened straight from disk, a board will not render correctly; it is meant to be republished, not viewed.
- Refresh after the canvas changes: list the canvas files (`list_files` on the canvas), download every file in its project folder (`read_file` with `paths`), copy them here unchanged, and compare sha256 with the listing. File names keep the canvas's names, because a rename deletes and re-adds the board on the canvas.
- Restore: create a new canvas of the same type and publish these files to its project folder with the same names. Not tried yet.

## Unknowns

- Which PNGs were rendered from which HTML, and with what tool.
- Whether any of these pages were published as claude.ai Artifacts, and at which URL.
- License and source of place photos the app will show (see research Appendix D, To verify).

## To fill in

- Size budgets per asset kind.
- Where source and derived files live, and how derived files are regenerated (never hand-edit generated files).
- How long evidence files are kept.
