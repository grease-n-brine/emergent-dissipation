# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and grid environment are implemented. UI and configuration are not yet added.

A Java implementation of Conway's Game of Life for the v4 reference line. The module provides a binary grid that can be advanced as a classical cellular automaton.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

There is no runnable entry point yet.

## Components

- `ConwayRule`: implements Conway's B3/S23 transition rule.
- `Environment`: owns the row and column grid and swaps two buffers during updates.
- `CellState`: represents alive and dead cells.
