# WD-08 · Add Q-09 validation cities

- Date: 2026-12-08
- Status: done

## What was done

- The owner answered Q-09: validate in Kuala Lumpur, and in Guilin for a city in China.
- Changed [intent doc v2](../intent/2026-12-08-intent-v2.md): R-10's acceptance now reads "rolls give results in both validation cities, Kuala Lumpur and Guilin", with R-10's requirement itself unchanged; section 7 dropped Q-09 and states that all intent-level questions are answered; added a change-log row.
- Showed the owner a draft first under the draft flow, and wrote it only after the owner said "可以写入" (write it).
- Added the validation cities to the project profile, removed Q-09 from its Unknowns, and updated the current status and task register.

## Problems met

- Opening the draft in the file pane failed because this session wasn't in any window; I gave the draft's path and a summary of the change in chat instead.

## Evidence / checks

- Owner's words: "验收用吉隆坡，国内城市的话用桂林" (validate in Kuala Lumpur, and Guilin for a city in China); "可以写入" (write it).
- `python3 scripts/verify_ai_document_authority.py`: passed (111 references, 16 files).

## Still open

- The v2 in the Claude online doc wasn't updated with this change; the repo file is authoritative.
- The product doc questions (Q-10…Q-15, Q-18, Q-19, Q-23) and architecture step questions (Q-16, Q-17, Q-20, Q-22) are still open.

## Next step

Choose step 3, the product doc (interaction details), or the architecture step (platforms, data sources, accounts and cloud storage).
