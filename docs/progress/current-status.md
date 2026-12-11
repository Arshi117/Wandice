# Current status

Updated: 2026-12-11 (WD-30 in progress: OpenStreetMap data checks)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-24 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-21 confirmed) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v1](../architecture/2026-12-10-architecture-v1.md), A-01…A-09 confirmed) → **first real app code**.
- Stack: Android only, Kotlin + Jetpack Compose; Amap in mainland China; OpenStreetMap places (Wikimedia Commons photos where linked) and a MapLibre + OpenFreeMap map elsewhere (Google and Tripadvisor cost money, so not in v1); Supabase (Singapore) for login, sync and the place service. Android Studio set up; Amap personal account certified; Supabase project created (Singapore, Free). The WD-26 Amap test app passed its checks and is throwaway; no app code yet; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval. Private material (weekly reports, interview notes, real-location tests, provider messages, account details) goes to the private repo Wandice-private (WD-29). Left for later at your word: the old reports in public history, and the validation cities and account names in public docs.
- Requirements are clarified with the user-level skill clarify-intent (WD-09). Active task: WD-30, OpenStreetMap data checks ([record](2026-12-11-wd30-osm-checks.md)): food places abroad almost never have a photo; public Overpass servers were slow and failing.
- Not now, at your word (2026-12-11): haptics and sound (Q-33); user interviews and manual draws.
- Before a public launch (not needed for the trial with yourself and friends): remind the owner to fill in the 【】 placeholders in the [privacy texts](../legal/privacy-policy.md) (name, email, dates, governing law) (owner, 2026-12-11, WD-28).

## Waiting on you

- WD-30: sign-off, and three choices in its record under Still open (memorials in 耍起, which place-name search, no-photo food cards abroad).

## Next steps

1. Build the place service and the first real card (architecture v1 section 5, step 4), after the WD-30 choices.
2. Before the trial: test Supabase from mainland China; record Amap's answer to the owner's ticket (sent 2026-12-11, 商务咨询 → 商用授权: does a free, open-source app shared with friends count as non-commercial?) in architecture v1 section 6.
3. Later: user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-30 OpenStreetMap data checks](2026-12-11-wd30-osm-checks.md)
- [WD-29 Private repo for weekly reports](2026-12-11-wd29-private-repo.md)
- [WD-28 Defer privacy-text placeholders until launch](2026-12-11-wd28-defer-privacy-placeholders.md)
- [WD-24 Architecture](2026-12-11-wd24-architecture.md)
- [WD-27 Privacy texts](2026-12-11-wd27-privacy-docs.md)
