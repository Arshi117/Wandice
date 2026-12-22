---
type: progress
status: done
date: 2026-12-22
task: WD-45
scope: Record that documents written before WD-44 are not backfilled with frontmatter
topics: [docs, frontmatter]
---

# WD-45 · No frontmatter backfill for finished docs

Owner sign-off: "完成" (2026-12-22).

## What was done

- Owner decision D-12, recorded on `main` the same day: the 49 documents written before WD-44 get no frontmatter ("不补，已经标记为完成的文档我们就不要动了", 2026-12-22).
- [document-governance.md](../agents/document-governance.md), Frontmatter: the baseline documents are not backfilled and the list never grows; this replaces "backfill one only on the owner's word". D-12 set to `applied` in the [decision log](../plans/decision-log.md).
- [Current status](current-status.md): the backfill question is gone from Waiting on you. The WD-44 record still names it under Still open; it stays unedited, as D-12 says.

## Problems met

None

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: ok.
- Not run: no app code, so no build or tests.

## Still open

- None.

## Next step

- None for this task.
