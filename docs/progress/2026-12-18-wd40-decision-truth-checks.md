# WD-40 · Decisions on main the same day, and truth checks

- Date: 2026-12-18
- Status: done.
- Owner sign-off: "之后WD-40完成" (2026-12-18).

## What was done

- The owner asked why the docs drifted from the product, then chose to change the process and the checks ("改流程和检查", 2026-12-18).
- Cause found (the facts behind the change):
  - The owner dropped Amap on 2026-12-11 ("不能用高德") and Tencent on 2026-12-12. WD-31 recorded both on its branch (commits `47276fd`, `7eb40e9`), but WD-31 is not done, so `main` never got them: 19 files on `main` still named Amap, including the privacy policy, the in-app notice and the user agreement.
  - The owner dropped the map on 2026-12-17; WD-38 recorded it on its branch only, and P-07…P-09 and P-11 stayed confirmed on `main`.
  - WD-37 rewrote current status on 2026-12-17 from a branch without WD-31's record and wrote Amap back into the stack. Current status said "Waiting on you: Nothing" while five tasks were in progress, against planning.md's own rule.
  - The document-authority check tested links, sizes and section order, not whether the docs still say what the owner decided.
- New: the [decision log](../plans/decision-log.md) and `scripts/decision_log.py add`. An owner decision that changes or rules out something on `main` goes to `main` the same day: the script appends D-NN, marks each changed item "⚠ Changed by D-NN" in the newest canonical doc, adds a banner to every checked doc that names a ruled-out term, and commits only those files. It refuses off `main` and when one of those files has uncommitted changes.
- New checks in `scripts/verify_ai_document_authority.py`: decision rows parse; items changed by an open decision carry their marker; no checked doc names a ruled-out term unflagged; every task in progress appears under Waiting on you; index statuses are in progress, parked or done.
- `scripts/task_id.py`: at most 3 tasks in progress (`MAX_OPEN`); claim and resume refuse beyond it unless `--over-limit` carries the owner's words; new `park` and `resume` commands, which commit only the index on `main`.
- Rules: planning.md (Owner decisions section, parked status and the limit, Waiting on you lists every task in progress, merge `main` before rewriting current status), document-governance.md (decision log row, open decision wins, not under draft review), validation.md (the new checks), AGENTS.md (one red line, decision-log route), project profile (new commands).
- Backfilled from repo records only: D-06 Amap (WD-31 record), D-07 Tencent (WD-31 record), D-08 no map (WD-38 record). The script marked A-03, A-08, A-09, P-07, P-08, P-09 and P-11 and put banners on architecture v1, intent v2, surface contracts and the three legal texts. The project profile and current status were rewritten instead of bannered.

## Problems met

- Problem: the first backfill put markers on the wrong lines: target lines were found before earlier inserts in the same file moved them.
  - Status: solved
  - How it was solved: the script finds each item's line again just before writing; the backfill was reset and re-run, and the check confirmed every marker.
  - Ask the instructor: no
- Problem: an item's own marker counted as a file banner, so other Amap lines in architecture v1 went unflagged.
  - Status: solved
  - How it was solved: banners carry the phrase "Lines here that name"; only those cover a whole file.
  - Ask the instructor: no
- Problem: Baidu and Flickr were also ruled out, but no repo record holds the owner's words for them.
  - Status: open
  - How it was solved: not logged; the owner can confirm them and they get their own D entries.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passes on this branch.
- Negative test: removing the P-07…P-11 markers, adding an unflagged "Amap" line to themes.md and dropping WD-35 from Waiting on you made the check fail with six messages; restoring the files made it pass.
- `task_id.py` in a throwaway repo: claim refused at 7 open tasks; park WD-31 worked and committed only the index; parking a done task and resuming over the limit were refused; `--over-limit` claimed and recorded the owner's words.
- `decision_log.py add` on `main` in a throwaway repo: committed only the log and the two marked docs, left an untracked file alone, and the check stayed green; with an uncommitted change in the product doc it refused.
- Not checked: running both scripts in the real main checkout (that happens at the first real decision after this merges).

## Still open

- Seven tasks are in progress, above the new limit of 3: the next claim needs the owner to finish or park some (WD-30, WD-31, WD-32 and WD-35 have had no work since 2026-12-15).
- The canonical rewrites stay with WD-38 (architecture v2) and the product, intent and legal drafts it lists; each sets its D entries to `applied`.

## Next step

- The owner's sign-off on WD-40; then which tasks to park or close.
