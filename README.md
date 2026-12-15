# Emergent Dissipation

Emergent Dissipation is a Java-based computational research project investigating how dissipative structures arise from local interactions, energy flow, and stochastic perturbation.

The project combines seeded stochastic simulations, stability-modulated energy leakage, Brownian motion, and selective spatial attraction. Reproducible trials and evolving structural metrics, including complexity proxies, are used to determine whether simple local rules produce persistent organization.

## Research Focus

- Dissipative-structure formation under non-equilibrium energy dynamics.
- Self-assembly from minimal local update rules.
- Instrumentation for detection, scoring, and comparison of emergent organization.
- Seeded reproducibility for controlled experiment replay.

## Repository Layout

- `shared/`: version-agnostic contracts and common data structures.
- `v1/`: first simulation line focused on stability-energy conversion and cluster dynamics.
- `v2/`: second simulation line for ordered local rules on a two-state lattice.
- `v3/`: classical cellular automata (Life, elementary rules, Brian's Brain) as reference systems.
- `v4/conwayengine/`: Conway Engine, a binary reference implementation for the resource-bounded cellular automata line.
- `manuscript/`: the placeholder manuscript for the resource-bounded continuous cellular automata project.

## Methodological Direction

The long-term direction is an iterative loop:

1. Define local mechanisms and constraints.
2. Run seeded stochastic trials across parameter sweeps.
3. Measure organization with explicit structural proxies.
4. Refine both dynamics and instruments based on observed failure modes.

This framing keeps my work centered on scientific discovery of dissipative structures and on the quality of the instruments used to detect them.


