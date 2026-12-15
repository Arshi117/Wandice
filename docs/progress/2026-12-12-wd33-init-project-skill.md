# WD-33 · init-project skill

- Date: 2026-12-12 (extended 2026-12-15)
- Status: in progress (all eight skills installed 2026-12-15; waiting for sign-off)

## What was done

- The owner asked whether WD-01 (project init) could become a skill, and set its opening: ask the project name and wait, then offer task-ID prefixes to choose from, and fix the prefix once chosen.
- Drafted a user-level skill `init-project` in the session scratchpad, to be installed in `~/.claude/skills/init-project/` (not in the repo, like clarify-intent in WD-09) only after the owner approves:
  - `SKILL.md`: preconditions (no AGENTS.md yet, no nested repo, Python found, git identity set), a 6-step flow (name → prefix choice → render → git init, check, first commit → list existing files → report and ask whether the init task is done), rules and done criteria.
  - `references/prefix.md`: what a valid prefix is (2–4 uppercase letters, not a common abbreviation, not used by a sibling project), how candidates are built from the name (also from pinyin), examples.
  - `scripts/init_project.py`: `used-prefixes` (reads sibling projects' task indexes), `check-prefix`, and `render`, which fills the templates and refuses to overwrite any file.
  - `templates/`: AGENTS.md, CLAUDE.md, `.gitignore`, project profile, planning, validation and document governance, task index, current status, the init progress record, one README per docs folder, and the scripts.
  - `MAINTAINING.md`: which Wandice lessons are built in (WD-01, 06, 12, 13, 14, 16, 29), what was left out as Wandice-specific, what belongs in the scaffold, the test, and the manual-only trigger.
- Owner decisions on the draft (2026-12-12): no question asking what the project is ("这个跳过，我们只是init scaffold"): that belongs to the first intent doc, so the skill asks only the name and the prefix; no weekly report in the templates ("周报不加"); manual trigger only, once at the start of a project, and the scaffold holds only what most projects have at the start, leaving out project-specific files such as weekly reports ("这个手动触发，只用于最开始的init-project，适用于大多数项目，一般项目一开始有的，我们就写入，一些特定文件，比如周报，或者一些别的，就不写"). SKILL.md sets `disable-model-invocation: true`; MAINTAINING.md records both rules.
- The templates are Wandice's current agent docs with Wandice facts removed. Left out: DESIGN.md, asset management, weekly reports and "Ask the instructor", the private companion repo, Android and map-service facts.
- Script changes in the templates only (Wandice's own scripts are unchanged): `task_id.py` takes its prefix from one constant filled at init, and its branch option is renamed `--prefix` → `--branch-prefix` so it is not confused with the task-ID prefix; the doc check treats DESIGN.md as optional.
- 2026-12-15, at the owner's request ("仔细读这俩篇笔记，然后完善老师所讲到的各个skill"): read Year 2 lessons 1 and 2 of the course notes in full, including the prompt templates in their appendices, and drafted every skill they name, all in the session scratchpad, nothing installed:
  - init-project, revised (lesson 1 §47–§51, lesson 2 §45): inputs and outputs; never rewrite existing history; the profile holds facts only, at most 60 lines with a `verified:` line, and the doc check now enforces both; one check command `scripts/check.py`, green on day one, with checks that cannot pass yet listed under "Not yet"; AGENTS.md routes say what goes wrong when skipped; `prototype/` ignored by git, conclusions in `docs/architecture/prototype/`; the same correction twice becomes a rule; worktree rule edits reach other sessions only after merge; current status names the main path (clarify-intent → product-design → system-architecture). It stays a one-time scaffold (owner rule above); the teacher's second pass (scaffold the chosen stack and add its checks) is the last step of system-architecture.
  - clarify-intent, a revised copy of the installed skill: "Not for" names product-design and fix-prompts; non-goals carry a reason; a data source or database is a feasibility question here only when it decides whether a feature can exist (lesson 2 §29).
  - New: product-design (promise, non-goals with reasons, six screen states, hard gates before weighted scores with a sensitivity check, design directions and evidence, stable IDs), system-architecture (fixed constraints, 2–4 real options, the simplest proven one, Why / Rejected / Revisit when, contracts, blueprint check, riskiest decision), prototype (evidence contract before code, discrimination check, four verdicts, throwaway code), fix-prompts (fixed output order, six-part hand-off prompt, permission boundary), agents-md (where a rule goes, the no-op test, route rows with consequences), git-workflow (narrowest undo, recovery, merge and cleanup with approvals). Each has SKILL.md, references read only at the step that needs them, and MAINTAINING.md with its sources and trigger examples.
  - Real Wandice precedents written into the MAINTAINING files: A-03's screening (fixed tests in order, then ranking) for gates and scoring; WD-26 for prototypes; WD-07, WD-16 and this task's stray `git init` for git-workflow.

- 2026-12-15, the owner approved installing all eight ("这些skills，都帮我装上吧"): copied to `~/.claude/skills/`. The previous clarify-intent (2026-12-09) is backed up in `~/.claude/skill-backups/clarify-intent-2026-12-09/`, outside the skills folder so it is not loaded twice.

## Problems met

- Problem: the WD-01 setup created 13 reference docs marked "To fill in", several later removed in WD-13.
  - Status: solved
  - How it was solved: the skill creates only the docs that own a rule from day one; others are added by the task that first needs them, and document governance says so.
  - Ask the instructor: no
- Problem: a test script went on after its test folder was not created (the prefix check refused a prefix an earlier test folder used) and ran `git init` in the WD-33 worktree.
  - Status: solved
  - How it was solved: `git init` on an existing repo changes nothing; `git status` was clean and the branch and last commit were unchanged. The test was re-run with a free prefix, and later test commands run only when the folder exists.
  - Ask the instructor: no
- Problem: the course notes site asked for its password again in the built-in browser, so lesson 2 could not be read.
  - Status: solved
  - How it was solved: the owner entered the password in the browser pane; the agent does not type passwords.
  - Ask the instructor: no
- Problem: the first render after the revision failed its own check: document governance named two folders that do not exist until the first experiment (`docs/architecture/prototype/` and `prototype/`), written as paths the check verifies.
  - Status: solved
  - How it was solved: the governance row now describes those folders in words; the check passed on the next render.
  - Ask the instructor: no
- Problem: the teacher keeps experiment code out of git, but Wandice committed the WD-26 test app under `prototypes/`.
  - Status: decided, Wandice change not made yet
  - How it was solved: owner decision 2026-12-15 ("听讲师的"): follow the teacher. The prototype skill now keeps experiment code out of git in every repo (a repo may only choose which ignored folder). Done in WD-34 (merged and pushed); the WD-32 branch untracked its own scripts in c60d271 (owner: "移吧").
  - Ask the instructor: no

## Evidence / checks

- In a scratch folder: `used-prefixes` found a sibling's prefix and Wandice's `WD`; `check-prefix` rejected a used prefix, `PR`, lowercase, one letter and five letters, and accepted a free one; `render` refused a used prefix.
- `render` created 19 files with no placeholder left; a second render into the same folder listed the conflicts, wrote nothing and exited 2.
- After `git init -b main`, the rendered doc check passed (55 references, 5 files); the first commit `DM-01: Project init` was made; the rendered `task_id.py` claimed `DM-02` with branch `claude/dm-02-intent` and its worktree; the check passed again. Rendered AGENTS.md is 3256 bytes (cap 4500).
- After removing the summary question: no summary placeholder is left in the skill; a fresh render created 19 files and the doc check passed (55 references, 5 files).
- 2026-12-15, revised init-project: a fresh render created 20 files; `scripts/check.py` passed (58 references, 5 files); `DV-01: Project init` committed; `DV-02` claimed and the check passed again; a profile padded past 60 lines failed the check; a second render exited 2. Rendered AGENTS.md is 3237 bytes.
- 2026-12-15, all eight SKILL.md files: frontmatter parses, each name matches its folder, descriptions are 541–789 characters (limit 1024), every reference link resolves, and only init-project is manual.
- Installed copies match the drafts file for file (`diff -rq`); every SKILL.md parses, its name matches its folder, only init-project is manual; Claude Code now lists the seven auto skills.
- Not tested: any skill in a real session, automatic triggering against the trigger examples, and `/init-project`.

## Still open

- Trying each skill in real use; corrections go to its MAINTAINING.md.

## Next step

Owner sign-off, or corrections after trying the skills.
