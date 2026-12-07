# 当前状态

更新于：2026-12-07（WD-02 合并进 main）

## 做到哪了

- 第 0 步市场调研（WD-00）完成；用户验证（访谈、人工抽签测试）还没做。
- 访谈问题（WD-02，英文缩短版：痛点 → 介绍滑卡片和 Travel Tracker → 会不会用 → 想加什么）写好了，还没用过：[访谈问题](../research/2026-12-07-interview-attitude-questions.md)。
- 项目的"家"（WD-01）完成：仓库、`docs/`、AGENTS.md（已按参考项目的规则文件逐条调整完，P-01…P-14 全部处理）、项目画像、领号脚本、文档校验脚本。
- 所有改动已本地提交到 `main`，工作区干净；没有远端，没有推送。
- 还没有代码，没有选技术栈。
- 足迹和总览宣传图（WD-04）做好了，在分支 `claude/wd-04-promo-images`，还没合并：[进度记录](2026-12-07-wd04-promo-images.md)。
- WD-02 已合并进 `main`。WD-03（理解文档第一版）在分支 `claude/wd-03-intent` 进行中，还没合并。

## 下一步

WD-03：用 Clarify Intent 写第一版理解文档，放进 `docs/intent/`；已领号，在分支 `claude/wd-03-intent` 进行中。

- 新开一个对话（工作目录 `A:\Frank\AI\Wandice`），开场说：“开始新任务：用 Clarify Intent 写理解文档第一版。”
- agent 开工前先领号：`python3 scripts/task_id.py claim --title "理解文档第一版" --slug intent`（已领到 WD-03，不要重复领号）。
- 需求条目用 R-01… 编号，所有者说“确认 R-xx 到 R-yy”才算确认。
- 依据材料：[市场调研](../research/2026-12-05-market-research.md)（尤其 决策记录 D-01…D-05 和 待核实项）、[项目画像](../agents/project-profile.md) 的 Unknowns。

## 进行中的计划

暂无。

## 最近的进度记录

- [WD-04 宣传图：足迹和总览](2026-12-07-wd04-promo-images.md)
- [WD-02 访谈问题：对 App 的态度](2026-12-07-wd02-interview-questions.md)
- [WD-01 建项目的"家"](2026-12-06-wd01-project-init.md)
- [WD-00 市场调研](2026-12-06-wd00-market-research.md)
