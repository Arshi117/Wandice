# WD-37 · R-07 吃饭 category and switchable place source

- Date: 2026-12-17
- Status: done.
- Owner sign-off: "WD-37 完成" (2026-12-17).

## What was done

- Asked by the owner after the [WD-36 record](2026-12-17-wd36-card-spike.md): "我们下一步做什么", then "google地图早中晚餐会不会混呀？". The agent answered that Google can tell meals apart (opening hours, "serves breakfast/lunch/dinner" fields, breakfast-restaurant types) at a higher price tier, from its own knowledge and not checked on Google's pages in this task. The owner chose to keep 早餐, 午餐 and 晚餐 for the Google source and 吃饭 for the free source: "这样吧" (2026-12-17).
- Drafted and shown for review; the owner approved writing them: "存吧" (2026-12-17).
  - [Intent v2](../intent/2026-12-08-intent-v2.md): R-07 changed, R-25 added (switchable place source, each user's own Google key), glossary "Place source", a risk row for Google's terms, the constraint sentence now names Google as the user-chosen option.
  - [Product v1](../product/2026-12-10-product-v1.md): P-02, P-10 and P-11 changed, P-22 added (the 地点来源 setting), Q-37 added (an icon for 吃饭), section 14 lists the changes.
- R-07 and R-25 confirmed by the owner: "确认 R-07 和 R-25" (2026-12-17); intent v2's status line and product v1 section 6 updated. The P-02, P-10, P-11 and P-22 changes confirmed by the owner: "一起确认" (2026-12-17).

- Design canvas updated (version `1797474555-65ec`): the 吃饭 icon in 图标 · 第二版 (Q-37), a three-icon wheel for the free source (new, interactive), the five-icon wheel retitled for Google, a Google card, a failed-key card, a 地点来源 row on 我的 and two new pages for the source and the key. The repo copy in `docs/design/canvas/` was refreshed and matches the canvas by sha256; [surface contracts](../design/surface-contracts.md), [themes](../design/themes.md) (Icons) and the asset registry were updated, with proposed feedback for the new interactions.

- The separate 来源 page was merged into 地点来源 (owner's canvas comment: "这俩个统一起来") and its artboard deleted at the owner's word ("删掉"), on the canvas and in the copy. A last artboard, "我的 · 地点来源（用 Google 时）", was added (version `1797475043-c759`).

- Canvas signed off by the owner at version `1797475043-c759` (checked live before recording): the 吃饭 icon (Q-37, now answered in product v1) and the new WD-37 artboards: "WD-37 画布签字" → "确认" (2026-12-17). "Not signed off yet" was replaced in surface contracts, themes (Icons) and the asset registry.

## Problems met

- Problem: the file pane could not open the drafts because the session was not open in any window.
  - Status: solved.
  - How it was solved: gave the owner the drafts' full paths in chat.
  - Ask the instructor: no.

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: see the commit.
- Not checked: Google's meal fields and their price tier on Google's own pages (to do in architecture v2).

## Still open

- Not drawn: the map page with a Google map, and the B colour style of the new screens.
- The canvas's 来源 page no longer names Amap (owner's canvas comment, 2026-12-17: "这个去了，咱用不了"); its "海外" labels and the architecture docs' Amap rows are left for architecture v2.
- Architecture v2 (swappable place-data interface, stricter Overture rule for 耍起, Google's fields and terms).

## Next step

Architecture v2 for the owner's review, as a new task.
