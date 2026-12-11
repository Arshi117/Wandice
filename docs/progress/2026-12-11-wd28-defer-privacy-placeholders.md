# WD-28 · Defer privacy-text placeholders until launch

- Date: 2026-12-11
- Status: done.
- Owner sign-off: "WD-28 完成" (2026-12-11).

## What was done

- Background: [current status](current-status.md) listed filling in the 【】 placeholders of the [privacy texts](../legal/privacy-policy.md) (WD-27) as a step before the trial. The owner moved it to a public launch: "这个等上线之前再补吧，我们目前只是做出来内测给自己和身边人用而已，先记录下来，等打算上线app时再提醒我".
- Current status: the item left Next steps and became a "Before a public launch" line under Where we are, so the reminder comes up when launch is planned. The Amap ticket item now names what is asked (a free, open-source app shared with friends, not in app stores); the draft was given in chat.
- Amap ticket: at the owner's request ("帮我操作") the agent filled it in the Amap console (商务咨询 → 商用授权: title, description, company "个人开发者（无公司）", the wandice-android key); the owner filled in the contact details and submitted it ("已提交", 2026-12-11). The console's FAQ says a natural person gets the free quota only for "个人研究学习目的"; other uses go through a ticket for a paid licence, so Amap may answer that a licence is needed.

## Problems met

- None.

## Evidence / checks

- `python3 scripts/verify_ai_document_authority.py`: passed (114 references in 11 files).

## Still open

- Amap's answer to the ticket (reply promised within one working day) goes into architecture v1 section 6 (the Amap licence risk).

## Next step

Build the place service and the first real card (architecture v1 section 5, step 4).
