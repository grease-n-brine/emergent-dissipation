# Conway Engine

> **Project Status: UNDER DEVELOPMENT.** A runnable resource-constrained Conway simulation and unconstrained control are available.

A Java simulation of Conway's Game of Life with a substrate resource field, energy held by active cells, local exchange, and dissipation. The resource rules are an initial experimental model.

## Quick Start

From the repository root:

```sh
mvn -q -pl v4/conwayengine -am compile
```

Launch the Swing interface from the repository root:

```sh
java -cp shared/target/classes:v4/conwayengine/target/classes greasenbrine.conwayengine.ConwayEngine
```

Run, pause, step, and reset the simulation. The view selector switches between binary activity, substrate energy, and cell-held energy. Heatmap colors are normalized to the current maximum of the selected field, so colors from different ticks do not represent fixed absolute values. A graphical session is required.

## Components

- `ConwayRule`: implements Conway's B3/S23 transition rule.
- `Environment`: baseline binary grid with synchronous updates.
- `ResourceWorld2D`: constrained world with double-buffered activity, substrate, and cell energy.
- `ExperimentConfig`: reads the packaged configuration or an external override.
- `CellState`: represents alive and dead cells.

## Model and Configuration

Each tick injects energy in a circular substrate region, lets active cells take up a fraction of their local substrate, and exchanges cell-held energy between orthogonally adjacent active cells. Exchange is driven by pre-tick energy differences and capped by `exchange_rate`. Conway activity uses the Moore neighborhood and fixed dead boundaries. Candidate births draw `birth_energy` from the local substrate; surviving cells pay `maintenance_cost` from held energy. Dying cells return `return_fraction` of their held energy to the substrate and dissipate the rest.

The unconstrained `conway` mode disables birth and maintenance gates and follows standard B3/S23 activity. Resource fields continue to evolve for comparison. Initial live cells receive up to `birth_energy` from their local substrate, even if less than the birth threshold is available; later births in constrained mode require the full amount. Injection is per site per tick. The display records cumulative injected and dissipated energy.

Settings are loaded from `src/main/resources/config/V4-ConwayEngine.ini`. An external `config/V4-ConwayEngine.ini` in the working directory replaces the packaged file and must contain all keys. Random initialization is repeatable with `random_seed`; supported patterns are `random`, `glider`, and `gosper-glider-gun`.

| Key | Meaning |
| --- | --- |
| `mode` | `constrained` or `conway` |
| `width`, `height` | Grid size |
| `random_seed`, `density` | Seed and live-cell density for random activity |
| `pattern`, `pattern_x`, `pattern_y` | Initial pattern and its top-left position |
| `substrate_distribution` | Initial substrate: `random`, `uniform`, or `spot` |
| `max_substrate` | Random upper bound, uniform value, or spot energy |
| `spot_x`, `spot_y`, `spot_radius`, `spot_background` | Initial circular energy region and energy outside it |
| `uptake_rate`, `exchange_rate` | Fractions from zero to one |
| `birth_energy`, `maintenance_cost` | Birth deposit and survival cost |
| `return_fraction` | Fraction of dying cells' energy returned locally |
| `source_x`, `source_y`, `source_radius`, `source_rate` | Circular resource source and per-site injection rate |
| `cell_size`, `tick_millis` | Display scale and timer interval |
