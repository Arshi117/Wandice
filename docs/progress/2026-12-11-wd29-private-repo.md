# WD-29 · Private repo for weekly reports and private material

- Date: 2026-12-11
- Status: done.
- Owner sign-off: "WD-29 完成" (2026-12-11).

## What was done

- Background: a privacy check of the public repo found no keys, passwords, emails or phone numbers in any file or pushed commit, and no location metadata in images; what remained public was the validation cities, the weekly reports to the instructor and account names. The owner kept the repo public ("先暂时保持公开吧") and chose a separate private repo for private files ("我觉得可以这样", then "按方案做").
- Private repo `Arshi117/Wandice-private` created on GitHub as private and pushed (first commit 44203cd); local folder `A:\Frank\AI\Wandice-private`, beside this repo, not inside it. It holds the weekly reports under `reports/weekly/` (the nine files moved unchanged), a README listing the folders for future private material (interviews, real-location tests, provider messages, account details) and ignore rules for secrets.
- This repo: `docs/reports/` removed (README and nine report files). [document-governance.md](../agents/document-governance.md) now sends weekly reports and the private material to the private repo; [weekly-report.md](../agents/weekly-report.md) writes and commits reports there; the report rows left [asset-management.md](../agents/asset-management.md); [project-profile.md](../agents/project-profile.md) records the private repo and the new script path.

- New rule, at the owner's request ("对于涉及隐私的文件或其他东西，在提交之前要问我，是直接正常推送到仓库，还是放到我们隐私的仓库里", placement approved "可以，加进 WD-29"): [AGENTS.md](../../AGENTS.md) red lines now say to ask before committing anything that may be private, public repo or Wandice-private; [document-governance.md](../agents/document-governance.md), Public or private, lists what may be private, what is not, and how to ask.

## Problems met

- None.

## Evidence / checks

- `gh repo view Arshi117/Wandice-private`: visibility `PRIVATE`, default branch `main`.
- `python3 scripts/verify_ai_document_authority.py`: passed.

## Still open

- The removed reports are still in this repo's pushed history; clearing them needs a history rewrite and force push, which the owner left for later.
- The validation cities and account names stay in the public docs for now (owner: deal with them later).
- Older progress records keep their links to `docs/reports/weekly/`, which no longer resolve; they are dated receipts and were not rewritten.
- A session that writes a weekly report needs `A:\Frank\AI\Wandice-private` added as a folder.

## Next step

Build the place service and the first real card (architecture v1 section 5, step 4).
