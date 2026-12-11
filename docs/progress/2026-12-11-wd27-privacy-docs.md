# WD-27 Privacy policy, user agreement and in-app privacy notices

Date: 2026-12-11 · Status: done · Branch: `claude/wd-27-privacy-docs`

Owner sign-off: "WD-27 完成" (2026-12-11).

## What was done

- Amap's terms (8.3) and its SDK compliance guide require a privacy policy, a user agreement and a first-launch notice before its SDK runs. At the owner's request ("写"), three drafts were written and approved ("确认，存吧"):
  - [Privacy policy](../legal/privacy-policy.md): what is collected (location, the last 5 start points, liked places, email at login), where it is kept, what each outside service receives (Amap, our place service, OpenStreetMap, OpenFreeMap, Wikimedia Commons, Supabase), cross-border transfer to Singapore, how long data is kept, user rights, minors.
  - [User agreement](../legal/user-agreement.md): a free trial; place facts come from others and may be wrong; no scraping; limits of liability.
  - [In-app notices](../legal/in-app-privacy-notice.md): the first-launch notice and what happens on refusal, the note before the location permission, and separate consent before login because account data is stored in Singapore.
- The Amap facts come from Amap's own pages, read on 2026-12-11: [《高德地图开放平台隐私权政策》](https://lbs.amap.com/pages/privacy/) (updated 2026-09-09) and the SDK compliance guide. They give the provider name 北京高德图强科技有限公司, the fields each SDK collects, and the rule that `updatePrivacyShow` and `updatePrivacyAgree` come before any other SDK call.
- The other facts come from architecture v1 (WD-24, not yet merged: A-03, A-05, A-07, A-08, A-09) and product v1 (P-08, P-13, P-15, P-16).
- [document-governance.md](../agents/document-governance.md) gains a row for `docs/legal/`.

## Problems met

- None.

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: "ok: 111 reference(s) checked in 11 file(s)".
- Not checked: the texts were not reviewed by a lawyer; the OpenFreeMap privacy link was not found and is left as a placeholder.

## Still open

- The owner fills in the 【】 placeholders before the trial: developer name or nickname, contact email, dates, and the governing law in the user agreement.
- Whether the real app uses Amap's location SDK or Android's own location; the privacy policy lists the Amap location SDK only if it is used.
- An account deletion feature: the policy promises it, the product doc has none yet.

## Next step

- Fill in the placeholders, then build the notices into the real app as specified in the in-app notices file.
