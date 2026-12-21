# Ordered Local Rules on a Two-State Lattice

> **Project Status: ACTIVE.** This is the primary research line. The single-agent experiment, a rule library, and multi-agent scenarios are in place; data export is in progress.

A Java simulation investigating how much spatial structure a short, ordered list of deterministic local rules can produce when an agent observes only the cell beneath it.

The default experiment contains one agent on a 101 by 101 lattice with clamped edges. The agent starts at the center cell $(50,50)$ facing north, and every cell starts disabled with zero magnitude. Other scenarios place several agents, of one or more kinds, on the same lattice.

The model is compact:

1. Cells are activated or disabled and carry an independent finite magnitude.
2. Agents have a lattice position, a pointing direction, and an ordered list of rules.
3. A rule reads the agent and its occupied cell and returns a requested outcome.
4. The first rule whose outcome has an effect is applied, and the agent's tick ends.
5. An outcome may set a direction, write a state, write a magnitude, and perform one movement action.
6. Movement is relative to the pointing direction and is resolved by an explicit wrap or clamp boundary.

## Research Thesis

The system asks which persistent structures, if any, arise from deterministic local rules when an agent can sense only its own cell. Nothing is hidden: there is no resource, field, or stochastic steering. Any structure must come from the interaction between rule order, pointing direction, the cells the agent writes, and the boundary.

The default toggle pair is exactly Langton's ant:

- Disabled cell $\rightarrow$ activate it, turn right, move forward.
- Activated cell $\rightarrow$ disable it, turn left, move forward.

On an unbounded lattice, the pair builds a periodic highway after about 10,000 steps. On the default clamped lattice, the highway first reaches an edge at step 11,669, and from step 11,721 the agent is permanently trapped in a corner with 910 activated cells. On a wrapped lattice the same dynamics are reversible, so the clamped boundary is the only place where the default experiment loses information.

## Quick Start

From the repository root, compile the shared structures and the StateRule sources, then launch the Swing simulation:

```sh
rm -rf /tmp/ordered-local-rules-classes
mkdir -p /tmp/ordered-local-rules-classes
javac -d /tmp/ordered-local-rules-classes $(find shared/src/main/java v2_state_rule/staterule/src/main/java -name '*.java')
java -cp /tmp/ordered-local-rules-classes:v2_state_rule/staterule/src/main/resources greasenbrine.staterule.StateRule
```

The launch command requires a graphical macOS session. The compiled application loads `staterule/src/main/resources/config/V2-StateRule.ini` unless an external `config/V2-StateRule.ini` override is present in the working directory. The `scenario` key selects the experiment.

## Per-Tick Execution Pipeline

```text
Configuration
  ↓
For each agent, in insertion order
  ↓
General agent update
  ↓
Occupied-cell lookup
  ↓
Ordered rule evaluation until one outcome has an effect
  ↓
Direction, state, and magnitude writes
  ↓
Movement action relative to the resulting direction
  ↓
Boundary resolution (wrap or clamp)
```

## Mathematical Definitions

### Units and Conventions

- **Tick:** one update cycle in which every agent is processed once, in insertion order.
- **Position:** integer lattice coordinates; $x$ increases to the right and $y$ increases downward.
- **Direction:** one of four cardinal directions, identified with $\mathbb{Z}_4$.
- **Cell state:** activated ($1$) or disabled ($0$).
- **Magnitude:** finite real value, independent of state.

### Lattice and Cell State

The world is a finite lattice:

$$\Lambda=\lbrace 0,\ldots,W-1\rbrace\times\lbrace 0,\ldots,H-1\rbrace$$

Each cell $x\in\Lambda$ has a state and a magnitude:

$$\sigma_t(x)\in\lbrace 0,1\rbrace,\qquad m_t(x)\in\mathbb{R}$$

Magnitude is stored separately so that it cannot act as a hidden third state. Two-state agents leave it at $0$; turmites use it as a color index.

### Agent State

Agent $a$ at tick $t$ is:

$$a_t=\left(p_t,\;h_t,\;(r_1,\ldots,r_K)\right)$$

- Position $p_t\in\Lambda$.
- Pointing direction $h_t\in\mathbb{Z}_4$.
- Ordered rule list $(r_1,\ldots,r_K)$, where $K\geq 0$.

Every agent carries rules in the same way. An agent with $K=0$ never changes the lattice.

### Directions and Turns

Directions are numbered $\mathrm{N}=0$, $\mathrm{E}=1$, $\mathrm{S}=2$, $\mathrm{W}=3$, with unit displacements:

$$\delta(\mathrm{N})=(0,-1),\quad\delta(\mathrm{E})=(1,0),\quad\delta(\mathrm{S})=(0,1),\quad\delta(\mathrm{W})=(-1,0)$$

Turns are modular:

$$\text{right}(h)=h+1,\qquad\text{left}(h)=h-1,\qquad\text{opposite}(h)=h+2\pmod 4$$

The pointing direction is agent state. It is distinct from the most recent displacement.

### Movement Actions

| Action | New direction | Displacement |
|---|---|---|
| `STAY` | $h$ | $0$ |
| `TURN_LEFT` | $h-1$ | $0$ |
| `TURN_RIGHT` | $h+1$ | $0$ |
| `FORWARD` | $h$ | $\delta(h)$ |
| `BACKWARD` | $h$ | $\delta(h+2)$ |
| `TURN_LEFT_AND_FORWARD` | $h-1$ | $\delta(h-1)$ |
| `TURN_RIGHT_AND_FORWARD` | $h+1$ | $\delta(h+1)$ |

A turn and a turn followed by a step are separate actions, so a rule never has to infer whether *left* means a change of direction or a sideways move.

### Rules and Outcomes

A rule maps an agent and its occupied cell to an outcome:

$$r(a,x)=o=\left(h^{\text{set}},\;\alpha,\;s,\;\mu\right)$$

- $h^{\text{set}}\in\mathbb{Z}_4\cup\lbrace\bot\rbrace$ sets an absolute direction.
- $\alpha\in\mathcal{A}\cup\lbrace\bot\rbrace$ is a movement action.
- $s\in\lbrace 0,1\rbrace\cup\lbrace\bot\rbrace$ is a state to write.
- $\mu\in\mathbb{R}\cup\lbrace\bot\rbrace$ is a magnitude to write.

Here $\bot$ means no change. An outcome has an effect when any component differs from $\bot$. Rules request changes; the world applies them.

### Rule Precedence

Only the first effective outcome is applied:

$$k^{*}=\min\lbrace k : r_k(a,x)\text{ has an effect}\rbrace$$

The selected outcome is applied in a fixed order:

1. Set the direction to $h^{\text{set}}$.
2. Write the state $s$.
3. Write the magnitude $\mu$.
4. Perform the action $\alpha$ relative to the resulting direction.

Later rules are not evaluated for that agent in that tick, so matched rules never cascade.

### Boundary Policies

A displacement $p+\delta$ is resolved by one of two operators:

$$\beta_{\text{wrap}}(x,y)=\left(x \bmod W,\;y \bmod H\right)$$

$$\beta_{\text{clamp}}(x,y)=\left(\min(\max(x,0),W-1),\;\min(\max(y,0),H-1)\right)$$

Under clamping, a blocked move leaves the agent in place while its direction still changes.

### Default Toggle Pair

With magnitude held at $0$, the two default rules define the single-agent map:

$$F(\sigma,p,h)=\left(\sigma\oplus e_p,\;\beta\left(p+\delta(h')\right),\;h'\right)$$

$$h'=h+1-2\sigma(p)\pmod 4$$

where $e_p$ is the indicator of the occupied cell and $\oplus$ is addition modulo $2$. A disabled cell gives a right turn, an activated cell gives a left turn, and the occupied cell is flipped before the agent moves. This is Langton's ant with disabled cells as white and activated cells as black.

### Rule Library

Every two-state agent is a table: one state write and one action for each cell state. `RuleLibrary.table` turns that table into an ordered pair of rules, and the named agents are particular tables:

```java
public static List<Rule> langton() {
    return table(
            CellState.ACTIVATED, MovementAction2D.TURN_RIGHT_AND_FORWARD,
            CellState.DISABLED, MovementAction2D.TURN_LEFT_AND_FORWARD);
}
```

```java
public static List<Rule> table(
        CellState writeOnDisabled,
        MovementAction2D actionOnDisabled,
        CellState writeOnActivated,
        MovementAction2D actionOnActivated) {
    return List.of(
            respond(CellState.DISABLED, writeOnDisabled, actionOnDisabled),
            respond(CellState.ACTIVATED, writeOnActivated, actionOnActivated));
}
```

| Agent kind | On a disabled cell | On an activated cell |
|---|---|---|
| Langton | activate, turn right and forward | disable, turn left and forward |
| Mirrored Langton | activate, turn left and forward | disable, turn right and forward |
| Builder | activate, turn right and forward | keep, forward |
| Eraser | keep, forward | disable, turn left and forward |

The builder only ever activates cells and the eraser only ever disables them. Langton ants and their mirror images flip every cell they visit, so a single step of either can be undone.

A **turmite** generalizes the ant to $n$ colors stored in magnitude. A turn string such as `LLRR` assigns a turn to each color: on color $c$ the agent turns by letter $c$, sets the cell to color $c+1 \bmod n$, and steps forward. `L` and `R` turn, `N` goes straight, and `U` reverses. The cell is activated whenever its color is nonzero, so `RL` reproduces Langton's ant.

## Variable Reference

The following variables separate experiment configuration from agent state and rule outcomes.

### Experiment Configuration

| Variable | Default | Role |
|---|---:|---|
| `name` | `V2-StateRule` | Window title. |
| `random_seed` | `7302026` | Seeds colony positions and headings. |
| `scenario` | `single-ant` | Selects the agents to place. |
| `width`, `height` | `101`, `101` | Lattice size. |
| `boundary` | `CLAMP` | `CLAMP` or `WRAP`. |
| `agent_count` | `16` | Agents in `colony` and `mixed-colony`. |
| `builder_count` | `8` | Builders in `mixed-colony`. |
| `eraser_count` | `0` | Erasers in `mixed-colony`. |
| `turns` | `LLRR` | Turn string for `turmite`. |
| `pair_dx`, `pair_dy` | `3`, `2` | Offset of the second agent in pair scenarios. |
| `heading_a`, `heading_b` | `NORTH` | Starting headings in pair scenarios. |
| `view` | `world` | `world` draws the whole lattice; `follow` keeps a 21 by 21 viewport on the first agent. |
| `cell_size` | `6` | Pixels per cell in the world view. |
| `tick_millis` | `30` | Delay between displayed frames. |
| `steps_per_tick` | `10` | Simulation ticks per displayed frame. |

### Agent State

| Variable | Type | Interaction |
|---|---|---|
| $p_t$ | Position | Selects the occupied cell that every rule reads. |
| $h_t$ | Pointing direction | Defines forward, backward, left, and right for every movement action. |
| $(r_1,\ldots,r_K)$ | Ordered rules | Evaluated in order; the first effective outcome ends the tick. |

### Cell and Outcome Variables

| Variable | Meaning and interaction |
|---|---|
| $\sigma_t(x)$ | Cell state. Read by rules and written by outcomes. |
| $m_t(x)$ | Cell magnitude. Read by rules and written by outcomes; used as the color index by turmites. |
| $h^{\text{set}}$ | Absolute direction requested by an outcome. Applied before the action. |
| $\alpha$ | Movement action, interpreted relative to the direction after $h^{\text{set}}$. |
| $s$ | Requested state write for the occupied cell. |
| $\mu$ | Requested magnitude write for the occupied cell. |
| $k^{*}$ | Index of the first rule whose outcome has an effect. |
| $\beta$ | Boundary operator, either wrap or clamp. |

The main relationships for the default toggle pair are:

$$
\sigma(p)=0
\Rightarrow h'=h+1,\;\sigma(p)\leftarrow 1
$$

$$
\sigma(p)=1
\Rightarrow h'=h-1,\;\sigma(p)\leftarrow 0
$$

$$
p'=\beta\left(p+\delta(h')\right)
$$

The occupied cell's state decides the turn, the turn decides the next cell, and the flipped trail changes every later decision.

## Scenarios

| `scenario` | Agents |
|---|---|
| `single-ant` | One Langton ant at the center facing north. |
| `ant-pair` | Two Langton ants. The second starts at offset (`pair_dx`, `pair_dy`). |
| `mirror-pair` | A Langton ant and a mirrored Langton ant at the same offset. |
| `ant-and-builder` | A Langton ant and a builder at the same offset. |
| `colony` | `agent_count` Langton ants at seeded random positions and headings. |
| `mixed-colony` | `agent_count` agents: `builder_count` builders, `eraser_count` erasers, and Langton ants for the rest. |
| `turmite` | One multi-color agent with turn string `turns`. |

Agents update one at a time in the order they were placed. Several agents may share a cell; each reads the cell as left by the agents before it.

## Multi-Agent Results

The following results come from headless runs of the same update rules. Positions are relative to the first agent.

### Two Langton Ants

A single Langton ant always escapes to infinity. Two ants often do not: they can clean up after each other and return to the empty starting state.

Each Langton step can be undone, and running the agents in a fixed order keeps that property, so the two-ant update is invertible. An invertible map that stays within a bounded region must eventually repeat a state, and invertibility forces that repeated state to be the starting one. For any number of Langton or mirrored Langton agents, a bounded run is exactly a run that returns to its starting state.

Across every relative offset within 8 cells and all 16 heading pairs (4608 placements, 100,000 ticks each on an effectively unbounded lattice):

| Starting distance | Placements | Return to empty grid | Unresolved |
|---:|---:|---:|---:|
| 1 | 128 | 37.5% | 16 |
| 2 | 256 | 42.2% | 20 |
| 3 | 384 | 40.6% | 36 |
| 4 | 512 | 43.8% | 32 |
| 5 | 640 | 41.3% | 44 |
| 6 | 768 | 45.3% | 24 |
| 7 | 896 | 45.5% | 12 |
| 8 | 1024 | 43.0% | 36 |

Unresolved placements neither returned nor moved more than 300 cells from the start within 100,000 ticks; all others escaped. Return times range from 16 ticks (offset $(-2,1)$, headings east and west) to 34,616 ticks, with a median of 1136. Sampling 64 placements per distance along the axes and diagonals, the return fraction falls with distance: 50% at 12 cells, 47% at 16, 31% at 24, 22% at 32, 19% at 48, and none at 64. Ants that start far enough apart build their highways before they meet.

The `ant-pair` default, offset $(3,2)$ with both ants facing north, returns to the empty grid at tick 4724.

### Mixed Pairs

For offsets within 4 cells and all heading pairs (1280 placements):

| Pair | Outcome |
|---|---|
| Langton and Langton | 41.9% return to the empty grid. |
| Langton and mirrored Langton | 1.9% return, all within 8 to 16 ticks. The rest escape. |
| Langton and builder | 58% stay within 50 cells for 20,000 ticks; 608 of those 740 settle into an exact period-4 cycle. |
| Langton and eraser | Nearly all escape. |

In the period-4 cycle the ant and the builder circle a 2 by 2 block together. The ant disables cells as it passes and the builder activates them again, so the block persists only while both keep moving. Neither agent produces a bounded structure alone. The `ant-and-builder` default settles into this cycle with 40 activated cells.

### Jamming on Clamped Lattices

On a clamped lattice, a Langton colony either freezes or keeps mixing. A colony counts as frozen when every agent stays inside a 4 by 4 box for 1000 ticks. Runs last 200,000 ticks on the two smaller lattices and 800,000 on the largest.

| Agents | 51 by 51 | 101 by 101 | 201 by 201 |
|---:|---:|---:|---:|
| 4 | 17/20 | 19/20 | 8/10 |
| 8 | 15/20 | 16/20 | 5/10 |
| 10 | 8/20 | 7/20 | 4/10 |
| 12 | 0/20 | 0/20 | 1/10 |
| 16 | 0/20 | 0/20 | 0/10 |

Frozen agents sit in corner traps or circle 4-cell loops beside the corners, sometimes two agents on the same loop. The threshold of about 10 to 12 agents is nearly the same on all three lattices, which points to the corners, not the area, as the limit. Above it, activated density settles near 0.50.

### Composition Sets Density

In 32-agent colonies on a wrapped 101 by 101 lattice, replacing Langton ants with builders or erasers moves the long-run activated density (mean of the second half of 100,000 ticks, 3 seeds):

| Replaced agents | Builders | Erasers |
|---:|---:|---:|
| 0 | 0.500 | 0.500 |
| 4 | 0.611 | 0.387 |
| 8 | 0.715 | 0.277 |
| 16 | 0.854 | 0.135 |
| 24 | 0.908 | 0.059 |
| 32 | 0.590 | 0.000 |

Seed-to-seed spread is below 0.01 except for builder-only colonies. Builders alone stall at 0.59 because a builder on an activated track walks straight and stops building; it needs ants to break up its tracks.

Walls remove most of the effect. With 8 of 32 agents replaced on a clamped lattice, density is 0.536 with builders and 0.458 with erasers. A builder facing a wall on an activated cell, or an eraser facing a wall on a disabled cell, steps forward, is blocked, and repeats the same move until another agent flips its cell.

### The 196 Single-Cell Tables

Every table that writes a state and takes one of the seven actions for each cell state was run from the empty 101 by 101 lattice. After 30,000 ticks, the cells visited over the next 20,000 ticks are:

| Cells visited | Clamped | Wrapped |
|---|---:|---:|
| 4 or fewer | 186 | 132 |
| One row or column | 6 | 58 |
| More | 4 | 6 |

On the clamped lattice, the four wide explorers are two mirror pairs that step backward on one cell state. On an unbounded lattice they draw straight lines, so their behavior on the clamped lattice comes from bouncing off the walls. Langton's ant is not among them, because it is trapped in a corner by then. On the wrapped lattice, the explorers are those four plus Langton's ant and its mirror.

### Turmites

Single turmites on a wrapped 401 by 401 lattice for 100,000 ticks:

| Turns | Behavior |
|---|---|
| `LLRR` | Stays compact (40 by 52 cells) and passes through mirror-symmetric states repeatedly. |
| `LRRL` | Also returns to mirror-symmetric states. |
| `LRRRRRLLR` | Fills a growing square, 132 by 132 cells. |
| `LLRRRLRLRLLR` | Builds a highway. |

## Boundary Behavior

Under wrapping, an agent that crosses an edge reappears on the opposite edge. The toggle pair is then a bijection of the finite state space, so every orbit is periodic and the initial empty lattice eventually recurs.

Under clamping, a blocked move leaves the agent on its cell while the direction and the cell state still change. Two different prior states can then produce the same next state, so information is lost at the edge. Any corner at which the current and next directions both point outward is a permanent period-two trap; edges that are not corners cannot trap the agent.

