# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. The end goal aims to examine how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution, non-equilibrium thermodynamics, and biological life as understood through complex systems.

## Research Projects

```
Note: Repository scope is limited to a maximum of 10 versions to not muddy focus, and each version receives dedicated focus within the question scope.
```
- **V1:** Continuous bidimensional node dynamics with finite-range, affinity-bias-dependent attraction and repulsion. ``Active``
- **V2:** Deterministic agents following local rules on a lattice. ``Under Development``
- **V3:** Classical cellular automata as references for local-rule dynamics and information loss. ``Under Development``
- **V4:** Resource-constrained cellular automata across discrete Conway and continuous Lenia regimes. ``Under Development``
- **V5:** Phronomata explores continuous function approximation through cellular automata. ``Planning``
- **V6:** Non-equilibrium particle-based self-organizing systems research. ``Under Development``
- **V7:** Discrete cellular-automata research. ``Planning``
- **V8:** Wave collapse for generation from locally compatible tiles. ``Planning``

## V1: Local Affinity Bias Driven Emergent Organization

V1 studies continuous stateful nodes in a two-dimensional field. Each node carries a fixed affinity bias and one of up to 20 interaction types. Each type has its own interaction radius and interaction vector, and the biases of a pair shift both the strength and the reach of their interaction. The repulsive core and random motion operate across all types.

<figure>
  <img src="v1_affinity_bias/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure: Emergent mesoscale structures such as cores, filaments, clusters, etc. from V1 baseline dynamics</figcaption>
</figure>

## V2: Deterministic Entities Following Local Rules

V2 studies deterministic agents on a two-state and three-state lattice. Agents read the state of their occupied cell and apply the first matching rule in an ordered rule list. The default Langton's ant rule produces a highway on an unbounded lattice, while two ants seeded on the lattice interact and produce complex emergent patterns.

<figure>
  <img src="v2_state_rule/assets/demo.gif" alt="Demo of deterministic agents">
  <figcaption>Figure: Langton's ant producing a highway on the wraparound lattice</figcaption>
</figure>

## V3: Classical Cellular Automata

V3 provides reference implementations of understood baseline cellular automata such as Conway's Game of Life and Brian's Brain. This version is intended to serve as a benchmark for local-rule dynamics and information loss in discrete and continuous systems.

<figure>
  <img src="v3_cellular_automata/assets/demo.gif" alt="Demo of Rule 110 evolution">
  <figcaption>Figure: Rule 110 evolution over generations, shown as a spacetime diagram. The horizontal axis is cell position x, the vertical axis is generation t.</figcaption>
</figure>

## V4: Resource-Constrained Cellular Automata

V4 studies resource constraints across a discrete-to-continuous range of cellular automata. Conway's Game of Life is the binary-state reference, and Lenia supplies a continuous-valued comparison. The implemented M0 model couples Conway updates to substrate diffusion, maintenance cost, birth eligibility, injection, and dissipation.

<figure>
  <img src="v4_resource_conway/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure: Randomized Conway Engine baseline run</figcaption>
</figure>

## V5: Phronomata

V5 explores whether local cellular-automaton dynamics can serve as a framework for approximating continuous functions.

## V6: Nonequilibrium Particle-Based Systems

V6 is an early chemistry-inspired particle model with substrate-funded bonds, polarity dependent particle-cluster and proximity based interactions, and bond dissipation and degradation.

## V7: Discrete Cellular Automata

V7 focuses on a novel class of discrete cellular automata, starting from known results in Conway's Game of Life as a baseline. The research explores how unexplored combinations of local rules and resource constraints influence the emergence and sustainability of organized structures.

## V8: Wave Collapse

V8 studies pattern generation from simple tiles using local compatibility constraints and progressive choice reduction. This approach investigates how local compatibility rules can lead to globally coherent patterns and emergent structures.

