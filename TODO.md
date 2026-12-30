# To-Do

The question behind this repository is whether local rules under energy or information loss produce persistent structure. Everything below should move that question forward. 

- [x] **Create a shared simulation frame with adjustable parameters and a simulation panel.** `GlobalSimFrame`, `ParameterPanel`, and `SimulationPanel` in `shared/` are still stubs. Move the V1 sidebar (Start/Stop, Step, Reset, ticks, elapsed time, parameter fields) into them and let each model supply its own fields and painting. `shared/` is currently described as framework-neutral, so decide first whether Swing belongs there or in a new `shared-ui` module.
  *Done when:* V1 runs on the shared frame and nobody can tell from the screen.
- [ ] **Fix the figure text in the root README.** two figures are both numbered 1.


## V8: Wave Function Collapse

- [ ] Read the [README of Maxim Gumin's WaveFunctionCollapse](https://github.com/mxgmn/WaveFunctionCollapse) and run it.
  *Done when:* you can explain "observe" and "propagate" without looking.
- [ ] Solve a 3 by 3 grid with four edge-labeled tiles by hand, writing every cell's candidate set after each step.

- [ ] Design a tile set that must end in a contradiction, and find the step where it becomes unavoidable.

- [ ] Read the constraint satisfaction chapter of Russell and Norvig, *Artificial Intelligence: A Modern Approach*.
- [ ] Read Mackworth, "Consistency in networks of relations" (1977), and implement AC-3. Color a map of the Canadian provinces and territories with it.
