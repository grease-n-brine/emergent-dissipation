# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. The end goal aims to examine how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution, non-equilibrium thermodynamics, and biological life as understood through complex systems.

## Research Projects

```
Note: Repository scope is limited to a maximum of 10 versions to not muddy focus, and each version receives dedicated focus within the question scope.
```
- **V1:** Continuous two-dimensional nodes with family-dependent radial interactions and fixed per-node affinity bias. ``Active``
- **V2:** Deterministic agents following local rules on a lattice. ``Under Development``
- **V3:** Classical cellular automata as references for local-rule dynamics and information loss. ``Under Development``
- **V4:** Resource-constrained cellular automata across discrete Conway and continuous Lenia regimes. ``Under Development``
- **V5:** Phronomata explores continuous function approximation through cellular automata. ``Planning``
- **V6:** Non-equilibrium particle-based self-organizing systems research. ``Under Development``
- **V7:** Collective behavior, swarm intelligence and dynamic agent-based systems. ``Planning``
- **V8:** Wave collapse for generation from locally compatible tiles. ``Planning``

## V1: Local Affinity Bias Driven Emergent Organization

V1 models a continuous two-dimensional field of nodes. Each node has a fixed affinity bias and one of six historical interaction families. Pairwise forces combine a universal repulsive core with inner and outer family interactions.

The GIF below was captured with the cyclic family ring: coral, gold, leaf, teal, blue, violet, then coral again. Circular separation from coral determines the inner and outer affinity coefficients in Table 1.

<figure>
  <img src="v1_affinity_bias/assets/demo.gif" alt="Demo of V1 node dynamics">
  <figcaption>Figure: Emergent mesoscale structures from a random variant of six-family interactions described in Table 1 and Table 2.</figcaption>
</figure>



**Table 1: Six-family Interaction Coefficients.**

| Ring Distance | Inner Coefficient | Outer Coefficient |
| ---: | ---: | ---: |
| 0 | 0.90 | -0.50 |
| 1 | 0.35 | 0.20 |
| 2 | -0.65 | -0.35 |
| 3 | -0.80 | 0.75 |

For any pair of families, choose the row matching their shortest circular distance around a repeating wraparound array.

**Table 2: Uniform V1 baseline.**

| Setting | Value |
| --- | ---: |
| Nodes | 5000 |
| Field | 1800 × 1200 |
| Affinity bias | Uniform on [0,1) |
| Core radius | 14 |
| Interaction radius | 50 |
| Core strength | 1.0 |
| Interaction strength | 0.2 |
| Velocity retention | 0.99 |
| Jitter | 0.2 |

### Seeded Six-Family Run

The seeded run uses `AffinityBiasSeeded` and the packaged INI. It keeps the same random seed for positions, families, and affinity-bias initialization. Two thirds of the nodes receive an affinity bias above 0.6. The remaining third receive an affinity bias below 0.6.

| Setting | Value |
| --- | ---: |
| Entry point | `AffinityBiasSeeded` |
| Nodes | 10000 |
| Field | 1260 × 840 |
| Random seed | 5 |
| Family count | 6 |
| Affinity bias gain | 0.70 |
| Core radius | 14 |
| Interaction radius | 50 |
| Core strength | 1.0 |
| Interaction strength | 0.1 |
| Velocity retention | 0.95 |
| Jitter | 0.3 |

<figure>
  <img src="v1_affinity_bias/assets/v1_2.gif" alt="Seeded six-family affinity run">
  <figcaption>Figure: Full screen capture of the seeded six-family run described above.</figcaption>
</figure>

### Observed Patterns

<figure>
  <img src="v1_affinity_bias/assets/v1_1.png" alt="Two cores separated by a repulsive membrane">
  <figcaption>Figure: Emergent "Repulsive membrane" separating two cores, surrounded by additional cores and filament chains.</figcaption>
</figure>

## V2: Deterministic Entities Following Local Rules

V2 uses deterministic agents on a wrapped, two-state lattice. Each agent applies a local rule to its occupied cell; Langton's ant is the current reference rule.

A three-state lattice is also planned for future exploration, allowing for more complex local-rule dynamics and richer emergent patterns.

<figure>
  <img src="v2_state_rule/assets/demo.gif" alt="Demo of deterministic agents">
  <figcaption>Figure: Langton's ant producing a highway on the wraparound lattice after approximately 10000 steps.</figcaption>
</figure>

## V3: Classical Cellular Automata

V3 uses Conway's Game of Life and elementary cellular automata as reference systems for studying local rules, pattern persistence, and information loss.

<figure>
  <img src="v3_cellular_automata/assets/demo.gif" alt="Demo of Rule 110 evolution">
  <figcaption>Figure: Rule 110 evolution over generations, shown as a spacetime diagram. The horizontal axis is cell position x, the vertical axis is generation t.</figcaption>
</figure>

## V4: Resource-Constrained Cellular Automata

V4 studies resource constraints across a discrete-to-continuous range of cellular automata. Conway's Game of Life is the binary-state reference, and Lenia supplies a continuous-valued comparison. The implemented M0 model couples Conway updates to substrate diffusion, maintenance cost, birth eligibility, injection, and dissipation.

<figure>
  <img src="v4_resource_conway/assets/demo.gif" alt="Demo of baseline Conway engine">
  <figcaption>Figure: Randomized Conway Engine baseline run (left) and energy saturation and diffusion map(right)</figcaption>
</figure>

## V5: Phronomata

V5 explores whether local cellular-automaton dynamics can serve as a framework for approximating continuous functions.

## V6: Nonequilibrium Particle-Based Systems

V6 is an early chemistry-inspired particle model with substrate-funded bonds, polarity dependent particle-cluster and proximity based interactions, and bond dissipation and degradation.

## V7: Swarm

V7 studies collective behavior in groups of agents. Boids is its first project.

## V8: Wave Collapse

V8 studies pattern generation from simple tiles using local compatibility constraints and progressive choice reduction. This approach investigates how local compatibility rules can lead to globally coherent patterns and emergent structures.

