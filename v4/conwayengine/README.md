# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and grid environment are implemented. The entry point is a placeholder.

A Java implementation of Conway's Game of Life for the V4 research line. The module provides an unconstrained baseline and an M0 substrate resource mode with synchronous updates, fixed dead boundaries, diffusion, maintenance cost, birth threshold, injection, and global dissipation accounting.

## Components

- `ConwayRule`: implements Conway's B3/S23 transition rule.
- `Environment`: holds the Conway grid and substrate energy, swaps buffers, and runs baseline or M0 updates.
- `State`: combines `CellState` and substrate energy.
- `DiffusionParameters`: validates the global substrate diffusion coefficient.
- `CellGainParameters`: validates maintenance cost and birth gain factor.

## Model

The baseline applies the default Conway update rule B3/S23 without resource dynamics. M0 first diffuses substrate, then computes dead and live candidates from the current activity grid. Existing cells require energy strictly greater than `c` and births require energy strictly greater than `gamma * c`, for some arbritary gain `gamma`. Each accepted active site consumes `c`, including births. Injection is added afterward and is available on the following tick.

Activity outside the finite and unbounded grid is dead. The diffusion coefficient lies in `[0, 1/8]`. Diffusion uses an algebraically equivalent non-negative weighted sum to avoid subtractive cancellation at this bound. Injection setters configure a per-site amount repeated each tick until changed.

In exact arithmetic, substrate plus cumulative dissipation equals the initial total plus cumulative injection. Floating-point verification uses small tolerances. 


## Variable Reference

| Symbol | Parameter | Constraint |
| --- | --- | --- |
| `c` | Maintenance cost per accepted active site | Finite and positive |
| `gamma` | Birth eligibility factor | Finite, at least 1; `gamma * c` finite |
| `kappa` | Substrate diffusion coefficient | `[0, 1/8]` |
| `i` | Injected energy per site per tick | Finite and nonnegative |