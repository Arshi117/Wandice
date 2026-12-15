# WD-34 · Keep experiment code out of git

- Date: 2026-12-15
- Status: done.
- Owner sign-off: "WD-34 完成" (2026-12-15).

## What was done

- Background: the course's prototype rule keeps experiment code in an ignored folder and commits only the conclusion; Wandice had committed the WD-26 Amap test app. Asked which wins, the owner chose the course: "听讲师的" (2026-12-15, in WD-33), then approved removing it in a new task: "可以，开新任务".
- The 10 files of the WD-26 test app (`amap-test-app`) were removed from git's index with `git rm -r --cached`; history keeps them and was not rewritten.
- `.gitignore` now ignores the prototypes folder.
- [document-governance.md](../agents/document-governance.md) has a row for experiments: code in a subfolder of the ignored prototypes folder, the conclusion in the progress record of the task that ran it, linked from the decision it served.
- [project-profile.md](../agents/project-profile.md): the two lines about the test app no longer point at a tracked path.
- The WD-26 conclusion stays where it was, in [the WD-26 record](2026-12-11-wd26-amap-test-app.md); older records keep their paths as dated receipts.

## Problems met

- Problem: merging this branch into `main` deletes the 10 files from the main checkout's disk, because git removes files a merge stops tracking, even when they become ignored.
  - Status: solved.
  - How it was solved: right after the merge, in the main checkout, run `git restore --source=ORIG_HEAD --worktree -- prototypes`. It writes the files back from the commit before the merge without staging them, and git then ignores them. Tried in a scratch clone: 0 files after the change, 10 after the restore, `git status` clean, the folder ignored. Files git never tracked there (the Amap key in `local.properties`, build output) are not touched by the merge.
  - Ask the instructor: no.
- Problem: the WD-32 branch (in progress, unmerged) tracks 5 files in the `multi-source` subfolder; merging it after this task would put experiment code back in git.
  - Status: open.
  - How it was solved: not changed here, because WD-32 is another session's work; it needs the same `git rm -r --cached` before it merges.
  - Ask the instructor: no.

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (105 references in 11 files).
- `git check-ignore` confirms the test app files are ignored; `git status` shows the 10 removals and no untracked prototype files.
- Restore step tried in a scratch clone (above). Not yet run in the main checkout: that happens at merge.

## Still open

- WD-32 must untrack its experiment code before it merges.
- The removed files stay in the pushed history; clearing them would need a history rewrite, which was not asked for.

## Next step

Owner sign-off; then merge into `main`, run the restore step in the main checkout, and push `main`.
