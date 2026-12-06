# WD-01 · Project home (project-init)

- Date: 2026-12-06
- Status: done, committed locally; no remote, nothing pushed

## Done

- `git init` in `A:\Frank\AI\travel-app`, branch `main`.
- Created `docs/` folders `intent`, `product`, `architecture`, `plans`, `evidence`, `progress`, `research`, each with a one-line `README.md`.
- Moved step-0 material from `research/` to `docs/research/` (file names and the `weekly-report/` and `promo/` subfolders unchanged); removed the empty `research/`.
  - Check: neither HTML file references any external or relative resource (no src, href, url(), link, script or img), so the move cannot break rendering.
- Wrote root `AGENTS.md` (durable rules and pointers) and `CLAUDE.md` (one line, `@AGENTS.md`).
- Wrote `docs/agents/project-profile.md`: every fact has a source; unknowns listed.
- Wrote `.gitignore`: OS junk, caches, `.env`, large local generated files.
- Added the WD-00 progress record.
- Follow-up (owner's call, 2026-12-06): docs are written in English per the global rules; dropped the project rule that made owner-facing docs Chinese, and rewrote both progress records in English.
- Follow-up (owner's call, 2026-12-06): renamed the repo folder `A:\Frank\AI\travel-app` to `A:\Frank\AI\Wandice`; the owner did the rename by hand because the WD-01 session held the folder open.

## Deliberately not done

- No tech stack or architecture chosen (architecture step).
- No remote, no push.
- Step-0 research files in `docs/research/` stay in Chinese, as written.

## Open

- No validation command yet, because there is no code.
- Step-0 open items: see the [WD-00 record](2026-12-06-wd00-market-research.md).

## Next

WD-02: write the v1 intent doc in `docs/intent/` via Clarify Intent, ideally in a fresh session that starts from AGENTS.md and this folder. Requirement items get IDs R-01…; they are confirmed only when the owner says "确认 R-xx 到 R-yy".
