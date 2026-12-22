---
type: progress
status: done
date: 2026-12-22
task: WD-43
scope: Architecture v2 written and accepted: live places from OpenStreetMap and Overture, Google login only
topics: [architecture, place-source, login]
---

# WD-43 · Architecture v2: swappable place source, no map

- Date: 2026-12-22 (started 2026-12-19)
- Status: done.
- Owner sign-off: "WD-43 完成" (2026-12-22).

## What was done

- Asked by the owner: "开始架构 v2". Wrote [architecture v2](../architecture/2026-12-19-architecture-v2.md) in four drafts; the owner approved the fourth on 2026-12-22 ("批准并写入", answering "检查完可以批准吗？" after an outline of every decision). Accepted: A-01…A-10, A-12, A-13; A-11 withdrawn.
- How the drafts changed at the owner's word:
  - Draft 1 packed places into the app for chosen cities. Owner: "不行，不要打包", "不能立即出吗".
  - Draft 2: the phone reads places live from OpenFreeMap's public map tiles (OpenStreetMap data), so the first card comes in under a second anywhere; Overture dropped.
  - Draft 3: login by Google only (D-10, "这俩就不用了" about QQ and WeChat); Q-48 ("可以"), Q-50 ("可以") and Q-51 ("不用，我们没收集数据") answered.
  - Draft 4: both sources stay ("俩个数据源我们都要"); OpenStreetMap shows first and Overture's places join in the background through our service ("先显示OpenFreeMap的，然后Overture的在后台加载就行，加载完后，就变成俩个数据源的图片一起随机显示").
  - Earlier answers kept: Q-43, Q-44, Q-46 ("ok"), Q-45 ("不打包"), Q-49 ("要").
- Owner decisions recorded on `main` during the task: D-09 (2026-12-19, "国外就是google账号，国内就是微信，qq") and D-10 (2026-12-22, "这俩就不用了").
- On landing: [architecture v1](../architecture/2026-12-10-architecture-v1.md) marked superseded; D-06…D-10 set to applied in the [decision log](../plans/decision-log.md); the four obsolete "Changed by D-08" markers removed from the [product doc](../product/2026-12-10-product-v1.md); [AGENTS.md](../../AGENTS.md) routes to v2; [project profile](../agents/project-profile.md) Stack and Unknowns updated.

## Problems met

- Problem: packed places were refused, and live Overpass queries take 12–56 s.
  - Status: solved
  - How it was solved: measured OpenFreeMap's public tiles from the owner's PC: a whole 3 km range in 0.1–1.5 s in six cities, with nearly the same OpenStreetMap places as a direct query; Nominatim's lookup by ID adds opening hours.
  - Ask the instructor: no
- Problem: Overture has no fast tiles for apps; its preview tiles cost 39 MB for 3 km of Kuala Lumpur.
  - Status: solved in the design, not yet built
  - How it was solved: our service reads them and keeps only named 吃饭 and 耍起 places: 378 KB compressed for Kuala Lumpur, stored for the month per map square. Whether the biggest square fits Supabase's 2 s of computing is tested in build step 3.
  - Ask the instructor: no
- Problem: WeChat login needs a certified company, QQ login the owner's ID card and a face check.
  - Status: solved
  - How it was solved: the owner dropped both (D-10); friends in mainland China use the app without login.
  - Ask the instructor: no
- Problem: the document-authority check could not hold D-08 applied in the product doc but open for A-08 and A-09 (from WD-42).
  - Status: solved
  - How it was solved: v2 rewrites A-08 and A-09, so D-08 is applied everywhere and its markers are gone.
  - Ask the instructor: no

- Problem: merging into `main` after sign-off conflicted with WD-44 and WD-45 (decision log, task index, current status), and their new frontmatter rule failed v2 and this record.
  - Status: solved
  - How it was solved: stopped and asked; at the owner's word ("按建议处理", 2026-12-22) merged `main` into the task branch keeping both sides' rows, added frontmatter to both new files, and dropped the Google Cloud project's name from v2 A-07 (asked as possibly private; the project profile still names it, unchanged).
  - Ask the instructor: no

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: ok (2026-12-22, after the landing edits).
- Measurements (owner's PC, fast connection, 2026-12-19 and 22): OpenFreeMap tile times and place counts, Nominatim lookup (120 of 120 found), Overture tile sizes and filtered sizes; all in v2 section 1. Throwaway scripts stayed in the session scratchpad, outside git.
- Not checked: reachability from mainland China, tile speed on a phone or mobile data, Supabase function limits in TypeScript, WeChat's and QQ's own sign-up pages.

## Still open

- Reachability of OpenFreeMap and Supabase from mainland China (v2 section 6), before friends get the app.
- Drafts that follow v2, each for the owner: product v1 (P-08, P-18, P-22), the canvas state "起点 · 输入中", the legal texts (remove Amap, the map and the email code; add OpenFreeMap, Overture, the Google source and Google login).

## Next step

- After sign-off: the first real app code (v2 build order: scaffold and check command, then the draw engine and the first real card).
