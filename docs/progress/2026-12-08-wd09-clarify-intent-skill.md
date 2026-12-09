# WD-09 · clarify-intent skill

- Date: 2026-12-08
- Status: done

## What was done

- Read Year 2 lesson 1 of the course notes in the built-in browser: §6, §19, §26, §28, §30–§46, §52 and Appendix C; compared them with the progress records of the three hand-written intent passes ([WD-03](2026-12-07-wd03-intent.md), [WD-07](2026-12-08-wd07-intent-v2.md), [WD-08](2026-12-08-wd08-q09-validation-cities.md)).
- The instructor's hints: a skill should be distilled from your own experience and mistakes, not copied from his (§6, §32); write each of the three techniques as a prompt, and together they make the skill (§39, §41); a skill has three layers, expanded on demand (§26).
- The owner chose the user level and approved the trigger description (triggers automatically; not for small changes). The draft was first put in the session scratchpad for the owner, and installed only after the owner said "可以安装" (install it).
- The installed skill is in `~/.claude/skills/clarify-intent/` (user level, not in the repo):
  - `SKILL.md`: states (proposed → confirmed → compiled, never executed), a 10-step flow, the confirmation gate, rules and done criteria, each citing its section of the notes.
  - `references/questions.md`: four kinds of uncertainty, the decision frontier, each question with a recommended answer, other options, what it changes and a reversible default, and how to record deferrals.
  - `references/intent-doc.md`: intent doc sections, source labels (explicit / inferred / open), choosing the smallest diagram.
  - `references/compile-prompt.md`: the fixed order for compiling a prompt after confirmation, what the final prompt contains, permission boundaries.
- Wandice lessons written into the skill: the repo's own rules come first; if the repo numbers questions Q-xx and requirements R-xx, keep that; a statement with an ID range like "确定 R01 到 R22" (confirm R01 to R22) counts as confirmation; a substantive change after confirmation sends the item back to "proposed" (R-10 in WD-08); check `git status` and other sessions before switching branches in a shared folder (WD-07).
- Updated [current status](current-status.md) and the task register.

## Problems met

- Problem: claiming an ID must happen on `main`, but the shared folder was on the WD-08 branch, and two other sessions were using the folder.
  - Status: solved
  - How it was solved: first confirmed both sessions were idle and WD-08 was committed with a clean working tree, then asked the owner; with the owner's approval, switched the shared folder to `main` and claimed WD-09.
  - Ask the instructor: no
- Problem: fetching text by section on the notes site first returned the whole lesson, with many irrelevant repeated paragraphs.
  - Status: solved
  - How it was solved: fetched the whole body instead, split it by section headings, and read only the sections needed.
  - Ask the instructor: no
- Problem: the instructor's template numbers uncertainties directly as R-xx, while this project numbers questions Q-xx and requirements R-xx.
  - Status: solved
  - How it was solved: the skill says "keep the repo's numbering if it has one; otherwise follow the instructor's template".
  - Ask the instructor: yes (whether separate numbering matches the instructor's intent)
- Problem: after R-10 was confirmed on 2026-12-08, WD-08 changed its acceptance (added validation cities), while the intent doc still said everything was confirmed. Under the instructor's rules (§32, §38), a substantive change goes back to "proposed" for reconfirmation.
  - Status: open
  - How it was solved: the intent doc was not changed this time; it was only noted in the current status's next steps for the owner to decide.
  - Ask the instructor: yes (whether filling in a previously empty acceptance parameter counts as a substantive change)
- Problem: the instructor suggests naming the closest skill (such as fix-prompts) under "Not for", but fix-prompts doesn't exist on this machine yet.
  - Status: solved
  - How it was solved: the description says "do small changes directly" without pointing to a skill that doesn't exist.
  - Ask the instructor: no
- Problem: this session wasn't in any window, so the file pane couldn't open the draft; the local Python also lacks the yaml module, so the skill's front matter couldn't be validated directly.
  - Status: solved
  - How it was solved: gave the draft's path in chat; after installation Claude Code listed clarify-intent and its description among available skills, showing the front matter is readable.
  - Ask the instructor: no

## Evidence / checks

- After installation, compared file by file: `~/.claude/skills/clarify-intent/` is identical to the draft the owner reviewed.
- Claude Code listed clarify-intent in this session's available skills, with the description the owner approved.
- `python3 scripts/verify_ai_document_authority.py`: passed (111 references, 16 files).
- Not tested: the skill hasn't been used in a real clarification yet, so neither the accuracy of auto-triggering nor how well the flow works has been verified.

## Still open

- The skill is at user level and not in git: the repo has no history of it, and changes to it are not recorded in commits.
- Whether R-10 needs reconfirmation (see the problem above).
- WD-08 and WD-09 are not yet merged into `main`.

## Next step

Step 3, the product doc (Q-10…Q-15, Q-18, Q-19, Q-23), is the first real use of this skill; afterwards, per the instructor's assignment (§52), note which IDs changed between before and after confirmation, and revise the skill from that.
