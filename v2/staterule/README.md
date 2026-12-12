# StateRule

Project Status: Under Development

StateRule is the implementation module for the v2 research line.

## Module Objective

Implement a minimal local-rule simulation engine for generating and characterizing emergent structure formation under seeded stochastic dynamics.

## Cell State Model

`CellState` has two mutually exclusive values: `ACTIVATED` and `DISABLED`. Each 2D or 3D cell also stores an independent finite `double` value. Activation state and continuous magnitude can therefore change independently.

## Rule Categories

`ClassRule` receives the activation state at an agent's position. `MagniRule` receives the position's continuous magnitude. Both are functional interfaces, allowing custom lambdas or concrete implementations to define custom conditions and actions.


