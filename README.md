# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. The end goal aims to examine how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution, non-equilibrium thermodynamics, and biological life as understood through complex systems.

## Research Projects

```
Note:  Repository scope is limited to a maximum of 10 versions to not muddy focus, and each version receives dedicated focus within the question scope.
```
- **V1:** Continuous bidimensional node dynamics with finite-range, affinity-bias-dependent attraction and repulsion. ``Active``
- **V2:** Deterministic agents following ordered local rules on a two-state lattice. ``Under Development``
- **V3:** Classical cellular automata as references for local-rule dynamics and information loss. ``Under Development``
- **V4:** Resource-constrained cellular automata across discrete Conway and continuous Lenia regimes. ``Under Development``
- **V5:** Phronomata explores continuous function approximation through cellular automata. ``Planning``
- **V6:** Nonequilibrium particle-based self-organizing systems research. ``Under Development``
- **V7:** Discrete cellular-automata research. ``Planning``
- **V8:** Wave collapse for generation from locally compatible tiles. ``Planning``

## V1: Local Affinity Bias Driven Emergent Organization

V1 studies continuous stateful nodes in a two-dimensional field. Each node carries a fixed affinity bias and one of up to 20 interaction types. Generated interaction vectors set the inner and outer values between types, while the repulsive core and random motion operate across all types.

<figure>
  <img src="v1_affinity_bias/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure 1: Emergent mesoscale structures such as cores, filaments, clusters, etc. from V1 baseline dynamics</figcaption>
</figure>

## V2: Deterministic Entities Following Ordered Local Rules

V2 studies deterministic agents on a two-state and three-state lattice. Agents read the state of their occupied cell and apply the first matching rule in an ordered rule list. The default Langton's ant rule produces a highway on an unbounded lattice, while two ants seeded on the lattice interact and produce complex emergent patterns.

## V3: Classical Cellular Automata

V3 provides reference implementations of understood baseline cellular automata such as Conway's Game of Life and Brian's Brain. This version is intended to serve as a benchmark for local-rule dynamics and information loss in discrete systems.

## V4: Resource-Constrained Cellular Automata

V4 studies resource constraints across a discrete-to-continuous range of cellular automata. Conway's Game of Life is the binary-state reference, and Lenia supplies a continuous-valued comparison. The implemented M0 model couples Conway updates to substrate diffusion, maintenance cost, birth eligibility, injection, and dissipation.

<figure>
  <img src="v4_resource_conway/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure 1: Randomized Conway Engine baseline run</figcaption>
</figure>

## V5: Phronomata

Phronomata explores whether local cellular-automaton dynamics can serve as a framework for approximating continuous functions.

## V6: Nonequilibrium Particle-Based Systems

V6 is an early chemistry-inspired particle model with substrate-funded bonds, polarity dependent particle-cluster and proximity based interactions, and bond dissipation and degradation.

## V7: Discrete Cellular Automata

V7 focuses on a novel class of discrete cellular automata, starting from known results in Conway's Game of Life as a baseline. The research explores how unexplored combinations of local rules and resource constraints influence the emergence and sustainability of organized structures.

## V8: Wave Collapse

V8 studies pattern generation from simple tiles using local compatibility constraints and progressive choice reduction. This approach investigates how local compatibility rules can lead to globally coherent patterns and emergent structures.

## Repository Layout

- `shared/`: version-independent structures and interfaces.
- `v1_affinity_bias/affinitybias/`: seeded continuous node simulation with local pair interactions.
- `v2_state_rule/staterule/`: deterministic ordered local rules on a two-state , ie, Langton's Ant.
- `v3_cellular_automata/`: classical cellular automata used as reference systems.
- `v4_resource_conway/`: resource-constrained Conway engine, Conway's Game of Life.
- `v4/leniaengine/`: Lenia Engine, based on Chan, 2019.
- `v5_phronomata/`: Phronomata research on continuous function approximation using cellular automata.
- `v6_nonequilibrium/`: particle-based nonequilibrium systems and self-organization research.
- `v7_discrete_automata/`: discrete cellular-automata research scaffold.
- `v8_wave_collapse/`: wave collapse study using locally compatible grids.

