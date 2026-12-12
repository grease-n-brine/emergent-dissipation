# StateRule

Project Status: Under Development

StateRule is the implementation module for the v2 research line.

## Module Objective

Implement a minimal local-rule simulation engine for generating and characterizing emergent structure formation under seeded stochastic dynamics.

## Cell State Model

`CellState` has two mutually exclusive values: `ACTIVATED` and `DISABLED`. Each 2D or 3D cell also stores an independent finite `double` magnitude.

## Rule Model

Rules are divided into two categories:

- `ClassRule`: receives the agent's current `CellState`.
- `MagniRule`: receives the agent's current cell magnitude as a `double`.

Both interfaces are functional, so rules can be implemented with lambdas or concrete classes. `RuleAgent` stores an ordered list of rules.

## Rule Outcomes

Rules return a `RuleOutcome` instead of mutating an agent or world directly. An outcome may request movement, a cell-state change, a magnitude change, or a combination of those operations. `DiscreteWorld2D` applies the outcome and marks the grid for repaint.

- `move(...)` changes the agent's movement.
- `updateState(...)` changes the occupied cell's state.
- `updateMagnitude(...)` changes the occupied cell's magnitude.
- `moveAndUpdate(...)` changes movement and both cell properties.



