# Weekly report

How an agent drafts, revises and renders the owner's weekly report (周报) to the course instructor. AGENTS.md links here whenever the owner mentions 周报 or a weekly report.

## What it is

- One report per course week, written for the instructor, delivered by the owner as PNG pages (no PDF). The owner submits it; agents never send, upload or post it.
- Not a WD task: it takes no task ID, no branch and no progress record. Commit it on `main` of the private repo Wandice-private with message `Weekly: YYYY-MM-DD report` (the range's end date). Pushing that repo still needs the owner's go-ahead.
  (source: owner decision, 2026-12-08, WD-05; moved to the private repo, owner 2026-12-11, WD-29)

## Where it lives

- Draft: a Claude Doc (claude.ai docs connector), private to the owner, titled `Wandice 周报 · <start> 至 <end>`. The owner edits it in the browser; a Markdown file cannot be edited there, so no `.md` is written while the report is a draft.
  (source: owner decision, 2026-12-08, WD-05)
- While a draft is open, its link is recorded in `docs/progress/current-status.md` (Waiting on you), so a new session can find it.
- Final source: `YYYY-MM-DD-weekly-report.md` in `Wandice-private:reports/weekly/`, the private repo (GitHub `Arshi117/Wandice-private`, local `A:\Frank\AI\Wandice-private`, outside this repo, so a session needs that folder added to reach it), written from the doc at 定稿, where the date is the last day the report covers. Written in Chinese for the instructor (the language exception is owned by [document-governance.md](document-governance.md)). The earlier report lives in the same folder.
- Final images: `YYYY-MM-DD-weekly-report-p1.png`, `-p2.png`, …, rendered from the source by `python3 scripts/weekly_report_png.py <source.md>`. Each PNG is one A4-shaped page, so no single image is too long to read; a one-page report gives one PNG. No PDF is made (the script's `--pdf` exists only to re-render older reports). Never hand-edit the PNGs; change the source and render again.
  (source: owner request, 2026-12-09, WD-18)
- Pictures in the report (diagrams, flowcharts) are saved next to the source as `YYYY-MM-DD-<name>.png` and linked by relative path.

## Date range

- A course week runs Saturday to Friday; the class meets on Friday and the report is due before it.
  (source: owner decision, 2026-12-08; course notes, 预备课 §0 "每周五开会")
- Start: the day after the end date of the newest report in the folder. End: the Friday on or after today. If the owner names a range, use theirs.

## Sources

| Section | Read from |
|---|---|
| 一、本周完成了什么 | progress records in `docs/progress/` dated inside the range; `docs/plans/task-index.md`; `git log --since=<start> --until=<end+1>` on `main` for work without a record |
| 二、遇到的问题 | the Problems met section of those progress records ([planning.md](planning.md), Progress records), translated into Chinese; their Still open section for open items |
| 三、下一步 | the Next steps section of `docs/progress/current-status.md` |
| 四、想请教的问题 | problems marked "Ask the instructor: yes"; anything the owner adds |

Chat history is not a source. A problem that no record holds is the owner's to add: leave a visible placeholder, never reconstruct it from memory or a transcript.

## Sections

The doc starts with its title and byline, then the one-line pitch, then the sections below. The final `.md` starts with `# Wandice 周报 · <start> 至 <end>`, then `状态：定稿`, then the same content (the byline is dropped). Sections:

1. **本周完成了什么** — one short line per task, led by its WD ID. The owner asked for brief descriptions here; no file links (the instructor reads the images, not the repo).
2. **遇到的问题** — one block per problem:
   - 问题: what went wrong, in words a non-engineer understands.
   - 状态: 已解决 / 未解决.
   - 怎么解决的: the method; for an open problem, what was tried.
   - 有没有更好的办法: the agent's suggestion, prefixed `（AI 建议）` until the owner rewrites or keeps it.
3. **下一步** — two to four bullets.
4. **想请教的问题** — each question self-contained (background, what was tried, what is being asked), as the instructor requires; candidates the agent proposes are prefixed `（AI 建议）`.

## Steps

1. Work out the range and read the sources.
2. Create the draft as a Claude Doc (load the docs skill or connector guide first), give the owner its link, and list every 【待你补充】 placeholder they must fill. Record the link in `current-status.md`.
3. The owner edits in the browser. When they ask for changes in chat or in doc comments, read the doc first (their edits win) and change only what they asked.
4. When they say 定稿: read the whole doc with the docs tools, write the final `.md` from it (above), drop any `（AI 建议）` prefixes the owner kept, render the PNG pages, read every page to check the layout (nothing cut off at a page edge), and give the owner their paths. When the owner edits the doc after 定稿, update the source and render again. Unfilled 【待你补充】 placeholders block 定稿: ask about them.
5. Remove the draft link from `current-status.md` (in this repo), then commit the report locally in Wandice-private as above. The report files are not registered in [asset-management.md](asset-management.md). No push without the owner's go-ahead. Leave the doc on claude.ai; deleting it needs the owner's request.

If the docs tools are not available in the session, say so and ask the owner whether to draft in the `.md` file instead.

## Privacy

The report leaves the repo (the draft is stored on claude.ai, the PNG pages go to the instructor), so it must not contain API keys, passwords, the owner's real location, places they visited, or screenshots that show either. Use sample data or describe the result in words.
(source: AGENTS.md privacy rules; course rule ③ "不发密钥、密码等隐私信息")
