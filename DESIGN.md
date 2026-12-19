# Wandice design rules (visual and interaction)

This file owns the visual and interaction rules: what the UI looks like, how it is operated, and what counts as done. What the product does and does not do is owned by `docs/intent/` and `docs/product/`.

- Status: **draft**. The items under "Settled" all come from owner decisions; the rest are undecided.
- How to update: every rule names its source (decision ID D-xx or requirement ID R-xx). A rule without a source goes under "Open".
- Details: each surface's layout, states and gestures are in [docs/design/surface-contracts.md](docs/design/surface-contracts.md); read only the section you touch. When a topic below gets settled content of its own, split it into a file under `docs/design/` and link it here.

## Standing rule

- Every new or changed interaction, surface or gesture states its feedback (haptics, sound, motion), even when the request does not mention it. Until the vocabulary below is settled, write the proposed feedback under "Open" for the owner to decide. (source: AGENTS.md design route before WD-16)

## Settled

- The result is shown as a card, one at a time; the card itself is specified in surface-contracts.md, Place card. (source: D-01)
- The v1 UI is Chinese only. (source: D-03)
- Minimal style: as little text as possible; controls are small custom icons, never rows of text tags or labelled buttons; the card page shows only the card and, below it, the start point and distance band (D-08). The distance number next to the slider is always shown, an exception the owner chose. (source: owner answers to Q-29 and Q-10, 2026-12-10, WD-20; band and number: D-08, owner WD-42)
- Text on pictures: text sits straight on the photo or illustration with no box or panel behind it, and its colour adapts to the background (white with a soft shadow on photos, dark on light art); icons on pictures are see-through and adapt the same way. (source: owner canvas comments, WD-21)
- Backgrounds blend in: unless the owner asks otherwise for a given design, every background adapts to and merges with what lies behind it; no block of contrasting colour is used as a picture's or a control's background. Icons are the line drawing alone, with no filled disc or tile behind them; where they sit on a busy picture, a soft halo in the page's ground colour keeps them readable. (source: owner canvas comment, 2026-12-10, WD-22)
- Place names are never cut off: one line at the default size; if it does not fit, shrink down to a minimum size; if it still does not fit, put the translated name on a second line. The original and translated names are separated by a space, never brackets. (source: owner canvas comments, WD-21; R-21)
- Design tool: the Claude design canvas (a private claude.ai artifact the owner can edit and comment on). Figma was chosen first (WD-20) but the owner's Figma Starter plan allows only a few MCP calls a month, so drafts moved to the Claude canvas; Figma can return if the plan is upgraded. Design drafts start once the product doc is written and come before the architecture step (course order: product doc → design drafts → architecture → code); they cover every state of each surface (empty, loading, error, no permission, long text), and platform-specific details are adjusted after the platform choice (Q-16). (source: owner decisions, 2026-12-10, WD-20 and WD-21)
- Colour styles: two, user-switchable in "显示": A 地中海 (default) and B 复古旅行海报, with a travel-magazine feel; a switch changes colours, name fonts and photo frames together; the icons stay the same. Values and rules are in [docs/design/themes.md](docs/design/themes.md). (source: owner decisions, 2026-12-10, WD-22; R-24)
- Icons: one in-app set in a one-line drawing style, the same in both colour styles; the app icon is final. Details and files are in [themes.md](docs/design/themes.md), Icons. (source: owner decisions, 2026-12-10, WD-22)
- Design files: [Wandice v1 wireframes](https://claude.ai/artifact/Kt9QHPNDzHkE8sT3of2D4o), low fidelity, one artboard per state in [surface contracts](docs/design/surface-contracts.md). (source: WD-21) A copy of its source files is kept in `docs/design/canvas/`, registered in [asset-management.md](docs/agents/asset-management.md), Design canvas copy. (source: owner, 2026-12-10, WD-25)

## Open

- Motion, dark mode, and restyling every artboard: open items in [themes.md](docs/design/themes.md).
- Per-surface open questions (marking "visited", the dice roll, start point and category, the visited toggle) are listed under each surface in surface-contracts.md.

### Open: needs the platform choice first (Q-16)

- Feedback: the hardware capability map per target platform (vibration patterns, sound, motion); the feedback vocabulary (which event gets which feedback: roll, card reveal, swipe, mark as visited); when feedback is off (silent mode, accessibility settings).
- Design research: the steps for new sensory direction (question → references → options with evidence → owner decision → this file updated), where research notes are kept, and which design skill is used (one invocation per question, not a whole-catalog sweep).
- Design tools: the Claude design canvas is settled (above); its source copy is registered (above); still open is the tool for icons and prototypes. Existing visual drafts are self-contained HTML pages with PNG renders in `docs/assets/promo/`.

(source: the WD-16 merge of feedback-design.md, design-research-workflow.md and design-toolchain.md, which held only these open items)
