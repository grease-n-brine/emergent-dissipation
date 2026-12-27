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
