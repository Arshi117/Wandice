# WD-42 · Design for D-08: distance slider, no map page

- Date: 2026-12-19 (started 2026-12-18)
- Status: done.
- Owner sign-off: "WD-42 完成" (2026-12-19).

## What was done

- Asked by the owner ("我们的设计稿是不是也得改呀", then "Open a design task"): the design docs and the canvas still described the map page that D-08 removed, and the distance slider D-08 asks for had never been designed.
- The owner's choices (2026-12-18, answered as options): a new distance applies from the next card ("下一张起生效"); the distance number is always shown ("数字一直显示", an exception to DESIGN.md's minimal style); the start point icon sits at the slider's left end ("拉条左端一个定位图标"); "扩大范围" only points to the slider ("只提示去拉拉条").
- Written after the owner approved the drafts and confirmed P-07 (dropped), P-08, P-09, P-11, P-13, P-20 and P-22 ("确认", 2026-12-19, answering "Approve the drafts and confirm the P items?"):
  - [Product doc](../product/2026-12-10-product-v1.md): two pages; P-07 dropped; P-08, P-09, P-11, P-13, P-20, P-22 changed; Q-32 closed; new section 15. The "⚠ Changed by D-08" markers stay on P-07…P-11 with "applied here in WD-42", because D-08 stays open until architecture v2 rewrites A-08 and A-09.
  - [Surface contracts](../design/surface-contracts.md): the Map page section replaced by "Start point and distance"; the card page's swipe strip removed; "扩大范围" pulses the slider; the place source note loses the Google map; slider feedback proposed (deferred with Q-33); the D-06 banner removed, as no Amap line is left.
  - [themes.md](../design/themes.md): map colours removed; the slider's line and thumb take the ink and accent colours.
  - [DESIGN.md](../../DESIGN.md): the minimal-style rule names the band and the always-shown number.
- Canvas [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) updated from version `1797475043-c759` to `1797589454-0d9d`; the repo copy was refreshed on 2026-12-19 ([asset-management.md](../agents/asset-management.md)):
  - New, in the 地图页 row (renamed "起点和距离（WD-42）"): 卡片 · 拖动距离拉条, 卡片 · 搜来的起点, 起点 · 搜索（最近的起点）, 起点 · 输入中, 起点 · 没找到, 卡片 · 正在定位.
  - Changed: 卡片 · 默认 (the band; the swipe-strip note removed), 卡片 · 范围内没有地方 and 卡片 · 都滑完了 ("扩大范围" pulses the slider), 卡片 · 没有定位 (only the outlined start point icon), 卡片 · 海外 · 有照片 (its Amap note), 我的 · 地点来源 and its Google version (no map wording), and three stickies.
  - Deleted at the owner's word ("删", 2026-12-19, canvas version `1797670567-e574`): the seven 地图 artboards and 复古海报 · 地图, first titled "已撤销（D-08）"; the new row moved into their place. Git history (before this commit) and the canvas's older versions still hold them.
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
- Problem: the repo's canvas copy of `Map-Category.dc.html` differed from the live canvas, though the first check (five files only) had found no difference.
  - Status: solved
  - How it was solved: compared every file; the canvas editor had re-saved that board with other tag closings and the same content. Copied the live file.
  - Ask the instructor: no

## Evidence / checks

- Before the deletion, all 66 files of the repo's canvas copy matched the live canvas (sha256, 2026-12-19); after it both hold 58 files, and the new `canvas.json` is the file sent to the canvas. The live version had moved to `1797670123-2dc9` with every project file unchanged: only the canvas type's own files differ.
- Local preview of the 13 changed or new artboards, 2026-12-19: no clipped or overlapping text in the app's own UI. Not checked: how they look on the live canvas.
- `python3 scripts/verify_ai_document_authority.py`: passed.

## Still open

- The privacy policy, user agreement and in-app notice in `docs/legal/` still describe a map page, Amap and OpenFreeMap. They carry the D-06 banner but nothing for D-08; rewrite them once architecture v2 settles the list of services.
- Most card artboards drawn before WD-42 lack the band.

## Next step

- Architecture v2 as a new task (current status, Next steps).
