# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** The Conway rule and grid environment are implemented. The entry point is a placeholder.

A Java implementation of Conway's Game of Life for the V4 research line. The module provides an unconstrained baseline and an M0 substrate resource mode with synchronous updates, a finite hidden simulation buffer around a visible viewport, diffusion, maintenance cost, birth threshold, injection, and global dissipation accounting.

<figure>
  <img src="assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure 1: Randomized Conway Engine baseline run</figcaption>
</figure>


## Components

- `ConwayRule`: implements Conway's B3/S23 transition rule.
- `Environment`: holds the Conway grid and substrate energy, swaps buffers, and runs baseline or M0 updates.
- `State`: combines `CellState` and substrate energy.
- `DiffusionParameters`: validates the global substrate diffusion coefficient.
- `CellGainParameters`: validates maintenance cost and birth gain factor.

## Model

The baseline applies the default Conway update rule B3/S23 without resource dynamics. M0 first diffuses substrate, then computes dead and live candidates from the current activity grid. Existing cells require energy strictly greater than `c` and births require energy strictly greater than `gamma * c`, for some arbritary gain `gamma`. Each accepted active site consumes `c`, including births. Injection is added afterward and is available on the following tick.

The simulation domain is always a finite rectangle. A configurable hidden buffer adds initially dead, zero-energy cells padded around the visible viewport; these cells participate in updates but are excluded from viewport-relative access and rendering. The default buffer is set to 100 cells on each direction. At the outer edge of the computational rectangle, activity outside the rectangle is dead. The buffer delays the influence of this outer edge, but boundary update effects can reach the viewport during longer runs. A buffer wider than `T` cells prevents outer-boundary influence on the viewport for the first `T` generations. Comparison with an unbounded lattice also requires the buffer's initial conditions and inputs to match the intended extension. `getVisiblePopulation()` counts only visible cells. Uniform injection can cover the full simulated rectangle, while per-site injection coordinates are viewport-relative.

The diffusion coefficient lies in `[0, 1/8]`. Diffusion uses an algebraically equivalent non-negative weighted sum to avoid subtractive cancellation at this bound. Injection setters configure a per-site amount repeated each tick until changed.

In exact arithmetic, substrate plus cumulative dissipation equals the initial total plus cumulative injection. Floating-point verification uses small tolerances. 


## Variable Reference

| Symbol | Parameter | Constraint |
| --- | --- | --- |
| `c` | Maintenance cost per accepted active site | Finite and positive |
| `gamma` | Birth eligibility factor | Finite, at least 1; `gamma * c` finite |
| `kappa` | Substrate diffusion coefficient | `[0, 1/8]` |
| `i` | Injected energy per site per tick | Finite and nonnegative |