# WD-01 · 建项目的"家"（project-init）

- 日期：2026-12-06
- 状态：完成，已本地提交；没有远端，没有推送

## 做了什么

- 在 `A:\Frank\AI\travel-app` 执行 `git init`，分支 `main`。
- 建好 `docs/` 下的 `intent`、`product`、`architecture`、`plans`、`evidence`、`progress`、`research`，每个文件夹有一句话的 `README.md`。
- 把第 0 步材料从 `research/` 搬到 `docs/research/`（文件名、`weekly-report/`、`promo/` 子文件夹都不变），删掉空的 `research/`。
  - 检查：两个 HTML 文件不引用任何外部或相对路径的资源（没有 src、href、url()、link、script、img），搬动不会影响显示。
- 写了根目录 `AGENTS.md`（长期规则和指针）和 `CLAUDE.md`（只有一行 `@AGENTS.md`）。
- 写了项目画像 `docs/agents/project-profile.md`：每条事实带来源，不知道的写在 Unknowns。
- 写了 `.gitignore`：系统垃圾文件、缓存、`.env`、本地生成的大文件。
- 补了 WD-00 的进度记录。
- 后续调整（所有者决定，2026-12-06）：
  - 文件夹 `A:\Frank\AI\travel-app` 改名为 `A:\Frank\AI\Wandice`。因为 WD-01 的对话占着文件夹，由所有者手动改名。
  - 文档语言：曾一度改成英文，随后所有者决定恢复——给所有者看的文档（intent、product、plans、progress、research、报告）用简体中文；代码、提交信息、AGENTS.md、项目画像、给 agent 的 prompt 用英文。
  - AGENTS.md 参考另一个项目（ReRime）的规则文件调整（2026-12-07）：3 条通用规则原样复制；其余提议为 P-01…P-14，所有者逐条确认，原则是"尽量不改原文"。
    - 写入：P-01、P-03、P-05、P-06、P-07、P-08、P-09、P-10、P-11；P-14 按原文的 4 个标题重排。
    - 不加：P-02（禁用工具，我们没有）、P-04（全局浏览器指南已覆盖）；P-12 已被 P-11 覆盖；P-13 删掉我们原有的"只读请求"一条，以复制来的那条为准。
    - 为保持原句成立而新建：`DESIGN.md`、`docs/progress/current-status.md`、`docs/design/`、`tools/`、`docs/agents/` 下 13 份参考文档、领号脚本 `scripts/task_id.py` 和登记表 `docs/plans/task-index.md`、校验脚本 `scripts/verify_ai_document_authority.py`。
    - 验证：两个脚本都在临时副本里测过正常和出错的情况；校验脚本在仓库上通过。

## 刻意没做

- 没选技术栈和架构（留给架构那一步）。
- 没有加远端、没有推送。

## 还没解决的

- 唯一的检查是文档校验 `python3 scripts/verify_ai_document_authority.py`；App 的构建和测试命令要等有代码后才有。
- 新建的参考文档大多是草稿，写着"To fill in"，到对应阶段再补。
- 第 0 步的待核实项见 [WD-00 进度记录](2026-12-06-wd00-market-research.md)。

## 下一步

WD-02：用 Clarify Intent 写第一版理解文档，放进 `docs/intent/`，先用 `scripts/task_id.py claim` 领号，建议新开一个对话，从 AGENTS.md 和本文件夹接上进度。需求条目用 R-01… 编号，等所有者说"确认 R-xx 到 R-yy"才算确认。
