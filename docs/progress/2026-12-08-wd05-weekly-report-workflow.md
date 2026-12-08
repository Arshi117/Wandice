# WD-05 · 周报 workflow

- 日期：2026-12-08
- 状态：流程建好；第一份周报草稿（12-07 至 12-11）等所有者修改

## 做了什么

- 读了课程笔记（Agent 工程化笔记，预备课、一年级第 2–4 课、二年级第 1 课；二年级第 2–4 课还没更新）。笔记里没有周报模板，相关要求是：极简、有图；问题先问 AI、写到普通人能看懂；不发密钥和隐私；进度写进文件；用证据说话。
- 所有者定下流程：新对话里一提"周报"，AI 读说明 → 从进度记录起草 → 所有者修改 → 定稿后生成 PDF，由所有者交给讲师。默认值：一周按周六到周五算；周报不占 WD 编号；PDF 存进 git。
- 写了周报说明（给 agent 读）：[docs/agents/weekly-report.md](../agents/weekly-report.md)。四个模块：本周完成了什么（简述）/ 遇到的问题（状态、怎么解决的、有没有更好的办法）/ 下一步 / 想请教的问题。
- AGENTS.md：加了"提到周报 → 读周报说明"的路由；进度记录的内容多了"遇到的问题"；写明周报不是 WD 任务。
- 进度记录的固定小节写进 [planning.md](../agents/planning.md)（Progress records），新增"遇到的问题"一节，周报从这里取问题。
- 新脚本 [scripts/weekly_report_pdf.py](../../scripts/weekly_report_pdf.py)：把周报 Markdown 转成 A4 PDF，用本机 Edge 无界面打印，不用装任何东西。
- 周报放在已有的 `docs/research/weekly-report/`（上一份 12-06 的周报就在这里），命名 `YYYY-MM-DD-weekly-report.md`，日期是周报覆盖的最后一天。原先提议的 `docs/reports/weekly/2026-W50/` 没用，以仓库里已有的位置为准。
- 同步更新：[document-governance.md](../agents/document-governance.md) 文档类型表、[project-map.md](../agents/project-map.md)、[project-profile.md](../agents/project-profile.md)、[script-performance.md](../agents/script-performance.md)（之前漏记了校验脚本，这次一起改了）。
- 起草了第一份周报。所有者后来要求：草稿不给 md 文件（md 不能在浏览器里改），而是先在浏览器里改，定稿后才存成 md、生成 PDF。所有者选了 Claude 在线文档（Claude Docs）做草稿：[在线草稿](https://claude.ai/artifact/E2E6rz7AFg2XumQnLsEN3L)，周报说明已按这个流程改。之前写在仓库里的 md 草稿和预览 PDF 没有提交。

## 遇到的问题

- 问题：课程笔记网站要密码，我在 ego-browser 打开的页面一直是锁着的。
  - 状态：已解决
  - 怎么解决的：所有者是在 Claude 桌面 App 的内置浏览器里解锁的，改用内置浏览器读。
  - 要请教：否
- 问题：进度记录里没有"遇到的问题、怎么解决的"，周报第二个模块没有数据来源。
  - 状态：已解决
  - 怎么解决的：进度记录新增"遇到的问题"一节；旧记录不凭记忆补写，第一份周报里留了"待你补充"。
  - 要请教：否
- 问题：仓库里已经有一份周报（`docs/research/weekly-report/`），和方案里提议的新文件夹冲突。
  - 状态：已解决
  - 怎么解决的：沿用已有文件夹和命名方式。
  - 要请教：否

## 证据 / 检查

- `python3 scripts/verify_ai_document_authority.py`：通过（94 个引用，16 个文件）。
- PDF 脚本：用第一份周报草稿生成了 PDF（2 页，A4），读过 PDF，标题、列表、加粗、引用块、编号列表都正常，中文没有乱码。
- Markdown 转换另用样例测过嵌套列表、表格、行内代码转义；修了两个问题（列表类型切换、引用块显示成 `>`）。
- 没测：Mac 上的浏览器路径、图片插入。

## 还没解决的

- 第一份周报等所有者修改：补周四、周五的进展，补本周其他问题，确认或改掉"（AI 建议）"的内容，补自己想请教的问题。
- 12-06 那份旧周报的 HTML 和 PNG 不是用这个脚本生成的，保持原样。
- 用两周左右后，再考虑把这套流程做成会自动触发的 Skill。

## 下一步

所有者在浏览器里修改 [在线草稿](https://claude.ai/artifact/E2E6rz7AFg2XumQnLsEN3L)，说"定稿"后 AI 存成 md、生成 PDF 并提交。
