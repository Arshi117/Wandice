# WD-15 · Slim intent v2

- Date: 2026-12-09
- Status: done; R-12 awaits the owner's reconfirmation (on branch `claude/wd-15-intent-slim`, not merged into `main`, not pushed)

## What was done

- Background: the owner compared our intent doc with another project's (ftop) and agreed with two points: move process information out of the intent doc, and move over-detailed acceptance into the product doc.
- Changed [intent doc v2](../intent/2026-12-08-intent-v2.md) in place (134 → 110 lines):
  - The header went from 5 lines to 2: what is confirmed, what is proposed, and where the history is (progress records of WD-07, WD-08, WD-10, WD-15). The online draft link moved into the note under the R table; the "translated into English" line was dropped (it is in WD-14's record).
  - Removed section 8 (change log) and section 9 (confirmation log). Nothing is lost: the owner's confirmation words are verbatim in [WD-07](2026-12-08-wd07-intent-v2.md) and [WD-10](2026-12-08-wd10-r10-reconfirm.md), the changes in their progress records and git history. For this record, the removed confirmation words were "确定 R01 到 R22" (confirm R01 to R22, 2026-12-08) and "确认 R-10，可以写入" (confirm R-10, write it, 2026-12-08).
  - R-12: dropped "after launch, only an anonymous count of 'visited' marks is collected" from the requirement; acceptance now says "any statistics hold no user identity". The dropped detail became Q-24 (product doc), keeping the owner's earlier answer. This is a substantive change, so R-12 is back to proposed.
  - Removed repeated confirmation notes at the start of sections 4 and 7.
- Draft flow: the draft was put in the session scratchpad and written only after the owner said "Approved, write it". Approving the file does not confirm R-12.
- Updated [project profile](../agents/project-profile.md) (R-12 status; Q-24; it cited the removed section 9) and [current status](current-status.md).
- Before the task, with the owner's approval ("旧的 worktree 还有 branch 都删除", delete the old worktree and branch): removed the leftover worktree `.claude/worktrees/sharp-lamport-fe328e` and local branch `claude/sharp-lamport-fe328e`. Both were clean and their commits already had equivalents on `main` (`git cherry` showed all `-`; the IDs differed only because of the 2026-12-08 history rewrite).

## Problems met

- Problem: the file pane could not open the draft because this session was not in any window.
  - Status: solved
  - How it was solved: gave the draft's full path in chat and listed each change.
  - Ask the instructor: no

## Evidence / checks

- Owner's words: "Approved, write it" (write the draft).
- The written file is byte-identical to the reviewed draft (copied from the scratchpad).
- `python3 scripts/verify_ai_document_authority.py`: passed (80 references in 10 files).

## Still open

- R-12 needs "确认 R-12" (confirm R-12); then set the intent header back to all confirmed.
- R-08's acceptance includes a UI detail ("a 'mark as visited' hint appears on the image") that Q-11 already covers; the owner has not decided whether to move it.
- The clarify-intent skill's template (`references/intent-doc.md`, sections 11 and 12) still asks for a change log and confirmation record in the intent doc; either add a repo rule in `docs/agents/document-governance.md` that overrides it, or change the user-level skill. Not decided.
- The remote branch `origin/claude/sharp-lamport-fe328e` still exists; deleting it is a push and needs the owner's approval.
- WD-15 is not merged into `main` and not pushed.

## Next step

Owner confirms R-12; then merge WD-15 into `main` after the owner approves, and go on to step 3, the product doc.
