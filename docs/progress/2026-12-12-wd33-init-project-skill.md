# WD-33 · init-project skill

- Date: 2026-12-12
- Status: in progress (draft shown to the owner; not installed)

## What was done

- The owner asked whether WD-01 (project init) could become a skill, and set its opening: ask the project name and wait, then offer task-ID prefixes to choose from, and fix the prefix once chosen.
- Drafted a user-level skill `init-project` in the session scratchpad, to be installed in `~/.claude/skills/init-project/` (not in the repo, like clarify-intent in WD-09) only after the owner approves:
  - `SKILL.md`: preconditions (no AGENTS.md yet, no nested repo, Python found, git identity set), a 6-step flow (name → prefix choice → render → git init, check, first commit → list existing files → report and ask whether the init task is done), rules and done criteria.
  - `references/prefix.md`: what a valid prefix is (2–4 uppercase letters, not a common abbreviation, not used by a sibling project), how candidates are built from the name (also from pinyin), examples.
  - `scripts/init_project.py`: `used-prefixes` (reads sibling projects' task indexes), `check-prefix`, and `render`, which fills the templates and refuses to overwrite any file.
  - `templates/`: AGENTS.md, CLAUDE.md, `.gitignore`, project profile, planning, validation and document governance, task index, current status, the init progress record, one README per docs folder, and the two scripts.
  - `MAINTAINING.md`: which Wandice lessons are built in (WD-01, 06, 12, 13, 14, 16, 29), what was left out as Wandice-specific, what belongs in the scaffold, the test, and the manual-only trigger.
- Owner decisions on the draft (2026-12-12): no question asking what the project is ("这个跳过，我们只是init scaffold"): that belongs to the first intent doc, so the skill asks only the name and the prefix; no weekly report in the templates ("周报不加"); manual trigger only, once at the start of a project, and the scaffold holds only what most projects have at the start, leaving out project-specific files such as weekly reports ("这个手动触发，只用于最开始的init-project，适用于大多数项目，一般项目一开始有的，我们就写入，一些特定文件，比如周报，或者一些别的，就不写"). SKILL.md sets `disable-model-invocation: true`; MAINTAINING.md records both rules.
- The templates are Wandice's current agent docs with Wandice facts removed. Left out: DESIGN.md, asset management, weekly reports and "Ask the instructor", the private companion repo, Android and map-service facts.
- Script changes in the templates only (Wandice's own scripts are unchanged): `task_id.py` takes its prefix from one constant filled at init, and its branch option is renamed `--prefix` → `--branch-prefix` so it is not confused with the task-ID prefix; the doc check treats DESIGN.md as optional.

## Problems met

- Problem: the WD-01 setup created 13 reference docs marked "To fill in", several later removed in WD-13.
  - Status: solved
  - How it was solved: the skill creates only the docs that own a rule from day one; others are added by the task that first needs them, and document governance says so.
- Problem: a test script went on after its test folder was not created (the prefix check refused a prefix an earlier test folder used) and ran `git init` in the WD-33 worktree.
  - Status: solved
  - How it was solved: `git init` on an existing repo changes nothing; `git status` was clean and the branch and last commit were unchanged. The test was re-run with a free prefix, and later test commands run only when the folder exists.

## Evidence / checks

- In a scratch folder: `used-prefixes` found a sibling's prefix and Wandice's `WD`; `check-prefix` rejected a used prefix, `PR`, lowercase, one letter and five letters, and accepted a free one; `render` refused a used prefix.
- `render` created 19 files with no placeholder left; a second render into the same folder listed the conflicts, wrote nothing and exited 2.
- After `git init -b main`, the rendered doc check passed (55 references, 5 files); the first commit `DM-01: Project init` was made; the rendered `task_id.py` claimed `DM-02` with branch `claude/dm-02-intent` and its worktree; the check passed again. Rendered AGENTS.md is 3256 bytes (cap 4500).
- After removing the summary question: no summary placeholder is left in the skill; a fresh render created 19 files and the doc check passed (55 references, 5 files).
- Not tested: the skill's question flow in a real session, and that `/init-project` works and Claude does not start it on its own (needs installing first).

## Still open

- The owner's review of the draft; installation waits for their approval.

## Next step

After approval, install it in `~/.claude/skills/init-project/` and check that Claude Code lists it; first real use on the next new project.
