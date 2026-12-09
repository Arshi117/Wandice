# WD-06 · Doc drafts previewed before entering the repo

- Date: 2026-12-08
- Status: done

## What was done

- The owner set a new flow: owner-facing Chinese docs (intent, product, plans, research and so on) are first written as a draft when created or changed, opened in the Claude Code file pane on the right for the owner; the owner comments in chat, and only after approval is it written into `docs/` and committed. (Since WD-14 the flow covers owner-facing docs in any language.)
- Not covered by this flow: progress records, `current-status.md`, the task register (maintained by a script), English rule files (AGENTS.md, `docs/agents/`, folder READMEs), code, and weekly reports (still drafted as Claude online docs).
- The rule is in the Draft review section of [document-governance.md](../agents/document-governance.md); AGENTS.md Always apply gained a line pointing to it.
- Stated: approving writing a file does not confirm the R items in it; R items still need "确认 R-xx 到 R-yy" (confirm R-xx to R-yy).
- Drafts live in the session scratchpad and may be cleared by a reboot; an unapproved draft is never written into `docs/` just to keep it, and the progress record says so under "still open".

## Problems met

None

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (110 references, 16 files).
- Not tested: the new flow hasn't been used on a real task yet.

## Still open

- First real use comes with the next Chinese doc (for example intent doc v2), to see whether the file pane preview works well.

## Next step

Continue reviewing [intent doc v1](../intent/2026-12-07-intent-v1.md) and confirm or change the R items; intent doc v2 will be previewed to the owner under the new flow.
