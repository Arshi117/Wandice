# WD-31 · Replace Amap in mainland China

- Date: 2026-12-11
- Status: done (closed at the owner's word; the mainland replacement stays open: decision log D-06, D-07).
- Owner sign-off: "把这些任务标记成完成，合并到main，并且删除分支" (2026-12-18, WD-40 session).

## What was done

- Background: architecture v1 (A-03, A-08) uses Amap for place data and the map in mainland China, with the licence for a free personal app unconfirmed. The owner filed an Amap ticket (WD-28) and then talked with Amap support (2026-12-11).
- Amap's answer, in short: the personal free quota covers only personal academic research and course submissions, not anything released to others; Amap checks callers by IP; calls from outside mainland China must go through a paid, compliant service, since Amap data falls under China's national security law. The developer works from outside mainland China, so even development calls count. The free route is closed; the options left are the overseas service (from ¥12,000) or the licence (¥50,000 a year).
- Owner decision: "不能用高德" (2026-12-11). Amap is dropped for v1.
- Options looked at so far (2026-12-11):
  - Tencent 腾讯位置服务: its licence duty is written for companies and organisations; a personal developer is "个人学习、非企业或组织使用"; personal place search about 200 a day. No photo, rating or cost fields (A-03 table). Not yet asked whether a developer outside mainland China may call it.
  - Baidu 百度: free only for non-commercial use; its licence is sold to companies only. Dropped.
  - OpenStreetMap in mainland China: no licence question, but sparse. Central Guilin (latitude 25.24–25.32, longitude 110.26–110.33, one public Overpass query): 137 food places (54 with a Chinese name, 0 photo links, 10 with hours) and 110 places to go (30 Chinese names, 14 photo links, 7 with hours), against 3,173 food places in a similar Kuala Lumpur area. Wikimedia photos are reported blocked in mainland China.

- Owner decision: no Tencent either, and no question to Tencent ("这个就不问了，我们不用腾讯", 2026-12-12). With Amap, Baidu and Tencent out, mainland China has no licensed Chinese map source in v1; what is left is OpenStreetMap, with the extra free sources tested in WD-32. The architecture revision waits for WD-30 and WD-32.

## Problems met

- Problem: Amap's free personal quota does not cover this app, and calls from outside mainland China must be paid.
  - Status: open
  - How it was solved: owner dropped Amap; the replacement is being chosen.
  - Ask the instructor: no

## Evidence / checks

- Amap: the owner's chat with Amap support, 2026-12-11 (summary above, without the agent's name; the owner chose the public repo for this summary, "公开仓库", 2026-12-11; the chat itself is not in either repo).
- Tencent terms: [个人与企业开发者](https://lbs.qq.com/faq/accountQuota/faqEnterprise), [商业授权常见问题](https://lbs.qq.com/faq/authorizationFaq), read 2026-12-11.
- Baidu: [技术服务授权](https://lbs.baidu.com/cashier/auth).

## Still open

- Draft the architecture revision for the owner's review once WD-30 and WD-32 are settled: mainland China on OpenStreetMap (A-03, A-04, A-05), the map in mainland China (A-08), liked places, and photos served through our place service because Wikimedia is reported blocked in mainland China.
- Amap leftovers to retire after the revision: the Amap SDK in the privacy texts (WD-27), the Amap credit in the surface contracts and canvas, the WD-26 test app, the Amap key in the Amap console and in the local `local.properties`.

## Next step

Draft the architecture revision after WD-30 and WD-32.
