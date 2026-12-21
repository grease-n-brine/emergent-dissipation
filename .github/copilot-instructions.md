# Copilot Instructions

## Project

Emergent Dissipation is a Java 17 Maven multi-module project that studies whether local rules under energy or information loss produce persistent structure. The root `pom.xml` lists every module.

- `shared/`: framework-neutral contracts (`Entity`, `Position`, `StateSpace`).
- `v1/dissipative/`: continuous node model (paused).
- `v2/staterule/`: agents with ordered local rules on a two-state lattice.
- `v3_cellular_automata/life/`, `v3_cellular_automata/elementary/`, `v3_cellular_automata/briansbrain/`, ...: classical cellular automata.
- `v4_resource_conway/conwayengine/`: Conway research study with resource-constrained dynamics.
- `v5_phronomata/phronomata/`: An open ended study of continuous function approximation using cellular automata.
- `v6_nonequilibrium/`: particle-based nonequilibrium artificial-life scaffold; planned continuous-particle dynamics, reversible association, and resource dissipation. No particle simulation is implemented yet.
- `v7_discrete_automata/`: discrete cellular-automata research scaffold.
- `EMERGENT_DISSIPATION_TEXTBOOK.tex`: research notes.

## Naming and Layout

- Module directories use lowercase version/project paths, such as `v3_cellular_automata/life` and `v6_nonequilibrium`.
- Maven `artifactId`: `emergent-<name>-v<N>`; `name`: `Emergent <Name> v<N>`.
- Base package: `greasenbrine.<name>`.
- Entry point: a PascalCase class named after the module in the base package (`greasenbrine.life.Life`) that only calls `SwingUtilities.invokeLater` and starts `ui.simulation.SimulationFrame`.
- Subpackages: `config`, `rule`, `simulation/world`, `structures/<kind>`, `ui/simulation`.
- World classes carry their dimension: `DiscreteWorld2D`, `LifeWorld2D`, `ElementaryWorld1D`, `BoundaryPolicy2D`.
- Grid worlds implement `greasenbrine.shared.structures.StateSpace`.
- Configuration lives in `src/main/resources/config/V<N>-<Name>.ini` (`V3-Life.ini`) and is read by `config.ExperimentConfig`. An external `config/<file>.ini` in the working directory overrides the packaged file. Keys are `snake_case`.

## Code Style

- Four-space indentation, `final` fields where possible, `Objects.requireNonNull` on constructor and setter arguments.
- Prefer records, enums, and switch expressions.
- Simulation code must not import Swing. Updates that depend on neighbors use two buffers and swap them.
- Seeded randomness uses `SplittableRandom` with the configured seed.
- Do not add comments, docstrings, or abstractions to code that was not changed.

## Writing

- Direct, technical tone, modeled on `v1_brownian_cluster/README.md`: describe what the model is and does without personal framing.
- No em dashes or en dashes. US spelling.
- No filler, slogans, or phrasing that reads as generated.
- Module READMEs follow `v1_brownian_cluster/README.md`: title, status line, short description, Quick Start, then model details and a variable reference table.

## Commits

- Format: `<type>(<component>): <description>`, lowercase description, no body.
- Types: `feat`, `fix`, `refactor`, `build`, `docs`, `style`, `chore`.
- Component: one or two words, kebab-case for two.
- Small, narrowly scoped commits. No co-author trailers.
