# Current status

Updated: 2026-12-11 (WD-24 architecture: OpenStreetMap abroad)

This records only the present, not history: at the end of a task, rewrite the affected lines instead of appending. Finished tasks are in the [task index](../plans/task-index.md) and their progress records.

## Where we are

- Research ✓ → intent doc ✓ ([v2](../intent/2026-12-08-intent-v2.md), R-01…R-24 confirmed) → product doc ✓ ([v1](../product/2026-12-10-product-v1.md), P-01…P-21 confirmed) → wireframes ✓ (WD-21, [canvas](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o); source copy in `docs/design/canvas/`, WD-25) → visual design ✓ (WD-22: [themes](../design/themes.md)) → architecture ✓ ([v1](../architecture/2026-12-10-architecture-v1.md), A-01…A-09 confirmed) → **first test app**.
- Stack: Android only, Kotlin + Jetpack Compose; Amap in mainland China; OpenStreetMap places (Wikimedia Commons photos where linked) and a MapLibre + OpenFreeMap map elsewhere (Google and Tripadvisor cost money, so not in v1); Supabase (Singapore) for login, sync and the place service. Android Studio installed (SDK downloading); Amap personal account certified; Supabase project created (Singapore, Free). No code yet; user validation not done.
- The repo is the public GitHub repo [Arshi117/Wandice](https://github.com/Arshi117/Wandice); `main` is pushed when you declare a task done; any other push needs your approval.
- Requirements are clarified with the user-level skill clarify-intent (WD-09). Active: WD-24 (architecture, branch `claude/wd-24-architecture`, waiting for sign-off).

## Waiting on you

- WD-24: keep changing, or done.
- Android Studio's first-run setup (Standard; accept the SDK licences).

## Next steps

1. Build the throwaway test app (Amap's official map with our pin and circle, one Amap nearby search, one swipeable card); check the three items in architecture v1 section 5.
2. Before the trial: confirm Amap's terms for a free personal app; test Supabase from mainland China.
3. Run user interviews and manual draws with the WD-02 [interview questions](../research/2026-12-07-interview-attitude-questions.md); results may change R items (especially H2, "one at a time").

## Recent progress records

At most 5, newest first; the full list is in the task index.

- [WD-24 Architecture](2026-12-11-wd24-architecture.md)
- [WD-25 Design canvas source copy](2026-12-10-wd25-canvas-source.md)
- [WD-23 Remove stale worktree item from current status](2026-12-10-wd23-clear-worktree-item.md)
- [WD-22 Visual design](2026-12-10-wd22-visual-design.md)
- [WD-21 Low-fidelity design drafts](2026-12-10-wd21-figma-wireframes.md)
