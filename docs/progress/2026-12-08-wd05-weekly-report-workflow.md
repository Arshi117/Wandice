# WD-05 · Weekly report workflow

- Date: 2026-12-08
- Status: workflow set up; the first weekly report draft (12-07 to 12-11) awaits the owner's edits

## What was done

- Read the course notes (Agent engineering notes: prep course, Year 1 lessons 2–4, Year 2 lesson 1; Year 2 lessons 2–4 not yet published). The notes have no weekly report template; the relevant requirements are: minimal, with pictures; ask AI first and write so a layperson can follow; never send keys or private data; write progress into files; let evidence speak.
- The owner set the workflow: in a new session, mentioning "周报" (weekly report) makes the AI read the guide → draft from progress records → the owner edits → after finalising, render a PDF that the owner hands to the instructor. Defaults: a week runs Saturday to Friday; weekly reports take no WD ID; the PDF is committed to git.
- Wrote the weekly report guide (for agents): [docs/agents/weekly-report.md](../agents/weekly-report.md). Four sections: what was done this week (brief) / problems met (status, how it was solved, whether there is a better way) / next steps / questions for the instructor.
- AGENTS.md: added the route "weekly report mentioned → read the weekly report guide"; progress records gained "problems met"; stated that weekly reports are not WD tasks.
- The fixed sections of progress records went into [planning.md](../agents/planning.md) (Progress records), with a new "problems met" section that the weekly report reads.
- New script [scripts/weekly_report_pdf.py](../../scripts/weekly_report_png.py) (renamed `weekly_report_png.py` in WD-19): turns the weekly report Markdown into an A4 PDF by printing headless with the local Edge; nothing to install.
- Weekly reports live in the existing `docs/research/weekly-report/` (the earlier 12-06 report is there), named `YYYY-MM-DD-weekly-report.md`, where the date is the last day covered. The originally proposed `docs/reports/weekly/2026-W50/` was not used; the repo's existing location wins.
- Also updated: the doc types table in [document-governance.md](../agents/document-governance.md), project-map.md, [project-profile.md](../agents/project-profile.md) and script-performance.md (which had missed the check script; fixed at the same time). project-map.md and script-performance.md were later removed (WD-14, WD-13).
- Drafted the first weekly report. The owner then asked that drafts not be md files (md can't be edited in the browser): edit in the browser first, and only save as md and render the PDF after finalising. The owner chose a Claude online doc (Claude Docs) for drafts: [online draft](https://claude.ai/artifact/E2E6rz7AFg2XumQnLsEN3L), and the weekly report guide was changed to this flow. The md draft and preview PDF written into the repo earlier were not committed.

## Problems met

- Problem: the course notes site needs a password, and the page I opened in ego-browser stayed locked.
  - Status: solved
  - How it was solved: the owner had unlocked it in the Claude desktop app's built-in browser, so I read it there instead.
  - Ask the instructor: no
- Problem: progress records had no "problems met, how they were solved", so the weekly report's second section had no data source.
  - Status: solved
  - How it was solved: progress records gained a "problems met" section; old records are not backfilled from memory, and the first weekly report left a "for you to fill in" placeholder.
  - Ask the instructor: no
- Problem: the repo already had a weekly report (`docs/research/weekly-report/`), conflicting with the new folder in the proposal.
  - Status: solved
  - How it was solved: kept the existing folder and naming.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (94 references, 16 files).
- PDF script: rendered a PDF from the first report draft (2 pages, A4) and read it; headings, lists, bold, block quotes and numbered lists were fine, and the Chinese was not garbled.
- The Markdown conversion was also tested on samples with nested lists, tables and inline-code escaping; fixed two issues (switching list types, block quotes showing as `>`).
- Not tested: browser paths on a Mac, inserting images.

## Still open

- The first weekly report awaits the owner's edits: add Thursday's and Friday's progress, add this week's other problems, confirm or change the "(AI suggestion)" content, add their own questions for the instructor.
- The HTML and PNG of the old 12-06 report weren't made by this script and stay as they are.
- After about two weeks of use, consider turning this flow into an automatically triggered Skill.

## Next step

The owner edits the [online draft](https://claude.ai/artifact/E2E6rz7AFg2XumQnLsEN3L) in the browser; after they say "定稿" (finalise), the AI saves it as md, renders the PDF and commits.
