# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and two-dimensional environment are implemented. UI and configuration are not yet added.

This module provides the binary Conway's Game of Life reference implementation for the v4 line. It establishes a classical cellular-automata baseline alongside the resource-bounded continuous automata placeholder in `../../manuscript/Manuscript.tex`.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

The Conway Engine is not yet a launchable Swing application.

## Components

- `ConwayRule` implements B3/S23.
- `Environment` holds the two-dimensional grid and advances generations with two buffers.
- `CellState` represents alive and dead cells.
