# Current status

Updated: 2026-12-18 (WD-40: owner decisions go to `main` the same day in the [decision log](../plans/decision-log.md); stale Amap (D-06) and map (D-08) facts flagged)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-25 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-22 confirmed) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v1](../architecture/2026-12-10-architecture-v1.md), A-01…A-09 confirmed; A-03, A-08, A-09 and P-07…P-09, P-11 changed by open decisions D-06 and D-08, revision in WD-38) → **first real app code**.
- Stack: Android only, Kotlin + Jetpack Compose; OpenStreetMap places (Wikimedia Commons photos where linked), with Google as a place source each user switches to with their own key (R-25); no map in the app, a distance slider below the card instead (D-08); Amap and Tencent ruled out (D-06, D-07), so mainland China has only OpenStreetMap and the free sources tested in WD-32; Supabase (Singapore) for login, sync and the place service. Android Studio set up; Supabase project created (Singapore, Free). No app code yet; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval. Private material (weekly reports, interview notes, real-location tests, provider messages, account details) goes to the private repo Wandice-private (WD-29). Left for later at your word: the old reports in public history, and the validation cities and account names in public docs.
- User-level skills (WD-09, WD-33): clarify-intent → product-design → system-architecture, with prototype, fix-prompts, agents-md, git-workflow and init-project. Experiment code stays out of git in the ignored prototypes folder (WD-34); the WD-32 branch must untrack its own before it merges.
- Before a public launch (not needed for the trial with yourself and friends): remind the owner to fill in the 【】 placeholders in the [privacy texts](../legal/privacy-policy.md) (name, email, dates, governing law) (owner, 2026-12-11, WD-28).

## Waiting on you

- Tasks in progress (at most 3 may be open; park or finish the rest to start a new one): WD-30 OpenStreetMap checks, WD-31 replace Amap (D-06), WD-32 multi-source test (each since 2026-12-11/15, their records only on their branches); WD-35 market research v2 (claimed, no work); WD-38 architecture v2 (draft under review); WD-39 skills from the instructor's refactor (installed, sign-off); WD-40 this change (sign-off).

## Next steps

1. Architecture v2 (WD-38) for your review: a swappable place-data interface, free sources by default and Google with each user's own key, no map (D-08). Then build the place service and the first real card; choose the Q-33 haptics.
2. Before the trial: test Supabase from mainland China.
3. Run user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-40 Decisions on main the same day, and truth checks](2026-12-18-wd40-decision-truth-checks.md)
- [WD-37 R-07 吃饭 category and switchable place source](2026-12-17-wd37-eat-category.md)
- [WD-36 Spike: the card page with the current data sources](2026-12-17-wd36-card-spike.md)
- [WD-33 init-project skill](2026-12-12-wd33-init-project-skill.md)
- [WD-34 Keep experiment code out of git](2026-12-15-wd34-untrack-prototypes.md)
