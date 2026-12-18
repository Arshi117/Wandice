# WD-39 · Skills from the instructor's refactor

- Date: 2026-12-18
- Status: done.
- Owner sign-off: "把这些任务标记成完成，合并到main，并且删除分支"; "WD-38 和 WD-39 都完成" (2026-12-18, WD-40 session).

## What was done

- At the owner's request, read the instructor's public repo `uac-maintenance-tray` (github.com/Nongfsq/uac-maintenance-tray): all 9 commits, the decision record, AGENTS.md, the security model, the experience spec, the Rust code and the tests. Explained his engineering approach to the owner in chat: invariants define the system and change before the code; reconcile instead of schedule; a pure core with a recording fake; trust boundaries as the axioms decisions derive from; keep guarantees and delete mechanisms ("deleted, not ported"); rules enforced by types, tests and release guards; derived docs; process weight that follows risk.
- Compared it with the owner's eight user-level skills and with Wandice's state, then drafted skill changes in the session scratchpad, to be installed in `~/.claude/skills/` only after the owner approves (as in WD-09 and WD-33):
  - New skill `build-core`: invariants before code with their enforcement ladder, pure core and thin shell, seams with recording fakes for dangerous, paid or private side effects, crash-safe write order, failures that can be found and undone, tests as the spec, and a renovation path for refactors (guarantee inventory, deleted-not-ported and not-copied lists, decision record before code).
  - `agents-md`: product invariants as their own section, a rule a machine can check becomes that check with a pointer, and a process-weight step.
  - `system-architecture`: trust boundaries first, a reference project with a "not copied" list, Guarantee and an accepted-cost Consequences in every decision, an optional one-file-per-decision layout, and Invariants and Seams in the blueprint and its check; the hand-off names build-core.
  - `init-project` template `document-governance.md`: documents marked canonical, historical or generated; a fact kept twice is derived or checked; process weight follows risk.
- 2026-12-18, the owner approved installing them ("可以，装上"): copied to `~/.claude/skills/` (new `build-core`; changed `agents-md`, `system-architecture`, `init-project`). The previous versions of the three changed skills are backed up in `~/.claude/skill-backups/wd39-2026-12-18/`, outside the skills folder so they are not loaded twice. The app lists the new and changed skills.

## Problems met

- Problem: the instructor's `docs/agents/project-profile.md` names `docs/renovation/`, `docs/performance/` and `docs/quality.md`, which do not exist in his repo; his link test misses them because it checks only `](...)` links.
  - Status: open
  - How it was solved: not ours to fix. It suggests he has renovation, performance and quality skills the owner's set lacks.
  - Ask the instructor: yes (what those three documents and their skills hold)

## Evidence / checks

- Installed files compared byte for byte with the drafts: all 14 match.
- `python3 scripts/verify_ai_document_authority.py`: passed.
- Not checked: whether the new skill triggers on the phrases in its MAINTAINING.md (no trigger test was run).

## Still open

- `docs/progress/current-status.md` still lists Amap in the stack; flagged to the owner, left to WD-38 (architecture v2).

## Next step

- The owner's sign-off on WD-39. After it, use build-core for Wandice's first module, starting with its product invariants for the owner to confirm.
