# Emergent Dissipation

Emergent Dissipation is a long-term research project in artificial life and emergent organization. It examines how local rules produce persistent structure under energy or information loss, with motivation and abstractions from chemical evolution and non-equilibrium thermodynamics.

## Research Lines

- **V1:** Continuous node dynamics with stability-energy conversion and cluster assembly. Paused.
- **V2:** Deterministic agents following ordered local rules on a two-state lattice. Active.
- **V3:** Classical cellular automata as references for local-rule dynamics and information loss. Active
- **V4:** Conway's Game of Life with finite energy and dissipation. Under  Development.

## Current Research: Resource-Bounded Conway Study

The V4 manuscript separates Conway's structural update from a resource layer that accounts for substrate energy, uptake, transport, metabolic cost, and dissipation.

The proposed resource layer has three nested models:

1. **M0, diffusing substrate.** Energy remains in the substrate, which diffuses over the Moore neighborhood. Active cells pay their metabolic cost at their own sites. There is no cell-held reserve.
2. **M1, cell-held reserve.** Cells draw energy from the diffused substrate into an internal reserve. Each reserve is local to its cell, allowing activity to continue through temporary substrate scarcity.
3. **M2, range-limited sharing.** Participating cells exchange reserve energy over a finite range in the graph formed by Moore-neighbor cells. The exchange is symmetric, so it redistributes reserve energy without changing the total. Its range and distance weighting determine which parts of a connected pattern can exchange energy within a tick.

All three models use the same Conway update and substrate diffusion. Their energy accounting includes substrate energy, cell-held reserves where present, and cumulative dissipation. For M1 and M2, the balance is

$$
\sum_x \left[E_{t+1}(x)+B_{t+1}(x)\right]+H_{t+1}
=\sum_x \left[E_t(x)+B_t(x)+i_t(x)\right]+H_t.
$$

At M0, $B_t(x)=0$. Under a closed budget, the total is constant. The uptake, maintenance, and return rules are modeling choices rather than laws derived from microscopic physics. The accounting makes their consequences measurable without treating the model as a physical theory of thermodynamics.

The manuscript proposes three resource regimes: a non-depleting baseline, a finite closed budget with no replenishment, and an open regime with ongoing injection. Planned measurements include pattern lifetime, injection thresholds for sustained activity, and the energy cost per glider emitted by the Gosper gun. Comparisons among still lifes, oscillators, gliders, and spaceships will test whether movement changes access to less-depleted substrate. No results are reported yet. Interpretations such as a transport path or foraging edge require operational measures and intervention tests.

This Conway study is one stage of the broader project. A later comparison with continuous cellular automata such as Lenia could test whether similar resource effects occur with real-valued states. That resource coupling has not yet been specified.

See [v4/conwayengine/README.md](v4/conwayengine/README.md) for the Conway scaffold. The manuscript draft is in [manuscript/Manuscript.tex](manuscript/Manuscript.tex).

## Repository Layout

- `shared/`: version-independent structures and interfaces.
- `v1/`: an earlier continuous node model, currently paused.
- `v2/`: deterministic ordered local rules on a two-state lattice.
- `v3/`: classical cellular automata used as reference systems.
- `v4/conwayengine/`: Conway baseline scaffold for the resource-constrained research line.
- `manuscript/`: manuscript draft and bibliography for the resource-constrained cellular-automata study.

The root `pom.xml` builds the Java modules with Maven; from the repository root, `mvn test` runs the test suite.
