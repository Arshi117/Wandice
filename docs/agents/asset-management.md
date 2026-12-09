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
| `docs/reports/weekly/2026-12-09-weekly-report.md` | weekly report text | source | written from the Claude Doc draft at 定稿 |
| `docs/reports/weekly/2026-12-09-weekly-report.pdf` | weekly report PDF | derived from the `.md` above | 0.6 MB; regenerate with `python3 scripts/weekly_report_pdf.py <md>` |
| `docs/reports/weekly/2026-12-09-weekly-report.png` | weekly report image (one long page) | derived from the `.md` above | 1.3 MB, 1680x6480; the PDF script's HTML at 760 px wide, screenshotted with headless Edge at scale 2 and trimmed (no script in the repo) |
| `docs/reports/weekly/2026-12-09-weekly-report-p1.png` … `-p3.png` | weekly report images, one per PDF page | derived from the `.md` above | about 0.33 MB each, 1588x2246 (A4 at scale 2); the PDF script's HTML split at the same headings as the PDF's page breaks, screenshotted with headless Edge (no script in the repo) |
| `docs/reports/weekly/2026-12-09-repo-structure.png` | weekly report figure (repo structure) | derived from the draft doc's diagram widget | 0.3 MB, 1344x1916; screenshot of the widget, no separate source file |
| `docs/reports/weekly/2026-12-09-claim-flow.png` | weekly report figure (task-ID claim flow) | derived from an HTML/SVG kept outside the repo | 0.2 MB, 1520x1940; rendered with headless Edge at scale 2 |

(source: repo tree and file sizes, 2026-12-07; promo and weekly reports moved out of the research folder in WD-16, 2026-12-09)

## Unknowns

- Which PNGs were rendered from which HTML, and with what tool.
- Whether any of these pages were published as claude.ai Artifacts, and at which URL.
- License and source of place photos the app will show (see research Appendix D, To verify).

## To fill in

- Size budgets per asset kind.
- Where source and derived files live, and how derived files are regenerated (never hand-edit generated files).
- How long evidence files are kept.
