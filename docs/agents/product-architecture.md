# Product architecture

Product behavior boundaries, app/extension ownership, installation and data contracts, and the invariants that must survive any implementation. AGENTS.md links here for product-behavior and data-contract work.

## Current state

- No architecture is chosen and no code exists.
  (source: docs/agents/project-profile.md Unknowns)
- Product behavior is defined by owner decisions D-01…D-05 and, once written, the confirmed R-items in `docs/intent/`.
  (source: docs/research/2026-12-05-market-research.md 决策记录)

## To fill in during the architecture step

- Components (app, any extensions or widgets, backend if any) and what each owns.
- Data contracts: what is stored, where, and in what format (visited places, settings, start point).
- Invariants that must not change without an approved decision (for example location privacy).
- Installation and update path.
