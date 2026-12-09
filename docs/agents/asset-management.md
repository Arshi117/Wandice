# Asset management

Registry and rules for images, icons, symbols, colors, sounds, video, models, data packs, design sources, tracked evidence and published claude.ai Artifact pages. AGENTS.md links here whenever an asset is added, replaced, moved, generated or retired.

## Registry

| Path | Kind | Source or derived | Notes |
|---|---|---|---|
| `docs/assets/promo/wandice-promo.html` | promo page | source | self-contained HTML, no external resources |
| `docs/assets/promo/wandice-promo.png` | promo image | unknown | 1.7 MB |
| `docs/assets/promo/wandice-promo-travel-tracker.html` | promo page (Travel Tracker concept) | source | self-contained HTML with inline script, no external resources |
| `docs/assets/promo/wandice-promo-travel-tracker.png` | promo image | derived from the HTML above | 1.7 MB, 3200x1800; regenerate with headless Chrome: `chrome --headless=new --hide-scrollbars --force-device-scale-factor=2 --window-size=1600,900 --screenshot=<png> file:///<html>` |
| `docs/assets/promo/wandice-promo-overview.html` | promo page (overview: dice + Travel Tracker) | source | self-contained HTML with inline script, no external resources; reuses both promo phone screens |
| `docs/assets/promo/wandice-promo-overview.png` | promo image | derived from the HTML above | 1.5 MB, 3200x1800; same headless Chrome command as the Travel Tracker promo |
| `docs/reports/weekly/2026-12-06-weekly-report.md` | weekly report text | source | |
| `docs/reports/weekly/2026-12-06-weekly-report.html` | weekly report page | unknown | self-contained HTML, no external resources |
| `docs/reports/weekly/2026-12-06-weekly-report.png` | weekly report image | unknown | 1.0 MB |

(source: repo tree and file sizes, 2026-12-07; promo and weekly reports moved out of the research folder in WD-16, 2026-12-09)

## Unknowns

- Which PNGs were rendered from which HTML, and with what tool.
- Whether any of these pages were published as claude.ai Artifacts, and at which URL.
- License and source of place photos the app will show (see research Appendix D, To verify).

## To fill in

- Size budgets per asset kind.
- Where source and derived files live, and how derived files are regenerated (never hand-edit generated files).
- How long evidence files are kept.
