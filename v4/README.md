# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and grid environment are implemented. The resource-constrained model remains under development.

This module provides the binary Conway's Game of Life reference implementation for the v4 line. It establishes a classical cellular-automata baseline alongside the resource-bounded manuscript placeholder.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

See the [Conway Engine README](conwayengine/README.md) for the module overview. The entry point is a placeholder.

## Components

- `ConwayRule` implements B3/S23.
- `Environment` holds the two-dimensional grid and advances generations with two buffers.
- `CellState` represents alive and dead cells.
