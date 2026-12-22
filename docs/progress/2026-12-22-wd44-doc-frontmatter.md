---
type: progress
status: done
date: 2026-12-22
task: WD-44
scope: Adopt the init-project skill's frontmatter standard for decision documents and progress records, and enforce it in the doc check
topics: [docs, frontmatter, checks]
---

# WD-44 · Doc frontmatter standard

Owner sign-off: "完成" (2026-12-22).

## What was done

- [document-governance.md](../agents/document-governance.md): new "Frontmatter" section, copied from the init-project skill's standard (keys, the type and status table, the quoted pointer line for partial changes, the progress record heading), adjusted to this repo: `docs/design/` uses type `product-spec`, progress records may be `parked` as in the task index, there is no `docs/decisions/` folder, and documents written before WD-44 are in the check's baseline. The Experiments row now puts each conclusion in its own file under docs/architecture/prototype/ (D-11). "To fill in" lost the metadata item and keeps only archiving.
- [planning.md](../agents/planning.md): a progress record starts with that frontmatter and heading (linked, not repeated); sign-off also sets its frontmatter `status`; records before WD-44 have none.
- [validation.md](../agents/validation.md): one line for the new check.
- `scripts/verify_ai_document_authority.py`: check 8 (the skill's check 7: `FRONTMATTER_*` constants, `parse_frontmatter`, `task_ids`, `frontmatter_failures`) and the skill's `FENCE` change, so references inside fenced code blocks are ignored. Folders mapped: intent, product, architecture, architecture/prototype, design, progress. `FRONTMATTER_BASELINE` lists the 49 documents that fail today: progress 43, intent 2, design 2, product 1, architecture 1. No existing document was edited.
- Owner choices, 2026-12-22 (answers to four questions, because the repo's existing "Status:" lines and rules differed from the standard):
  - status words: the standard's ("照标准"): product `approved`, architecture `accepted`, drafts `proposed`; older docs keep "confirmed" and "draft" in their text;
  - experiment conclusions: a file of their own ("另写结论文件"), recorded on `main` as D-11 and applied here;
  - design documents: frontmatter required for new ones ("也要求标签"), type `product-spec`;
  - partial changes to an accepted document: the standard's quoted pointer line instead of editing it in place ("照标准").
- [Current status](current-status.md): WD-44 under Waiting on you, and WD-43, which was already missing there on `main`.

## Problems met

- Problem: the repo's existing headers ("- Status: **confirmed**" in product and architecture, "draft" in design) and its experiment rule (WD-34) differed from the standard, and design docs fit no type in its table.
  - Status: solved
  - How it was solved: stopped and asked the owner before claiming the task; the answers are above.
  - Ask the instructor: no
- Problem: the check already failed on `main` because WD-43 is in progress but not under Waiting on you.
  - Status: solved
  - How it was solved: added a one-line WD-43 item to current status in this branch; WD-43's own branch has a longer line, so merging the two will need that line resolved.
  - Ask the instructor: no
- Problem: there is no `scripts/check.py` here, unlike the skill's template.
  - Status: solved
  - How it was solved: used the repo's check command, `python3 scripts/verify_ai_document_authority.py`, as validation.md says; the new check is number 8 because 7 was taken.
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: ok after the change, this record included (it carries frontmatter and passes check 8).
- Negative test: a throwaway file in docs/product/ without frontmatter, and one with a wrong type, status, date and task, each failed check 8 with the expected messages; both files were removed afterwards.
- Not run: no app code, so no build or tests.

## Still open

- Whether to backfill frontmatter into the 49 baseline documents; the baseline may only shrink.

## Next step

- The owner decides whether to backfill frontmatter into the baseline documents (a new task).
