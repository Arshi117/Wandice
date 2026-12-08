# Weekly report

How an agent drafts, revises and renders the owner's weekly report (周报) to the course instructor. AGENTS.md links here whenever the owner mentions 周报 or a weekly report.

## What it is

- One report per course week, written for the instructor, delivered by the owner as a PDF. The owner submits it; agents never send, upload or post it.
- Not a WD task: it takes no task ID, no branch and no progress record. Commit it on `main` with message `Weekly: YYYY-MM-DD report` (the range's end date). If the checkout is on a task branch with uncommitted work, ask the owner before switching.
  (source: owner decision, 2026-12-08, WD-05)

## Where it lives

- Folder: `docs/research/weekly-report/` (the earlier report lives there too).
- Source: `YYYY-MM-DD-weekly-report.md`, where the date is the last day the report covers. Owner-facing, Simplified Chinese.
- Derived: `YYYY-MM-DD-weekly-report.pdf`, rendered from the source by `python3 scripts/weekly_report_pdf.py <source.md>`. Never hand-edit the PDF; change the source and render again.

## Date range

- A course week runs Saturday to Friday; the class meets on Friday and the report is due before it.
  (source: owner decision, 2026-12-08; course notes, 预备课 §0 "每周五开会")
- Start: the day after the end date of the newest report in the folder. End: the Friday on or after today. If the owner names a range, use theirs.

## Sources

| Section | Read from |
|---|---|
| 一、本周完成了什么 | progress records in `docs/progress/` dated inside the range; `docs/plans/task-index.md`; `git log --since=<start> --until=<end+1>` on `main` for work without a record |
| 二、遇到的问题 | the 遇到的问题 section of those progress records ([planning.md](planning.md), Progress records); their 还没解决的 section for open items |
| 三、下一步 | the 下一步 section of `docs/progress/current-status.md` |
| 四、想请教的问题 | problems marked 要请教; anything the owner adds |

Chat history is not a source. A problem that no record holds is the owner's to add: leave a visible placeholder, never reconstruct it from memory or a transcript.

## Sections

The draft starts with a title line `Wandice 周报 · <start> 至 <end>`, then `状态：草稿` (changed to `状态：定稿` when the owner approves), then:

1. **本周完成了什么** — one short line per task, led by its WD ID. The owner asked for brief descriptions here; no file links (the instructor reads a PDF, not the repo).
2. **遇到的问题** — one block per problem:
   - 问题: what went wrong, in words a non-engineer understands.
   - 状态: 已解决 / 未解决.
   - 怎么解决的: the method; for an open problem, what was tried.
   - 有没有更好的办法: the agent's suggestion, prefixed `（AI 建议）` until the owner rewrites or keeps it.
3. **下一步** — two to four bullets.
4. **想请教的问题** — each question self-contained (background, what was tried, what is being asked), as the instructor requires; candidates the agent proposes are prefixed `（AI 建议）`.

## Steps

1. Work out the range and read the sources.
2. Write the draft, tell the owner its path and open it for them, and list every placeholder they must fill.
3. Revise on the owner's edits or chat comments until they say 定稿.
4. Set `状态：定稿`, drop any remaining `（AI 建议）` prefixes the owner kept, render the PDF, read the PDF to check the layout, and give the owner its path.
5. Register the new source and PDF in [asset-management.md](asset-management.md), then commit locally as above. No push.

## Privacy

The report leaves the repo, so it must not contain API keys, passwords, the owner's real location, places they visited, or screenshots that show either. Use sample data or describe the result in words.
(source: AGENTS.md privacy rules; course rule ③ "不发密钥、密码等隐私信息")
