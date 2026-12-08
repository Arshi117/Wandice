# WD-06 · 文档草稿先预览后入库

- 日期：2026-12-08
- 状态：完成

## 做了什么

- 所有者定下新流程：给所有者看的中文文档（intent、product、plans、research 等），新建或修改时先写成草稿，在 Claude Code 右侧文件面板打开给所有者看；所有者在聊天里提意见，确认后才写入 `docs/` 并提交。
- 不走这个流程的：进度记录、`current-status.md`、任务登记表（脚本维护）、英文规则文件（AGENTS.md、`docs/agents/`、各文件夹 README）、代码，以及周报（继续用 Claude 在线文档起草）。
- 规则写在 [document-governance.md](../agents/document-governance.md) 的 Draft review 一节；AGENTS.md 的 Always apply 加了一行指向它。
- 写明：确认写入文件不等于确认里面的 R 条目，R 条目仍然要说"确认 R-xx 到 R-yy"。
- 草稿放在会话临时目录，重启可能被清掉；没确认的草稿不会为了保存而写进 `docs/`，会在进度记录的"还没解决的"里写明。

## 遇到的问题

无

## 证据 / 检查

- `python3 scripts/verify_ai_document_authority.py`：通过（110 个引用，16 个文件）。
- 没测：新流程还没在真实任务里用过。

## 还没解决的

- 下一次写中文文档（比如理解文档 v2）时第一次实际使用，看文件面板预览是否顺手。

## 下一步

继续看 [理解文档 v1](../intent/2026-12-07-intent-v1.md)，确认或修改 R 条目；理解文档 v2 会按新流程先给所有者预览。
