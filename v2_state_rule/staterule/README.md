# StateRule

Project Status: Under Development

StateRule is the implementation module for the v2 research line.

## Module Objective

Implement a minimal local-rule simulation engine for generating and characterizing emergent structure formation under seeded stochastic dynamics.

## Cell State Model

`CellState` has two mutually exclusive values: `ACTIVATED` and `DISABLED`. Each 2D or 3D cell also stores an independent finite `double` magnitude.

## Rule Model

A rule is one functional interface: `Rule.apply(agent, cell)`. It receives the agent and its occupied cell and returns a `RuleOutcome` that may set a direction, write a state, write a magnitude, and request one movement action. Every `Agent` stores an ordered list of rules, and only the first outcome with an effect is applied each tick.

The full model definition is in [../README.md](../README.md).
