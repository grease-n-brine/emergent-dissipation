# To-Do

The question behind this repository is whether local rules under energy or information loss produce persistent structure. Everything below should move that question forward. 

- [x] **Create a shared simulation frame with adjustable parameters and a simulation panel.** `GlobalSimFrame`, `ParameterPanel`, and `SimulationPanel` in `shared/` are still stubs. Move the V1 sidebar (Start/Stop, Step, Reset, ticks, elapsed time, parameter fields) into them and let each model supply its own fields and painting. `shared/` is currently described as framework-neutral, so decide first whether Swing belongs there or in a new `shared-ui` module.
  *Done when:* V1 runs on the shared frame and nobody can tell from the screen.
- [ ] **Fix the figure text in the root README.** two figures are both numbered 1.


## V8: Wave Function Collapse

- [ ] Read the [README of Maxim Gumin's WaveFunctionCollapse](https://github.com/mxgmn/WaveFunctionCollapse) and run it.
  *Done when:* you can explain "observe" and "propagate" without looking.
- [ ] Solve a 3 by 3 grid with four edge-labeled tiles by hand, writing every cell's candidate set after each step. Yes, by hand. Twenty minutes of this removes most of the mystery.
- [ ] Design a tile set that must end in a contradiction, and find the step where it becomes unavoidable.



- [ ] Read the constraint satisfaction chapter of Russell and Norvig, *Artificial Intelligence: A Modern Approach*.
- [ ] Read Mackworth, "Consistency in networks of relations" (1977), and implement AC-3. Color a map of the Canadian provinces and territories with it.
  *Done when:* you can say what arc consistency guarantees and what it leaves open.
- [ ] Work out the entropy rule. With tile weights $w_t$ and $p_t=w_t/\sum w$ over a cell's candidates, $H=-\sum_t p_t\log p_t$. Compare "lowest entropy first" with the minimum-remaining-values heuristic.
  *Done when:* you can show why they agree for equal weights and construct a case where they differ.
- [ ] Read Karth and Smith, [WaveFunctionCollapse is constraint solving in the wild](https://doi.org/10.1145/3102071.3110566) (2017).
- [ ] Read Merrell, [Example-based model synthesis](https://doi.org/10.1145/1230100.1230119) (2007), an earlier relative of the method.

