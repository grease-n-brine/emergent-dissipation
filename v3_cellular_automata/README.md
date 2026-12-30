# Cellular Automata, Information Loss, and Persistent Structure

> **Project Status: Under Development.** V3 uses classical cellular automata as reference systems for the broader study of local rules, information loss, and persistent structure.

The research question is how local state transitions, update schedules, boundaries, and external input or loss shape the persistence and organization of patterns. The current modules provide baseline automata and visual tools.


## Reference Models

| Module | Model | Local transition rule |
|---|---|---|
| [life]| Conway's Game of Life and B/S life-like rules. | Binary 2D state, Moore neighborhood, synchronous update. |
| [elementary]| Wolfram's 256 elementary rules. | Binary 1D state, nearest-neighbor triplet, synchronous update. |
| [briansbrain] | Three-state excitable cellular automaton. | Ready cells fire with exactly two firing neighbors; firing cells become refractory. |

These systems supply familiar baselines for discussing rule structure, propagation, recurrence, and sensitivity to initial and boundary conditions.

## Documented Patterns

- **Life:** The configured starting patterns include the glider, R-pentomino, acorn, and Gosper glider gun. Alternate B/S rules include HighLife B36/S23, Seeds B2/S, and Day & Night B3678/S34678.
- **Elementary automata:** Rules 30, 90, 110, 184, and 54 illustrate different space-time behavior. They are values in the full 0-255 rule family.
- **Brian's Brain:** A four-cell translating pattern can be initialized with two firing cells and two refractory cells.