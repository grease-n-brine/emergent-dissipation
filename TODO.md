# To-Do

The question behind this repository is whether local rules under energy or information loss produce persistent structure. Everything below should move that question forward. Each item carries a plain test for being finished, because "mostly done" has a way of lasting for months.

Work from top to bottom within a section. Sections can run side by side.

## Next Up

- [ ] **Create a shared simulation frame with adjustable parameters and a simulation panel.** `GlobalSimFrame`, `ParameterPanel`, and `SimulationPanel` in `shared/` are still stubs. Move the V1 sidebar (Start/Stop, Step, Reset, ticks, elapsed time, parameter fields) into them and let each model supply its own fields and painting. `shared/` is currently described as framework-neutral, so decide first whether Swing belongs there or in a new `shared-ui` module.
  *Done when:* V1 runs on the shared frame and nobody can tell from the screen.
- [ ] **Record a new V1 demo GIF.** The current one predates the interaction vectors.
- [ ] **Fix the figure text in the root README.** The V1 image is described as a Conway engine, and two figures are both numbered 1.

## V1: From Pictures to Evidence

The manuscript now reports that same-type assortment roughly doubles while the control stays at chance. That is a first foothold. The next results should be about time.

Reproduce the current table with:

```bash
mvn -q -pl v1_affinity_bias/affinitybias -am compile
javac -d /tmp/v1-tools -cp v1_affinity_bias/affinitybias/target/classes v1_affinity_bias/tools/Assortment.java
java -cp v1_affinity_bias/affinitybias/target/classes:/tmp/v1-tools Assortment
```

- [ ] **Track clusters.** Join nodes closer than a chosen radius (union-find over the existing spatial grid), record each cluster's size and type mix, and link clusters between snapshots by the Jaccard overlap of their members.
  *Done when:* you can print the lifetime of every cluster in a run.
- [ ] **Sweep types and variation:** $L\in\{2,4,6,12,20\}$, $\eta\in\{0,0.25,0.5,1\}$, at least ten seeds each. Chance assortment is $1/L$, so compare $S-1/L$ across values of $L$.
  *Done when:* one heat map shows where structure lasts.
- [ ] **Compare against more than one control:** $K=0$, shuffled types at the final positions, and $\gamma=0$. Each removes a different explanation.
- [ ] **Test the potential.** The manuscript states that pair impulses derive from $\phi_{ij}$. Check it numerically with a finite-difference gradient.
- [ ] **Try nonreciprocity** ($A_{pq}\neq A_{qp}$) on a branch and watch for chasing. Read Fruchart et al. first.
- [ ] **Rename `MANUSCRIPT.tex` to `Manuscript.tex`.** It matches the other versions and avoids two PDFs on a case-sensitive filesystem.

## V8: Learning Wave Function Collapse

The order matters. Paper first, then constraint solving, then code. It is tempting to start at the code.

### 1. See the idea

- [ ] Read the [README of Maxim Gumin's WaveFunctionCollapse](https://github.com/mxgmn/WaveFunctionCollapse) and run it.
  *Done when:* you can explain "observe" and "propagate" without looking.
- [ ] Solve a 3 by 3 grid with four edge-labeled tiles by hand, writing every cell's candidate set after each step. Yes, by hand. Twenty minutes of this removes most of the mystery.
- [ ] Design a tile set that must end in a contradiction, and find the step where it becomes unavoidable.

### 2. Learn what is underneath

- [ ] Read the constraint satisfaction chapter of Russell and Norvig, *Artificial Intelligence: A Modern Approach*.
- [ ] Read Mackworth, "Consistency in networks of relations" (1977), and implement AC-3. Color a map of the Canadian provinces and territories with it.
  *Done when:* you can say what arc consistency guarantees and what it leaves open.
- [ ] Work out the entropy rule. With tile weights $w_t$ and $p_t=w_t/\sum w$ over a cell's candidates, $H=-\sum_t p_t\log p_t$. Compare "lowest entropy first" with the minimum-remaining-values heuristic.
  *Done when:* you can show why they agree for equal weights and construct a case where they differ.
- [ ] Read Karth and Smith, [WaveFunctionCollapse is constraint solving in the wild](https://doi.org/10.1145/3102071.3110566) (2017).
- [ ] Read Merrell, [Example-based model synthesis](https://doi.org/10.1145/1230100.1230119) (2007), an earlier relative of the method.

### 3. Build it

- [ ] Simple tiled model: a `BitSet` of candidates per cell, a propagation queue, a seeded `SplittableRandom`, and restart on contradiction. No Swing in the solver.
- [ ] Tests: every output satisfies adjacency, the same seed gives the same output, and an impossible tile set reports failure instead of looping.
- [ ] Draw it, using the shared frame.
- [ ] Add backtracking, then plot contradiction rate and run time against grid size for restart and backtracking.
- [ ] Overlapping model: extract $n\times n$ patterns and their frequencies from a sample image.

### 4. Understand the name

- [ ] Read the first chapter of Griffiths, *Introduction to Quantum Mechanics*: state, superposition, Born rule, measurement.
- [ ] Write one paragraph on what the algorithm borrows from physics (the vocabulary of superposition and collapse) and what it leaves behind (complex amplitudes and interference).
  *Done when:* a physics student reads it and does not wince.

### 5. Tie it back

- [ ] Rewrite the V8 manuscript around the working solver. It currently holds only a title block, and its empty bibliography will stop the build. Use DOI `10.1145/3102071.3110566` for Karth and Smith; an earlier draft carried the wrong one.
- [ ] Run a resource field over generated layouts, reusing the V4 diffusion update, and measure which layouts keep activity alive longest.

## V9 and V10: The Last Two Slots

The repository is capped at ten versions, so these two should earn their places. Both are proposals. Change them if a better question turns up.

### V9 (proposed): Reaction-diffusion

The Gray-Scott model has a feed rate and a removal rate, which puts supply and loss directly into the equations. It may be the cleanest test of the project question available.

- [ ] Read Pearson, [Complex patterns in a simple system](https://doi.org/10.1126/science.261.5118.189) (1993).
- [ ] Learn the five-point Laplacian and why explicit Euler needs a time step of at most $h^2/(4D)$ for diffusion.
- [ ] Implement with two buffers per chemical.
  *Done when:* spots and stripes both appear by changing only feed and removal rates.
- [ ] Map which parameter pairs keep a pattern alive, and what happens when the feed stops.

A second candidate, if V9 should build on V1 instead: nodes that copy their interaction vectors, with variation, at a resource cost.

### V10 (proposed): The comparison

Nine systems side by side are a collection. One set of measurements applied to all of them is an argument.

- [ ] **Define the measures now**, even though V10 is built last: persistence (how long a structure survives), organization (distance from a shuffled control), and cost (what is consumed or lost to keep it).
- [ ] Give every version a headless runner that writes the same CSV columns.
- [ ] Write the synthesis, including the versions where nothing persisted. Those count too.

## V2 to V7: Catching Up

- [ ] **V2:** the README holds far more than the manuscript, which stops at the abstract. Move the highway and trapping results across and pin the numbers with tests (the trap at step 11,721 is a good first one).
- [ ] **V3:** no tests in any module. Add block, blinker, and glider for Life, the Sierpinski pattern for Rule 90, and a moving structure for Brian's Brain. Fix the `v3/life` paths in the Life README.
- [ ] **V4:** no test sources, and `Environment.java` is about 400 lines of logic that deserves them. Start with conservation: energy in equals energy stored plus energy spent. Then decide whether Lenia gets built or removed.
- [ ] **V5:** `Phronomata` is an empty class. Name the function family and the error measure before writing code.
- [ ] **V6:** particles exist, the simulation step does not. Write down the resource ledger first and test that it balances.
- [ ] **V7:** build the synchronous two-buffer world and run all six rules from identical seeds.

## Repository Habits

- [ ] Add a GitHub Actions workflow that runs `mvn -B verify` on every push.
- [ ] Add the Maven wrapper so a fresh clone builds without setup.
- [ ] Update `.github/copilot-instructions.md`: several module paths are out of date, V7 and V8 are missing, and the textbook file it mentions is not in the repository.
- [ ] Keep a lab notebook. Every number that reaches a manuscript gets a config, a seed, and a commit hash.
- [ ] Once a month, show one figure to someone who knows the field and ask which claim they do not believe.
