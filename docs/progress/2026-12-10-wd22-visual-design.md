# WD-22 · Visual design: colours, type, icons

- Date: 2026-12-10
- Status: done (owner sign-off, 2026-12-10).
- Owner sign-off: "完成" (2026-12-10).

## What was done

- The visited mark, the "don't roll places I've visited" toggle and the visited list moved to a later version; the product and intent docs say so, and the owner confirmed the changed items (commits `c7adddf`, `0d89a2b`).
- Two user-switchable colour styles, A 地中海 (default) and B 复古旅行海报, chosen from four drawn directions; one shared one-line icon set; the final app icon (`docs/assets/icons/`). Written to [themes.md](../design/themes.md) and [DESIGN.md](../../DESIGN.md); R-24, P-11 and P-21 confirmed (commits `06343b2`, `998c543`).
- On the [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) canvas:
  - Every v1 artboard restyled in style A with the one-line icons (commit `4cc8eeb` notes it in themes.md).
  - Style B: the two style sheets now show today's card and map screens, and a new row "配色 B · 复古旅行海报：关键页面" has the card, map, Me and liked screens in style B.
  - Revised through the owner's canvas comments, each answered in its thread:
    - A new "扩大范围" icon that reads without words (a circle with an arrow pushing out of its edge; the owner picked option 1 of 3).
    - Backgrounds blend in: no filled discs or contrasting blocks behind icons, pictures or panels; icons are line drawings with a soft halo where needed.
    - The category moved from the map page to the card page, as an icon just above "我的"; pressing it turns it into a quarter wheel and sliding picks a category (a working prototype the owner tried and approved: "确实是我想要的"). A second prototype shows ten example categories on a large wheel that turns when the finger holds near an end of the arc; the owner asked for a slower speed, which was halved and approved ("合适").
    - The swipe down to the map starts in a strip just above the card, below the status bar.
    - Double-tap like works in the prototype; the heart is solid red, un-liking shows a dashed white heart (the owner tested it: "正常").
  - The three category boards moved to the card-page row.
- Owner-approved drafts written (owner: "批准，写入"): [product doc](../product/2026-12-10-product-v1.md) (P-07, P-10, P-11, P-17 changed, section 11), [DESIGN.md](../../DESIGN.md) (backgrounds blend in), [themes.md](../design/themes.md) (icons without background, red like heart, the expand icon, style B key screens), [surface contracts](../design/surface-contracts.md) (the category wheel on the card page, the swipe strip, the heart, wheel haptics proposed).
- Owner confirmation, 2026-12-10: "只确认，继续改", the answer to a question that named the items as "确认 P-07、P-10、P-11、P-17" and asked whether to also mark WD-22 done. P-07, P-10, P-11 and P-17 are confirmed; WD-22 stays open.
- Category icons drawn in our own one-line style and added to the icon board (owner: "这些图标是不是也应该要自己设计一下"): 早餐 a steaming cup, 午餐 a bowl with chopsticks, 晚餐 plate, fork and knife under a moon, 耍起 a figure leaping toward the viewer, 全部 the 2×2 grid; five example icons for later categories. "景点" became "耍起" and "随便" became "全部" on the wheel. 耍起 went through four drawings (Ferris wheel, upright jump, star jump, arched curved jump higher off the ground) until the owner accepted it ("行"). A die drawn for 随便 was dropped (owner: "这个不要").
- Owner-approved drafts written (owner: "写入"): R-07 in [intent v2](../intent/2026-12-08-intent-v2.md) and P-10 (section 12) in the [product doc](../product/2026-12-10-product-v1.md) use the new category names, 耍起 covering every place to have fun (owner: "范围会变大…都算去玩的地方"); [themes.md](../design/themes.md) describes the category icons. Owner confirmation, 2026-12-10: "确认，确认都可以", the answer to a list that asked for "确认 P-10、R-07".
- Promo pages: "避开去过的" removed from `wandice-promo` and `wandice-promo-overview` and their PNGs re-rendered (owner: "从第一版里删去"); the asset registry updated.

## Problems met

- Problem: an inline Python edit opened the icon script for writing with an invalid argument, which emptied the script before failing.
  - Status: solved
  - How it was solved: the script was rewritten from the session's own copy; edits now go through the file tools.
  - Ask the instructor: no
- Problem: rerunning the icon script added the category rows to the icon board a second time.
  - Status: solved
  - How it was solved: the duplicate rows were removed before publishing, and the script now replaces earlier rows instead of adding.
  - Ask the instructor: no
- Problem: the style-A restyle script dropped the double-tap heart's position on the "双击喜欢" board, so the heart sat in the board's corner; the owner noticed it ("你这卡片双击了也没弹出来").
  - Status: solved
  - How it was solved: the heart was put back over the card, and the board was made a working prototype so the double-tap can be tried in Play.
  - Ask the instructor: no
- Problem: comments were misread twice: the swipe-down strip was first drawn at the bottom of the screen, and the category picker was first drawn as tap-to-open instead of press-and-slide.
  - Status: solved
  - How it was solved: redrawn after the owner's follow-up comments; for interactions, a working prototype now replaces a static drawing so the owner can try the feel.
  - Ask the instructor: no
- Problem: the agent cannot press or slide on the canvas itself, so interactions could only be checked as static renders.
  - Status: solved
  - How it was solved: positions were checked with headless Edge renders with the values filled in, and the owner tried the prototypes in Play.
  - Ask the instructor: no
- Problem: the owner moved boards on the canvas while changes were being prepared, so a publish could have overwritten the move.
  - Status: solved
  - How it was solved: before each publish the live files were listed and compared with the local copy; the changed canvas index was taken over and only then edited.
  - Ask the instructor: no
- Problem: a reply in a canvas thread cited a placeholder "P-xx" instead of the item ID.
  - Status: solved
  - How it was solved: a follow-up in the same thread named P-10 and the doc line.
  - Ask the instructor: no
- Problem: PowerShell's `Out-File` wrote a byte-order mark into a Python script, which then failed with a syntax error.
  - Status: solved
  - How it was solved: the mark was stripped; scripts are written with the file tools or Python instead.
  - Ask the instructor: no

## Evidence / checks

- Headless Edge renders of the changed boards (style sheets, style-B screens, the category wheel, Card-Liked) looked as intended.
- The owner tried the three prototypes in Play: press-and-slide category, the turning wheel and its speed, and double-tap like.
- `python3 scripts/verify_ai_document_authority.py`: "ok: 102 reference(s) checked in 11 file(s)".
- Not checked: the interactions on a real phone (no platform chosen).

## Still open

- Motion beyond the heart and the wheel, and whether a style follows dark mode (themes.md, Open).
- Haptics for the wheel and the like are proposals until Q-16 and Q-33.
- The category boards keep their old file names (`Map-Category…`); renaming them would delete files on the canvas, so it waits for the owner.
- Style B is drawn for the key screens only; the other states follow the same rules.

## Next step

- The owner decides whether WD-22 is done; then the architecture step (Q-16, Q-17, Q-20, Q-22).
