# WD-41 · Fix doc drift: R-25 map, profile and status

- Date: 2026-12-18
- Status: in progress.

## What was done

- At the owner's request ("我们当前进度如何，文档是否发生偏移？", then "Open a task to fix it"), compared the status docs with git and the canonical documents. The document-authority check passed, but five lines had drifted.
- Fixed directly (agent-facing docs and current status, outside draft review):
  - [Project profile](../agents/project-profile.md), Identity: "R-01…R-22 confirmed" → R-01…R-25 (R-23, R-24 added in WD-21/WD-22, R-25 in WD-37). Drift between the profile and the repo, fixed as document-governance rule 3 says.
  - Project profile, Skill applicability: listed only clarify-intent; now the user-level skill chain including build-core (WD-39).
  - [Current status](current-status.md): the skill list gained build-core; "the WD-32 branch must untrack its own before it merges" removed (WD-32 is merged and git tracks no prototype code); the stage line now ends at architecture v2, matching Next steps.
- Drafted, waiting for the owner: [intent v2](../intent/2026-12-08-intent-v2.md) R-25 still says "the map page shows a Google map" and "restores the free source and its map", which D-08 ("两种来源都不要地图") overrules. The draft drops both map clauses, says neither source shows a map, cites D-08 in the source column and notes the change in the header. It is in the session scratchpad as `2026-12-08-intent-v2.md`; it needs draft approval and "确认 R-25".

## Problems met

- Problem: the document-authority check did not catch R-25 contradicting D-08.
  - Status: open
  - How it was solved: found by reading. D-08's Changes column lists P-07, P-08, P-09, P-11, A-08 and A-09 but not R-25, so `decision_log.py` put no marker on R-25 and the check had nothing to compare. The check can only hold the items a decision names; it cannot see an item the decision missed. The R-25 rewrite fixes this case.
  - Ask the instructor: no

## Evidence / checks

- `git branch --no-merged main`: none; `git worktree list`: only the main checkout before this task; `origin/main...main`: 0 0 (before the claim).
- `git ls-files | grep -i prototype`: only the WD-34 record, so no prototype code is tracked.
- `python3 scripts/verify_ai_document_authority.py`: passed (119 references in 11 files) after the edits; the first run failed until WD-41 was listed under Waiting on you.

## Still open

- The R-25 draft in the session scratchpad: waiting for draft approval and "确认 R-25". A reboot can clear the scratchpad; if it is lost, redo it from this record.
- The local, untracked `.claude/launch.json` in the main checkout still points at the removed WD-36 worktree; harmless, left alone.

## Next step

- On the owner's approval and confirmation, write R-25 into intent v2, run the check and commit; then ask whether WD-41 is done.
