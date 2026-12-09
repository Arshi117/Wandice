# Wandice design rules (visual and interaction)

This file owns the visual and interaction rules: what the UI looks like, how it is operated, and what counts as done. What the product does and does not do is owned by `docs/intent/` and `docs/product/`.

- Status: **draft**. The items under "Settled" all come from owner decisions; the rest are undecided.
- How to update: every rule names its source (decision ID D-xx or requirement ID R-xx). A rule without a source goes under "Open".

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
