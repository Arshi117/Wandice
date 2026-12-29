# Current status

Updated: 2026-12-29 (WD-46: all five steps built, waiting for your sign-off)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-25 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-22 confirmed; P-07 dropped, WD-42) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v2](../architecture/2026-12-19-architecture-v2.md), A-01…A-10, A-12, A-13 accepted 2026-12-22; A-11 withdrawn; D-06…D-10 applied) → **the first real app code** (WD-46, in progress).
- Stack: Android only, Kotlin + Jetpack Compose; free places from OpenStreetMap, loaded live by the phone from OpenFreeMap's tiles, with Overture's places joining in the background through our service; Google as a place source each user switches to with their own key (R-25); no map in the app (D-08); a Supabase function (Singapore) for Overture, opening hours, photos and place-name search; login by Google account only (D-10). Amap and Tencent ruled out (D-06, D-07). Android Studio set up; Supabase project created (Singapore, Free). The app shows real places near the phone, or from 119 cities around the world without a location, swiped one by one, on the emulator only; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval. Private material (weekly reports, interview notes, real-location tests, provider messages, account details) goes to the private repo Wandice-private (WD-29). Left for later at your word: the old reports in public history, and the validation cities and account names in public docs.
- User-level skills (WD-09, WD-33, WD-39): clarify-intent → product-design → system-architecture → build-core, with prototype, fix-prompts, agents-md, git-workflow and init-project. Experiment code stays out of git in the ignored prototypes folder (WD-34); from WD-44 each experiment's conclusion gets its own file (D-11), and new decision docs and progress records start with frontmatter.
- Before a public launch (not needed for the trial with yourself and friends): remind the owner to fill in the 【】 placeholders in the [privacy texts](../legal/privacy-policy.md) (name, email, dates, governing law) (owner, 2026-12-11, WD-28).

## Waiting on you

- WD-46 First real card: all five steps are built (app scaffold, real cards from live tiles, swiping, current location or the world, distance slider; [plan](../plans/2026-12-22-wd46-first-real-card.md)). Try it and say whether it is done.

## Next steps

1. First real app code (architecture v2 build order): WD-46 is built and waits for your sign-off. Drafts that follow v2: product v1 (P-08, P-18, P-22), the canvas state "起点 · 输入中", the legal texts.
2. Before the trial: someone in mainland China opens OpenFreeMap's tile address and our Supabase address on a phone without a VPN (architecture v2 section 6).
3. Run user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-43 Architecture v2: swappable place source, no map](2026-12-22-wd43-architecture-v2.md)
- [WD-45 No frontmatter backfill for finished docs](2026-12-22-wd45-no-frontmatter-backfill.md)
- [WD-44 Doc frontmatter standard](2026-12-22-wd44-doc-frontmatter.md)
- [WD-42 Design for D-08: distance slider, no map page](2026-12-19-wd42-no-map-design.md)
- [WD-41 Fix doc drift: R-25 map, profile and status](2026-12-18-wd41-doc-drift-fix.md)
