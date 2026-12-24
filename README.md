# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. It examines how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution and non-equilibrium thermodynamics.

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

## V1: Local Affinity Bias Driven Emergent Organization

V1 studies continuous stateful nodes in a two-dimensional field. Each node carries a fixed affinity bias and belongs to one of six interaction families. Nearby nodes attract or repel through distance-dependent inner and outer interaction bands. The repulsive core and random motion operate across all families.

<figure>
  <img src="v1_affinity_bias/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure 1: Emergent mesoscale structures such as cores, filaments, and clusters from V1 baseline dynamics</figcaption>
</figure>

## V2: Deterministic Entities Following Ordered Local Rules

V2 studies deterministic agents on a two-state and three-state lattice. Agents read the state of their occupied cell and apply the first matching rule in an ordered rule list. The default Langton's ant rule produces a highway on an unbounded lattice, while clamped boundaries permanently trap the agent.

## V3: Classical Cellular Automata

V3 provides reference implementations of understood baseline cellular automata such as Conway's Game of Life and Brian's Brain.

## V4: Resource-Constrained Cellular Automata

V4 studies resource constraints across a discrete-to-continuous range of cellular automata. Conway's Game of Life is the binary-state reference, and Lenia supplies a continuous-valued comparison. The implemented M0 model couples Conway updates to substrate diffusion, maintenance cost, birth eligibility, injection, and dissipation.

<figure>
  <img src="v4_resource_conway/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure 1: Randomized Conway Engine baseline run</figcaption>
</figure>

1. **M0, diffusing substrate.** Energy remains in the substrate and diffuses over the Moore neighborhood. Conway survivors and candidate births must strictly exceed their respective substrate thresholds. Each accepted active site pays the same maintenance cost, while dissipation is accumulated explicitly.

M0 gates the baseline Conway update using a separate substrate field. M0 energy accounting includes substrate energy and cumulative dissipation accounting:

$$
\sum_x E_{t+1}(x)+H_{t+1}
=\sum_x\left[E_t(x)+i_t(x)\right]+H_t.
$$

We also propose M0 has two resource regimes: a finite closed budget with no replenishment and an open regime with ongoing injection. The unconstrained Conway baseline is a well understood reference against these proposed dynamics.

The V4 manuscript PDF is in [v4_resource_conway/manuscript](v4_resource_conway/manuscript/Manuscript.pdf).

## V5: Phronomata

Phronomata explores whether local cellular-automaton dynamics can serve as a framework for approximating continuous functions.

See the [V5 project overview](v5_phronomata/README.md) and [V5 manuscript](v5_phronomata/manuscript/README.md).

## V6: Nonequilibrium Particle-Based Systems

V6 is an early chemistry-inspired particle model with substrate-funded bonds, polarity dependent particle-cluster and proximity based interactions, and bond dissipation and degradation. See the [V6 project overview](v6_nonequilibrium/README.md).

## V7: Discrete Cellular Automata

V7 focuses on discrete cellular automata, starting from Conway's Game of Life as a baseline. The research explores how local rules and resource constraints influence the emergence and sustainability of organized structures. See the [V7 project overview](v7_discrete_automata/README.md) for more details.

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

