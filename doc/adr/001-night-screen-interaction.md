# ADR 001: Combined Night Action Overview

## Status
Accepted

## Context
During the night phase of the game, the Game Master (GM) needs to guide players through their turns and record their actions (e.g., Werewolf attacks, Witch cures/poisoning, Seer checks). 
A previous iteration used a rigid step-by-step pager. While this guided the GM, it was too restrictive when:
- The GM wanted to record actions out of the default order.
- The GM needed to check what happened in previous steps easily.
- The GM wanted to undo an action from a few steps back without resetting the whole flow.

## Decision
We will implement a combined layout on the night screen:
1. **Scrollable Overview List:** All active roles for the night will be listed on a single screen in their correct call order.
2. **Inline Actions:** Each role's card will display its available actions (e.g. "Attack", "Heal", "Protect", "See") with player selection dropdowns and an "Execute" button.
3. **Global Event Log & Undo:** At the bottom of the screen, we will show a list of already executed actions for the current night, accompanied by a prominent "Undo" button to quickly revert the last logged event.

## Consequences
- **Pros:** High flexibility for the GM; easy to see the current state of the night at a glance; simple to undo mistakes.
- **Cons:** The screen might become crowded if there are many active roles (mitigated by using clear card boundaries and collapsible details if necessary).
