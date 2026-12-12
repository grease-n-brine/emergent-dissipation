# StateRule

Project Status: Under Development

StateRule is the implementation module for the v2 research line.

## Module Objective

Implement a minimal local-rule simulation engine for generating and characterizing emergent structure formation under seeded stochastic dynamics.

## Cell State Model

`CellState` has two mutually exclusive values: `ACTIVATED` and `DISABLED`. Each 2D or 3D cell also stores an independent finite `double` magnitude.

## Rule Model

A rule is one functional interface: `Rule.apply(agent, state, magnitude)`. It receives the agent and the local cell state and magnitude, so class- and magnitude-based rules share the same implementation type. `RuleAgent` stores an ordered list of rules.



