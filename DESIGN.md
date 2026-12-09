# Wandice design rules (visual and interaction)

This file owns the visual and interaction rules: what the UI looks like, how it is operated, and what counts as done. What the product does and does not do is owned by `docs/intent/` and `docs/product/`.

- Status: **draft**. The items under "Settled" all come from owner decisions; the rest are undecided.
- How to update: every rule names its source (decision ID D-xx or requirement ID R-xx). A rule without a source goes under "Open".
- Details: each surface's layout, states and gestures are in [docs/design/surface-contracts.md](docs/design/surface-contracts.md); read only the section you touch. When a topic below gets settled content of its own, split it into a file under `docs/design/` and link it here.

## Standing rule

- Every new or changed interaction, surface or gesture states its feedback (haptics, sound, motion), even when the request does not mention it. Until the vocabulary below is settled, write the proposed feedback under "Open" for the owner to decide. (source: AGENTS.md design route before WD-16)

## Settled

- The result is shown as a card, one at a time. (source: D-01)
- The card uses a photo of the place as background, with an introduction, distance and rating. (source: D-01)
- No buttons on the card; swiping the card moves to the next random place. (source: D-01)
- The v1 UI is Chinese only. (source: D-03)

## Open

- The card has no buttons, so which gesture or method marks a place "visited". (source: D-02, open)
- Whether the "don't roll places I've visited" toggle defaults on or off. (source: D-02, open; decided in the product doc)
- The dice-roll action and animation.
- Where the start point and category are set.
- Colors, type, icons, motion.

### Open: needs the platform choice first (Q-16)

- Feedback: the hardware capability map per target platform (vibration patterns, sound, motion); the feedback vocabulary (which event gets which feedback: roll, card reveal, swipe, mark as visited); when feedback is off (silent mode, accessibility settings).
- Design research: the steps for new sensory direction (question → references → options with evidence → owner decision → this file updated), where research notes are kept, and which design skill is used (one invocation per question, not a whole-catalog sweep).
- Design tools: the tool per job (wireframes, mockups, prototypes, icons), where its source files live, and how exports are registered in [asset-management.md](docs/agents/asset-management.md). Existing visual drafts are self-contained HTML pages with PNG renders in `docs/assets/promo/`.

(source: the WD-16 merge of feedback-design.md, design-research-workflow.md and design-toolchain.md, which held only these open items)
