# Copilot Instructions

## Project

Emergent Dissipation is a Java 17 Maven multi-module project that studies whether local rules under energy or information loss produce persistent structure. The root `pom.xml` lists every module.

- `shared/`: framework-neutral contracts (`Entity`, `Position`, `StateSpace`).
- `v1/dissipative/`: continuous node model (paused).
- `v2/staterule/`: agents with ordered local rules on a two-state lattice.
- `v3/life/`, `v3/elementary/`, `v3/briansbrain/`: classical cellular automata.
- `v4/conwayengine/`: Conway Engine reference implementation for v4.
- `v4/manuscript/`: V4 manuscript for resource-constrained Conway.
- `v5_phronomata/phronomata/`: empty Maven scaffold for Phronomata, a study of how local rules map input states to global patterns at a specified readout time; exact model semantics and measures remain to be specified.
- `v5_phronomata/manuscript/`: V5 manuscript for the local-rule pattern-generation study.
- `EMERGENT_DISSIPATION_TEXTBOOK.tex`: research notes.
- `brainstorm/`: local scratch space, ignored by git.

## Naming and Layout

- Module directory: `v<N>/<name>`, lowercase, one word (`v3/briansbrain`).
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

- Direct, technical tone, modeled on `v1/README.md`: describe what the model is and does without personal framing.
- No em dashes or en dashes. US spelling.
- No filler, slogans, or phrasing that reads as generated.
- Module READMEs follow `v1/README.md`: title, status line, short description, Quick Start, then model details and a variable reference table.

## Commits

- Format: `<type>(<component>): <description>`, lowercase description, no body.
- Types: `feat`, `fix`, `refactor`, `build`, `docs`, `style`, `chore`.
- Component: one or two words, kebab-case for two.
- Small, narrowly scoped commits. No co-author trailers.
