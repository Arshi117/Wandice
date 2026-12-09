# WD-14 · All docs in English; drop project-map

- Date: 2026-12-09
- Status: done (on branch `claude/wd-14-english-docs`, which also holds WD-13; not merged into `main`, not pushed)

## What was done

- Owner decisions (2026-12-09): all docs in English, with no language rule in AGENTS.md or the repo beyond the owner's global CLAUDE.md; translate every existing Chinese doc, history included; weekly reports to the instructor stay in Chinese; delete project-map.md and let one place own "where documents go".
- Rules:
  - [AGENTS.md](../../AGENTS.md): removed the "owner-facing docs in Simplified Chinese" and "code … in English" lines; the draft-review line now covers owner-facing docs in any language; the R confirmation phrase is given in English with the Chinese alongside; the "continuing work" route now points to current status, the task index and progress records instead of project-map; the folder rule points to the types table in document-governance.md.
  - [document-governance.md](../agents/document-governance.md): the Language section is gone; the types table is stated as the one owner of document locations; a one-line note says language follows the global CLAUDE.md, with weekly reports as the exception.
  - [planning.md](../agents/planning.md): current-status and progress-record section names are now English (Where we are / Waiting on you / Next steps / Recent progress records; What was done / Problems met / Evidence / checks / Still open / Next step).
  - [weekly-report.md](../agents/weekly-report.md): points at the English section names and says the report itself stays Chinese.
  - [project-profile.md](../agents/project-profile.md), asset-management.md, design-research-workflow.md: Chinese section references replaced with the English ones.
  - Deleted `docs/agents/project-map.md`.
- Scripts: `scripts/verify_ai_document_authority.py` checks the English current-status section names; `scripts/task_id.py` writes `in progress` as the new-row status.
- [project-profile.md](../agents/project-profile.md) rewritten after the instructor's [ftop profile](https://github.com/Nongfsq/ftop/blob/main/docs/agents/project-profile.md), owner-approved draft ("照草稿改", go with the draft): one fact per line with its source; sections Identity, Stack, Commands, Conventions, Delivery, Skill applicability, Boundaries, Unknowns. Dropped the product summary (a pointer to intent v2 instead), the task-register and rules location lines (document-governance owns locations) and the validation cities (in R-10). No Locations section, unlike ftop, so document-governance stays the one owner. AGENTS.md line 3 now describes the profile as environment, commands, conventions and unknowns.
- Translated: market research, intent v1 and v2, DESIGN.md, surface-contracts.md, the folder READMEs, the task index, current status, and all 14 earlier progress records. Each translated intent doc says so in its header and change log; meaning unchanged.

## Problems met

- Problem: merging the WD-13 branch into this branch conflicted in the task index (WD-13's status row).
  - Status: solved
  - How it was solved: resolved by hand while translating the index, keeping WD-13 as done and WD-14 as in progress.
  - Ask the instructor: no
- Problem: the doc check treated `~/.claude/CLAUDE.md` in backticks as a repo path and reported it as broken.
  - Status: solved
  - How it was solved: wrote it as plain text.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (see the commit).
- A script counted Chinese characters in every tracked text file. What remains is intentional: the owner's verbatim words in confirmation logs and quotes (each with an English gloss), trigger phrases such as 周报, 定稿 and 确认 R-xx 到 R-yy, the weekly report and its HTML, and the promo HTML, whose on-screen copy is the Chinese app UI (D-03).
- Not checked: the PNG promo images and the published claude.ai pages (online intent doc, weekly report draft) were not changed.

## Still open

- The user-level clarify-intent skill (outside the repo) still mentions Chinese source labels for Chinese docs; it follows repo rules first, so no change was needed.
- WD-13 and WD-14 are not merged into `main` and not pushed.

## Next step

Merge into `main` once the owner approves; then step 3, the product doc.
