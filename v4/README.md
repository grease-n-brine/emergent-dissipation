# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway baseline and an initial resource-constrained simulation are available.

This module provides the binary Conway's Game of Life reference implementation for the v4 line. It establishes a classical cellular-automata baseline alongside the resource-bounded manuscript placeholder.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

See the [Conway Engine README](conwayengine/README.md) for launch instructions, controls, and configuration.

## Components

- `ConwayRule` implements B3/S23.
- `Environment` holds the two-dimensional grid and advances generations with two buffers.
- `ResourceWorld2D` implements the initial resource-coupled dynamics.
- `CellState` represents alive and dead cells.
