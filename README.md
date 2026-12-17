# Emergent Dissipation

Emergent Dissipation is a computational research project about how organized patterns arise and persist under local rules, finite resources, and dissipation. It draws on questions from artificial life, chemical evolution, and non-equilibrium thermodynamics, using cellular automata to investigate how spatially organized activity may develop from simple interactions.

The current research direction is to couple cellular activity to a separate resource environment. The central question is whether resource-constrained dynamics produce persistent patterns with spatially differentiated resource use, such as regions of accumulation or redistribution associated with continued activity. These roles are hypotheses to investigate, not assumed properties of the system.

## Current Research Line

Version 4 begins with Conway's Game of Life as a discrete baseline. Its initial simulation adds substrate energy, energy held by active cells, local exchange between connected active cells, resource input, birth and maintenance costs, and partial energy return on death. It includes an unconstrained Conway control and seeded initial conditions. The energy rules are provisional, and the model currently uses abstract energy accounting rather than a derived physical thermodynamics.

The Gosper glider gun provides one test pattern for studying sustained activity and spatial resource dynamics. Resource maps can show accumulation and depletion; time-resolved transfer records are needed to examine redistribution. Later work may compare the discrete model with continuous cellular automata such as Lenia, whose resource coupling has not yet been specified.

See [v4/conwayengine/README.md](v4/conwayengine/README.md) for the current simulation, configuration, and launch instructions. The manuscript draft is in [manuscript/Manuscript.tex](manuscript/Manuscript.tex).

## Repository Layout

- `shared/`: version-independent structures and interfaces.
- `v1/`: an earlier continuous node model, currently paused.
- `v2/`: deterministic ordered local rules on a two-state lattice.
- `v3/`: classical cellular automata used as reference systems.
- `v4/conwayengine/`: Conway baseline and the initial resource-coupled simulation.
- `manuscript/`: manuscript draft and bibliography for the resource-constrained cellular-automata study.

The versions represent successive research explorations, not components of a single simulation. The root `pom.xml` builds the Java modules with Maven; from the repository root, `mvn test` runs the test suite.
