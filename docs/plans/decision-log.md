# Decision log

Every owner decision that changes or rules out something `main` already says, recorded on `main` the day it is made, whether or not its task is done. Written by `scripts/decision_log.py add`; rules in [planning.md](../agents/planning.md), Owner decisions. D-01 to D-05 (market research, 2026-12-05 and 06) are in the [market research decision log](../research/2026-12-05-market-research.md).

Status: `open` until the canonical documents are rewritten to match (the items it changes carry "⚠ Changed by D-NN" until then); `applied` once they are.

## Decisions

| ID | Date | Owner's words | Decision | Changes | Task | Status |
|---|---|---|---|---|---|---|
| D-06 | 2026-12-11 | "不能用高德" | Amap (高德) is not used anywhere in v1: its free personal quota covers only personal research and coursework, and calls from outside mainland China are paid. | A-03, A-08, A-09 | WD-31 | applied |
| D-07 | 2026-12-12 | "这个就不问了，我们不用腾讯" | Tencent (腾讯位置服务) is not used either; mainland China has no licensed Chinese map source in v1, only OpenStreetMap and the free sources tested in WD-32. | — | WD-31 | applied |
| D-08 | 2026-12-17 | "我们不显示地图了，直接换成一个拉条，上面可以拉动调整距离；两种来源都不要地图；保留搜地名换起点；就在卡片下方，同一个页面，地图页就不要了" | No map in the app, for both place sources: the map page goes; a slider below the card on the same page sets the distance; the start point can still be changed by searching a place name. | P-07, P-08, P-09, P-11, A-08, A-09 | WD-38 | applied |
| D-09 | 2026-12-19 | "国外就是google账号，国内就是微信，qq" | Login uses a Google account outside mainland China and WeChat or QQ inside; the code sent by email (A-07, Q-39) is dropped. Whether one person can register for WeChat and QQ login is being checked in WD-43. | A-07 | WD-43 | applied |
| D-10 | 2026-12-22 | "这俩就不用了" | Login is by Google account only; QQ and WeChat (named in D-09) are not used. Friends in mainland China, where Google is blocked, use the app without login. | A-07 | WD-43 | applied |
| D-11 | 2026-12-22 | "另写结论文件" | An experiment's conclusion gets its own file in docs/architecture/prototype/ (frontmatter type experiment, status its verdict), linked from the task's progress record and from the decision it served; the experiment code still stays in the git-ignored prototypes folder. Replaces WD-34's rule that the conclusion lives in the progress record. | — | WD-44 | applied |
| D-12 | 2026-12-22 | "不补，已经标记为完成的文档我们就不要动了" | The documents written before WD-44 are not backfilled with frontmatter: documents of finished tasks stay as they are, and FRONTMATTER_BASELINE stays the list of them. | — | WD-44 | applied |
| D-13 | 2026-12-22 | "可以" | Chinese place names use the phone's own Chinese font for now; only Playfair Display is bundled, for Latin names. Noto Serif SC (themes.md, style A) is added once a size limit for the app is set. | — | WD-46 | open |
| D-14 | 2026-12-22 | "可以" | Haptics (Q-33) for the card page and slider: a light tap on next and back, none on the first card's spring-back, one vibration when the end card appears, very light ticks while dragging the slider (each whole km below 10 km, every 5 km above, firmer at either end), no sound. The like, the category wheel and the place source stay open. | — | WD-46 | open |
| D-15 | 2026-12-22 | "先不算" | Places of worship (temples, churches, mosques) do not count as 耍起 for now, from any source; asked again when Overture is built, whose list in A-03 names temples. | A-03 | WD-46 | open |

## Ruled out

Terms no checked document may name without naming the decision (or carrying its banner).

| Term | Decision |
|---|---|
| Amap | D-06 |
| 高德 | D-06 |
| gaode | D-06 |
| Tencent | D-07 |
| 腾讯 | D-07 |
