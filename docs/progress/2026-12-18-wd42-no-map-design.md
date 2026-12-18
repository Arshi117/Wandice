# WD-42 · Design for D-08: distance slider, no map page

- Date: 2026-12-18
- Status: in progress.

## What was done

- Asked by the owner ("我们的设计稿是不是也得改呀", then "Open a design task"): the design docs and the canvas still described the map page that D-08 removed, and the distance slider D-08 asks for had never been designed.
- The owner's choices (2026-12-18, answered as options): a new distance applies from the next card ("下一张起生效"); the distance number is always shown ("数字一直显示", an exception to DESIGN.md's minimal style); the start point icon sits at the slider's left end ("拉条左端一个定位图标"); "扩大范围" only points to the slider ("只提示去拉拉条").
- Drafts in the session scratchpad (`wd42/`), not yet in `docs/`, waiting for draft approval and confirmation of the P items:
  - [Product doc](../product/2026-12-10-product-v1.md): two pages; P-07 dropped; P-08, P-09, P-11, P-13, P-20, P-22 changed; Q-32 closed; new section 15. The "⚠ Changed by D-08" markers stay on P-07…P-11 with "applied here in WD-42", because D-08 stays open until architecture v2 rewrites A-08 and A-09.
  - [Surface contracts](../design/surface-contracts.md): the Map page section replaced by "Start point and distance"; the card page's swipe strip removed; "扩大范围" pulses the slider; the place source note loses the Google map; slider feedback proposed (deferred with Q-33); the D-06 banner removed, as no Amap line is left.
  - [themes.md](../design/themes.md): map colours removed; the slider's line and thumb take the ink and accent colours.
  - [DESIGN.md](../../DESIGN.md): the minimal-style rule names the band and the always-shown number.
- Canvas [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) updated from version `1797475043-c759` to `1797589454-0d9d`, not signed off yet:
  - New, in the 地图页 row (renamed "起点和距离（WD-42）"): 卡片 · 拖动距离拉条, 卡片 · 搜来的起点, 起点 · 搜索（最近的起点）, 起点 · 输入中, 起点 · 没找到, 卡片 · 正在定位.
  - Changed: 卡片 · 默认 (the band; the swipe-strip note removed), 卡片 · 范围内没有地方 and 卡片 · 都滑完了 ("扩大范围" pulses the slider), 卡片 · 没有定位 (only the outlined start point icon), 卡片 · 海外 · 有照片 (its Amap note), 我的 · 地点来源 and its Google version (no map wording), and three stickies.
  - Retired, not deleted: the seven 地图 artboards and 复古海报 · 地图, titled "已撤销（D-08）".
- Sample start points on the canvas (西湖, 外滩, 鼓浪屿, 双子塔, 宽窄巷子) are public places chosen as examples, not anyone's real history.

## Problems met

- Problem: the document-authority check cannot hold a decision that is applied in one document and still open in another.
  - Status: open
  - How it was solved: kept the "Changed by D-08" markers on the rewritten P items, with "applied here in WD-42" so a reader knows the text already matches; D-08 is set to applied when architecture v2 lands.
  - Ask the instructor: no
- Problem: the canvas artboards do not render from disk (they need the canvas runtime).
  - Status: solved
  - How it was solved: checked the new artboards in a local preview page that inlines each board's markup and styles (in the ignored `tmp/` folder), fixed two notes that overlapped the search sheet, then updated the canvas.
  - Ask the instructor: no

## Evidence / checks

- The repo's canvas copy matched the live canvas (sha256 of five files) before the update.
- Local preview screenshots of the 13 changed or new artboards: no clipped text after the fix.
- `python3 scripts/verify_ai_document_authority.py`: passed.

## Still open

- The owner's review of the drafts and of the canvas, then confirmation of P-07 (dropped), P-08, P-09, P-11, P-13, P-20 and P-22.
- After approval: write the drafts into `docs/`, refresh the canvas copy in `docs/design/canvas/` and its line in [asset-management.md](../agents/asset-management.md).
- Whether to delete the retired map artboards (needs the owner's word).
- A reboot can clear the scratchpad; if the drafts are lost, redo them from this record.

## Next step

- The owner reviews the canvas and the drafts.
