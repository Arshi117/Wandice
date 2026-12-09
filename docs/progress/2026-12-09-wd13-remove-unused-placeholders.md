# WD-13 · 删除没用到的占位文件

- 日期：2026-12-09
- 状态：完成（在分支 `claude/wd-13-remove-unused-placeholders` 上，未合并、未推送）

## 做了什么

- 所有者要求：已有内容的文件留着，没有内容的先删；下一步要写产品文档，产品和设计相关的文件留着。删除清单经所有者确认（"照清单删"）。
- 查了流程顺序：仓库里写的是第 0 步调研 → 第 1 步理解文档 → 第 3 步产品文档，另有一个没编号的"架构步骤"（来源：[intent v2](../intent/2026-12-08-intent-v2.md) 第 7 节、[当前状态](current-status.md)）。设计不是单独一步：滑动方向、震动、卡片空状态这些设计问题（Q-11、Q-13、Q-14）都写在产品文档里。仓库里没有"第 2 步"的定义。
- 删掉 6 个只写着"以后再填"的文件：`docs/agents/` 下的 product-architecture、software-design、device-workflow、logging、script-performance，以及 `tools/README.md`（`tools/` 文件夹随之消失）。
- 只删掉 [AGENTS.md](../../AGENTS.md) 里指向这些文件的 6 处（5 行路由表，加两处句中链接）；AGENTS.md 其余内容没动。[project-map.md](../agents/project-map.md) 里提到 device workflow 的一处同步改掉。
- 留下：设计相关的 feedback-design、design-research-workflow、design-toolchain；`docs/product/`、`docs/design/`；`docs/architecture/`（核心规则引用它）；`docs/evidence/`（访谈记录要放，设计手册也引用它）。

## 遇到的问题

- 问题：本任务前，同一编号 WD-13 曾用于"AGENTS.md 瘦身"，所有者要求整体回滚并删掉了那个分支，所以这次领号又拿到了 WD-13。
  - 状态：已解决
  - 怎么解决的：回滚时撤销了那次领号（提交 `12209e8`），任务登记表里没有旧的 WD-13；这次正常领号。
  - 要请教：否

## 证据 / 检查

- `python3 scripts/verify_ai_document_authority.py`：通过（11 个文件里的 102 处引用）。
- 搜索过 AGENTS.md、DESIGN.md、`docs/agents/`、各文件夹 README 和 `scripts/`，没有残留指向被删文件的链接。旧进度记录里提到这些文件的地方没改，它们是历史记录。

## 还没解决的

- 被删的话题（架构组件、代码拆分、设备、日志、脚本性能）以后真用到时，再按需要新建文件。
- 分支还没合并进 `main`。

## 下一步

- 所有者同意后合并进 `main`；然后做第 3 步产品文档。
