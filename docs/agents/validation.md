# Validation

Which checks exist, how to run them, and what each one proves. AGENTS.md links here from the rule on repairing broken checks.

## Checks

Each check is listed as: name, command, what it proves, when to run it.

### document-authority

- Command: `python3 scripts/verify_ai_document_authority.py` (exit 0 = pass)
- Proves: every file path that AGENTS.md and `docs/agents/*.md` point to exists; `CLAUDE.md` only imports AGENTS.md; every `docs/agents/*.md` file is referenced from AGENTS.md; `docs/progress/current-status.md` stays a short snapshot (sections in order, line and item limits, links exist; rules in [planning.md](planning.md), Current status). Static discovery evidence only: it does not prove that a host loads these files.
- Run: after creating, moving, renaming or deleting a doc, after editing AGENTS.md or `docs/agents/`, and after updating `docs/progress/current-status.md`.

There is no app code, so there is no build, test or lint check yet.
(source: repo tree, 2026-12-07)
