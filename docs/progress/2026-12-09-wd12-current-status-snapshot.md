# WD-12 · Current status as a short snapshot

- Date: 2026-12-09
- Status: done

## What was done

- The owner asked: current status gains two lines per task, so won't it blow up by WD-111? The fix the owner approved: current status records only the present, not history.
- [Current status](current-status.md) went from 42 to 22 non-blank lines, with 4 fixed sections: where we are, waiting on you, next steps (at most 3), recent progress records (at most 5; the full list is in the task register). The removed content (notes on WD-00…WD-06) is in each task's progress record, and the rules are in AGENTS.md and `docs/agents/`.
- The rules went into a new "Current status" section of [planning.md](../agents/planning.md): at the end of a task, rewrite the affected lines instead of appending; remove items that are done and don't shape the next step.
- `scripts/verify_ai_document_authority.py` gained checks: the names and order of the 4 sections, at most 30 non-blank lines, at most 3 next steps, at most 5 recent progress records, and that relative links in the file exist.
- Updated what references it: [validation.md](../agents/validation.md) (the check description and when to run it), project-map.md (removed in WD-14), and [weekly-report.md](../agents/weekly-report.md) (the weekly report draft link now goes under "waiting on you").
- The task register is unchanged: one row per task is already the complete list.

## Problems met

- Problem: the check script crashed when printing errors containing Chinese on the local Windows console (cp1252 encoding).
  - Status: solved
  - How it was solved: the script switches its output to UTF-8 before printing; tested with a deliberately broken current status, and the Chinese errors printed correctly.
  - Ask the instructor: no
- Problem: other sessions were in the shared folder at the same time (one was waiting for the owner to unlock the notes site; another had finished WD-11 and merged it into `main`).
  - Status: solved
  - How it was solved: before switching branches, checked `git status` and the other sessions: the working tree was clean and that session was only reading web pages, not changing files, so WD-12 was claimed on `main`.
  - Ask the instructor: no
- Problem: WD-10 (R-10 reconfirmed) wasn't merged yet, and the current status on `main` still said "the owner must reconfirm R-10".
  - Status: solved
  - How it was solved: the new current status drops that line and instead says under "waiting on you" that WD-10 was reconfirmed and awaits merging. When WD-10 merges, current status will conflict; this version wins.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed.
- Negative check: a deliberately broken current status in a temporary folder (54 lines, 5 next steps, 8 recent progress records, a renamed section) was reported item by item.
- Not tested: consoles other than cp1252.

## Still open

- WD-10 was merged into `main` (locally, 1384a99) after the owner said "WD-10确认，合并进 main" (WD-10 confirmed, merge into main), and `main` was then merged into this branch; this branch's short snapshot is authoritative for current status.
- WD-12 is not yet merged into `main`; the merged `main` is not pushed.

## Next step

With the owner's approval, merge WD-12 into `main`; then step 3, the product doc (the first real use of the clarify-intent skill).
