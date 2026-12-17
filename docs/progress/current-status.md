# Current status

Updated: 2026-12-17 (WD-37 in progress: R-07 吃饭 / Google meals and R-25 switchable source written, awaiting confirmation)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-24 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-21 confirmed) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v1](../architecture/2026-12-10-architecture-v1.md), A-01…A-09 confirmed) → **first real app code**.
- Stack: Android only, Kotlin + Jetpack Compose; Amap in mainland China; OpenStreetMap places (Wikimedia Commons photos where linked) and a MapLibre + OpenFreeMap map elsewhere (Google and Tripadvisor cost money, so not in v1); Supabase (Singapore) for login, sync and the place service. Android Studio set up; Amap personal account certified; Supabase project created (Singapore, Free). The WD-26 Amap test app passed its checks and is throwaway; no app code yet; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval. Private material (weekly reports, interview notes, real-location tests, provider messages, account details) goes to the private repo Wandice-private (WD-29). Left for later at your word: the old reports in public history, and the validation cities and account names in public docs.
- User-level skills (WD-09, WD-33): clarify-intent → product-design → system-architecture, with prototype, fix-prompts, agents-md, git-workflow and init-project. Experiment code stays out of git in the ignored prototypes folder (WD-34); the WD-32 branch must untrack its own before it merges.
- Before a public launch (not needed for the trial with yourself and friends): remind the owner to fill in the 【】 placeholders in the [privacy texts](../legal/privacy-policy.md) (name, email, dates, governing law) (owner, 2026-12-11, WD-28).

## Waiting on you

- Confirm R-07 (吃饭 with the free source, 早餐/午餐/晚餐 kept for Google) and R-25 (switchable place source), and the P-02, P-10, P-11 and P-22 changes ([WD-37 record](2026-12-17-wd37-eat-category.md)).

## Next steps

1. After confirmation: the 吃饭 icon (Q-37) and the design-draft changes (wheel, 地点来源 setting); then architecture v2 for your review, from the [WD-36 record](2026-12-17-wd36-card-spike.md) (a swappable place-data interface: free sources by default, Google with each user's own key and a Google map as an option; a stricter Overture rule for 耍起). Then build the place service and the first real card; choose the Q-33 haptics.
2. Before the trial: test Supabase from mainland China; record Amap's answer to the owner's ticket (sent 2026-12-11, 商务咨询 → 商用授权: does a free, open-source app shared with friends count as non-commercial?) in architecture v1 section 6.
3. Run user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-37 R-07 吃饭 category and switchable place source](2026-12-17-wd37-eat-category.md)
- [WD-36 Spike: the card page with the current data sources](2026-12-17-wd36-card-spike.md)
- [WD-33 init-project skill](2026-12-12-wd33-init-project-skill.md)
- [WD-34 Keep experiment code out of git](2026-12-15-wd34-untrack-prototypes.md)
- [WD-29 Private repo for weekly reports](2026-12-11-wd29-private-repo.md)
