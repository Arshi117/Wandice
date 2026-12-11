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
| `docs/reports/weekly/2026-12-06-weekly-report.md` | weekly report text | source | |
| `docs/reports/weekly/2026-12-06-weekly-report.html` | weekly report page | unknown | self-contained HTML, no external resources |
| `docs/reports/weekly/2026-12-06-weekly-report.png` | weekly report image | unknown | 1.0 MB |
| `docs/reports/weekly/2026-12-09-weekly-report.md` | weekly report text | source | written from the Claude Doc draft at 定稿 |
| `docs/reports/weekly/2026-12-09-weekly-report-p1.png` … `-p3.png` | weekly report images, one per A4 page | derived from the `.md` above | about 0.33 MB each, 1588x2246 (A4 at scale 2); made before WD-18 by splitting at the PDF's page breaks by hand; from WD-18 on, regenerate with `python3 scripts/weekly_report_png.py <md>` |
| `docs/reports/weekly/2026-12-09-repo-structure.png` | weekly report figure (repo structure) | derived from the draft doc's diagram widget | 0.3 MB, 1344x1916; screenshot of the widget, no separate source file |
| `docs/reports/weekly/2026-12-09-claim-flow.png` | weekly report figure (task-ID claim flow) | derived from an HTML/SVG kept outside the repo | 0.2 MB, 1520x1940; rendered with headless Edge at scale 2 |
| `docs/assets/icons/app-icon.svg` | app icon (final, WD-22) | source | 4 KB, 120x120 viewBox, square full bleed; see [themes.md](../design/themes.md), Icons |
| `docs/assets/icons/app-icon-1024.png` | app icon, square full bleed for app stores | derived from the SVG above | 57 KB, 1024x1024; regenerate by wrapping the SVG in an HTML page with no margin and running headless Edge: `msedge --headless --hide-scrollbars --force-device-scale-factor=1 --window-size=1024,1024 --screenshot=<png> file:///<html>` |
| `docs/assets/icons/app-icon-rounded-1024.png` | app icon, rounded preview | derived from the SVG above with a 27/120 corner radius and a faint edge | 77 KB, 1024x1024; same headless Edge command |
| `docs/design/canvas/*.dc.html`, `docs/design/canvas/canvas.json` | design canvas source: 54 artboards and the board layout | copy of the [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) canvas, which stays the working copy | 537 KB in 55 files; see Design canvas copy below |

(source: repo tree and file sizes, 2026-12-07; promo and weekly reports moved out of the research folder in WD-16, 2026-12-09)

## Design canvas copy

`docs/design/canvas/` holds the canvas's own files exactly as the canvas serves them in its project folder, so the design survives if the canvas is lost. No PNG renders are kept (owner: "存源文件", 2026-12-10, WD-25).

- Copied: canvas version `1796901867-d987`, 2026-12-10, WD-25; refreshed at version `1796969183-fb5e`, 2026-12-11, WD-24 (five artboards for places abroad and twelve category illustrations added, final per the owner's "定稿", `canvas.json` updated, every other file unchanged); every file's sha256 matched the canvas's.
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
