# Colour styles (themes)

v1 has two colour styles. The user switches between them on the Me page's "显示" page; switching changes the whole style at once on every page. The direction is "a travel magazine feel" (owner, WD-22). Every surface is designed in both styles.

- Status: **draft**. Drawn on the [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o) canvas as "配色 A" and "配色 B" (WD-22). Every v1 artboard is drawn in style A; style B has its key screens (card, map, Me, liked) in the row "配色 B · 复古旅行海报：关键页面" and the "显示" page. (source: owner decisions, 2026-12-10, WD-22; R-24, P-21)

## What a style changes

Colours, the font for place names and titles, the card's corners and frame, and the look of the map. Layout, gestures, text, the icons and the photo itself do not change. Body text is Noto Sans SC (思源黑体) in both styles. (source: owner, WD-22: "整套风格")

## A · 地中海 (default)

A summer travel magazine cover: limewash white walls, Aegean blue, terracotta roofs.

| Role | Name | Value | Used for |
|---|---|---|---|
| Ground | 石灰白 | `#F5EFE3` | page background, map land |
| Ink | 海军蓝 | `#14264A` | text, map buttons |
| Sea | 爱琴海蓝 | `#1F5AA6` | links; map water uses the lighter `#8FB8E0` |
| Accent | 陶土橙 | `#C9562F` | range circle, the pin's centre, like |
| Touch | 柠檬黄 | `#F2C641` | small accents only |

- Place names and titles: Playfair Display 800 for Latin, Noto Serif SC 800 (思源宋体) for Chinese.
- Card: corners 20 px, soft shadow, no frame.

## B · 复古旅行海报

An old railway-station travel poster: paper beige, flat teal and coral; the photo has a white margin as if printed on the poster.

| Role | Name | Value | Used for |
|---|---|---|---|
| Ground | 海报纸 | `#EBDCC2` | page background; map land uses `#EFE3CB` |
| Ink | 墨蓝 | `#1C2B3A` | text |
| Main | 青绿 | `#2C7D83` | map buttons; map water uses `#7FB5B5` |
| Accent | 珊瑚橙 | `#E4643F` | range circle, the pin's centre, like |
| Touch | 芥末黄 | `#DDA236` | small accents only |
| Margin | 纸白 | `#FFF8EC` | the photo's 8 px frame |

- Place names and titles: Abril Fatface for Latin, ZCOOL QingKe HuangYou (站酷庆科黄油体) for Chinese.
- Card: corners 4 px, an 8 px paper-white frame, a hard offset shadow.

## Rules for both

- Text on photos stays white with a soft shadow, and icons on photos stay see-through, in both styles (DESIGN.md, text on pictures).
- Icons on the page and map have no filled background in either style: the line drawing alone, with a soft halo in the style's ground colour where needed (DESIGN.md, backgrounds blend in). (source: owner, 2026-12-10, WD-22)
- The like heart is solid red `#E5484D` in both styles; un-liking shows a dashed white heart. (source: owner, 2026-12-10, WD-22; P-17)
- Place names follow DESIGN.md's name rule; Abril Fatface runs wide, so B's default name size is 1 px smaller than A's.
- All fonts above are from Google Fonts under the SIL Open Font License; they are bundled with the app and registered as assets when the platform is chosen (Q-16).

## Icons (the same in both styles)

- One in-app icon set, the same in both colour styles. (source: owner, 2026-12-10, WD-22)
- Style: one-line drawing, after Picasso's single-line sketches: loose hand-drawn lines on a 24 px grid in ink `#1B2A3F`, one accent in `#D2603A` per icon, usually a small dot at the top right like a signature. Drawn on the canvas board "图标 · 第二版": 导航, 我的, 搜索, 类别, 回到当前, 喜欢, 关闭, 重来, 扩大范围. (source: owner chose it, 2026-12-10, WD-22)
- 扩大范围 is a circle with an arrow pushing out from its edge ("半径往外推"), so it reads without words. (source: owner picked option 1, 2026-12-10, WD-22)
- The category icon shows the current category: on the card page it is the chosen category's own icon. (source: owner, 2026-12-10, WD-22; P-10)
- Category icons, drawn on "图标 · 第二版" in the same one-line style: 早餐 a steaming cup; 午餐 a bowl with chopsticks; 晚餐 a plate between a fork and a knife under a small moon; 耍起 a figure leaping toward the viewer, body arched, arms and legs flung out in curves, well clear of a short ground line; 全部 the 2×2 grid. (source: owner canvas comments, 2026-12-10, WD-22; R-07)
- 吃饭 (WD-37, Q-37, signed off on the canvas (owner, "确认", 2026-12-17)): a spoon and a fork standing side by side, with the accent dot at the top right; it shows only with the free place source, and the three meal icons only with Google (P-10).
- Five icons for possible later categories (宵夜, 自助餐, 甜品, 酒吧, 公园) are drawn as examples of how the wheel grows; v1 has none of these categories. (source: WD-22)
- The app icon is one for the app, not per colour style, and is final: a thin ink line drawing on white with no colour fills; a realistically proportioned hiker with a large backpack walks away along an S-shaped road, seen from behind and to the left; only a horizon, a faint ridge and a plain circle sun. Files: `docs/assets/icons/app-icon.svg` (source), `app-icon-1024.png` (square, full bleed, for app stores) and `app-icon-rounded-1024.png` (rounded preview). (source: owner, 2026-12-10, WD-22)

## Open

- Motion, and whether a style follows the system's dark mode.

## Not chosen

Round 1: 骰点红, 暗房, 盲盒 (owner: none fitted). Round 2: C 胶片暖调 and D 热带明信片 (owner kept A and B). (WD-22)
