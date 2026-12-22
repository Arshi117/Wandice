# Current status

Updated: 2026-12-22 (WD-44: doc frontmatter standard, waiting for your sign-off)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-25 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-22 confirmed; P-07 dropped, WD-42) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v1](../architecture/2026-12-10-architecture-v1.md), A-01…A-09 confirmed; A-03, A-08 and A-09 changed by open decisions D-06 and D-08 until architecture v2 is written; the product and design docs already match D-08) → **architecture v2**, then the first real app code.
- Stack: Android only, Kotlin + Jetpack Compose; OpenStreetMap places (Wikimedia Commons photos where linked), with Google as a place source each user switches to with their own key (R-25); no map in the app, a distance slider below the card instead (D-08); Amap and Tencent ruled out (D-06, D-07), so mainland China has only OpenStreetMap and the free sources tested in WD-32; Supabase (Singapore) for login, sync and the place service. Android Studio set up; Supabase project created (Singapore, Free). No app code yet; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval. Private material (weekly reports, interview notes, real-location tests, provider messages, account details) goes to the private repo Wandice-private (WD-29). Left for later at your word: the old reports in public history, and the validation cities and account names in public docs.
- User-level skills (WD-09, WD-33, WD-39): clarify-intent → product-design → system-architecture → build-core, with prototype, fix-prompts, agents-md, git-workflow and init-project. Experiment code stays out of git in the ignored prototypes folder (WD-34); from WD-44 each experiment's conclusion gets its own file (D-11), and new decision docs and progress records start with frontmatter.
- Before a public launch (not needed for the trial with yourself and friends): remind the owner to fill in the 【】 placeholders in the [privacy texts](../legal/privacy-policy.md) (name, email, dates, governing law) (owner, 2026-12-11, WD-28).

## Waiting on you

- WD-43 (architecture v2): in progress on its own branch, whose status says what waits on you.
- WD-44 (doc frontmatter standard): rules and check done; your sign-off, and whether to backfill frontmatter into the 49 older docs ([record](2026-12-22-wd44-doc-frontmatter.md)). At most 3 tasks may be open at a time.

## Next steps

1. Architecture v2, as a new task (WD-38 closed with its draft unwritten; its record lists what the draft held): a swappable place-data interface, free sources by default and Google with each user's own key, no map (D-08). Then build the place service and the first real card; choose the Q-33 haptics.
2. Before the trial: test Supabase from mainland China.
3. Run user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-42 Design for D-08: distance slider, no map page](2026-12-19-wd42-no-map-design.md)
- [WD-41 Fix doc drift: R-25 map, profile and status](2026-12-18-wd41-doc-drift-fix.md)
- [WD-40 Decisions on main the same day, and truth checks](2026-12-18-wd40-decision-truth-checks.md)
- [WD-39 Skills from the instructor's refactor](2026-12-18-wd39-instructor-skills.md)
- [WD-38 Architecture v2 (closed with the draft unwritten)](2026-12-17-wd38-architecture-v2.md)
