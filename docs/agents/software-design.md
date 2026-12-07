# Software design

Task-to-section engineering guide: how to split functions and modules, add interfaces or backends, assign state and callback ownership, and refactor. AGENTS.md links here for those tasks.

## Current state

- No app code exists and no language or framework is chosen.
  (source: docs/agents/project-profile.md)

## To fill in once code exists

- When to split a function or module, and when not to (avoid cosmetic splits).
- How modules talk to each other; where coupling is allowed.
- Who owns each piece of state and each callback.
- Hot paths (for example card rendering and swipe) and the overhead they must avoid.
- Refactoring rules.
