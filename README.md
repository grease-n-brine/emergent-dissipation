# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. It examines how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution and non-equilibrium thermodynamics.

## Research Projects

- **V1:** Continuous node dynamics with stability-energy conversion and cluster assembly. Paused.
- **V2:** Deterministic agents following ordered local rules on a two-state lattice. Active.
- **V3:** Classical cellular automata as references for local-rule dynamics and information loss. Active
- **V4:** Resource-constrained cellular automata. Conway baseline and M0 implemented; Lenia scaffold added. Under Development.
- **V5:** Phronomata, a novel cellular automata framework. Design placeholder; model details remain unspecified.

## V4: Resource-Constrained Conway Study

The V4 manuscript separates Conway's structural update from an M0 substrate resource layer that accounts for diffusion, maintenance cost, birth eligibility, injection, and dissipation. It begins with an unconstrained Conway baseline, followed by M0.

1. **M0, diffusing substrate.** Energy remains in the substrate and diffuses over the Moore neighborhood. Conway survivors and candidate births must strictly exceed their respective substrate thresholds. Each accepted active site pays the same maintenance cost, while dissipation is accumulated explicitly.

M0 gates the baseline Conway update using a separate substrate field. M0 energy accounting includes substrate energy and cumulative dissipation accounting:

$$
\sum_x E_{t+1}(x)+H_{t+1}
=\sum_x\left[E_t(x)+i_t(x)\right]+H_t.
$$

We also propose M0 has two resource regimes: a finite closed budget with no replenishment and an open regime with ongoing injection. The unconstrained Conway baseline is a well understood reference against these proposed dynamics.

The V4 manuscript source and PDF are in [v4/manuscript](v4/manuscript/README.md).

## V5: Phronomata

Phronomata reserves a separate track for a novel cellular automata framework. Its state representation, spatial domain, neighborhood, transition semantics, and intended properties remain to be designed. The V5 module and manuscript are placeholders and do not prescribe model behavior.

See the [V5 project overview](v5/README.md) and [V5 manuscript](v5/manuscript/README.md).

## Repository Layout

- `shared/`: version-independent structures and interfaces.
- `v1/`: an earlier continuous node model, currently paused.
- `v2/`: deterministic ordered local rules on a two-state , ie, Langton's Ant.
- `v3/`: classical cellular automata used as reference systems.
- `v4/conwayengine/`: Conway engine, Conway's Game of Life
- `v4/leniaengine/`: Lenia Engine, based on Chan, 2019
- `v4/manuscript/`: V4 resource-constrained Conway manuscript and figures.
- `v5/`: Phronomata project scaffold.
- `v5/manuscript/`: V5 manuscript scaffold.

