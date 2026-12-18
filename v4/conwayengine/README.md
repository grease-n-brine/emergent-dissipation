# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and grid environment are implemented. The entry point is a placeholder.

A Java implementation of Conway's Game of Life for the v4 research line. The module provides a binary grid with synchronous updates and fixed dead boundaries.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

The module does not yet have a runnable simulation interface.

## Components

- `ConwayRule`: implements Conway's B3/S23 transition rule.
- `Environment`: holds the grid and swaps two buffers during updates.
- `CellState`: represents alive and dead cells.