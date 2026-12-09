# WD-18 · Weekly report PNG pages after finalising

- Date: 2026-12-09
- Status: in progress

## What was done

- Background: after the 2026-12-09 report was finalised, the owner asked for PNGs as well, then for one PNG per PDF page because a single long image is uncomfortable to read, and then for the weekly report rules to say so ("在我们定稿之后生成相应的 PNG；如果 PNG 太长，就分好几张 PNG 生成").
- [weekly_report_pdf.py](../../scripts/weekly_report_pdf.py) has a new `--png` option: besides the PDF it writes `<stem>-p1.png`, `-p2.png`, … next to it, each an A4-shaped page (1588x2246, scale 2) with the PDF's styles and margins. The page splits itself in the browser: a heading stays with the block after it, and a list too long for one page is split by item with its numbering kept. Still no Python packages needed, only Edge or Chrome.
- [weekly-report.md](../agents/weekly-report.md): the final files are now the PDF and the PNG pages, rendered together with `--png`; 定稿 checks both, edits after 定稿 re-render both, and the PNG pages and the report's pictures are registered. [project-profile.md](../agents/project-profile.md) shows the new command; [asset-management.md](../agents/asset-management.md) says how the existing 2026-12-09 pages were made and how to regenerate them.

## Problems met

- Problem: no tool on this machine turns PDF pages into images (no pdftoppm, PyMuPDF or ImageMagick).
  - Status: solved
  - How it was solved: the PNG pages are not cut from the PDF; the same HTML is split into A4 pages in the browser and each page is screenshotted, so nothing new had to be installed.
  - Ask the instructor: no
- Problem: the first version split pages earlier than the PDF did (two captions moved to the next page), because it added up every block's margins although neighbouring margins overlap.
  - Status: solved
  - How it was solved: each block's height is now measured as the distance to the next block, so overlapping margins count once.
  - Ask the instructor: no

## Evidence / checks

- This week's report rendered from a scratch copy with `--png`: three pages, byte-identical to the hand-split pages already committed, which match the PDF's three pages; read all three, nothing cut off.
- A test report with a 70-item numbered list and a closing section: three pages, the list split across pages with numbering 1–70 continuous, nothing cut off.
- `python3 scripts/verify_ai_document_authority.py`: passed.

## Still open

- Page breaks in the PNGs come from the script's own packing, not from the PDF; for unusual content they may differ slightly from the PDF.

## Next step

The owner checks the rule and says whether to keep changing or that WD-18 is done.
