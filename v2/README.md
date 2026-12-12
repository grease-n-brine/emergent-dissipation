# Ordered Local Rules on a Two-State Lattice

> **Project Status: ACTIVE.** This is the primary research line. The first single-agent experiment is complete; rule enumeration, data export, and multi-agent experiments are in progress.

A Java simulation investigating how much spatial structure a short, ordered list of deterministic local rules can produce when an agent observes only the cell beneath it.

The default experiment contains one agent on a 101 by 101 lattice with clamped edges. The agent starts at the center cell $(50,50)$ facing north, and every cell starts disabled with zero magnitude.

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
javac -d /tmp/ordered-local-rules-classes $(find shared/src/main/java v2/staterule/src/main/java -name '*.java')
java -cp /tmp/ordered-local-rules-classes greasenbrine.staterule.StateRule
```

The launch command requires a graphical macOS session. The default experiment is defined in code; `staterule/src/main/resources/config/V2-StateRule.ini` is not yet read by the simulation.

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

Magnitude is stored separately so that it cannot act as a hidden third state. The current experiments hold it at $0$.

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

```java
Rule activateAndTurnRight = (agent, cell) -> {
    if (cell.isDisabled() && cell.getMagnitude() == 0.0) {
        return RuleOutcome.moveAndUpdate(
                MovementAction2D.TURN_RIGHT_AND_FORWARD,
                CellState.ACTIVATED,
                0.0);
    }
    return RuleOutcome.none();
};

Rule deactivateAndTurnLeft = (agent, cell) -> {
    if (cell.isActivated()) {
        return RuleOutcome.moveAndUpdate(
                MovementAction2D.TURN_LEFT_AND_FORWARD,
                CellState.DISABLED,
                0.0);
    }
    return RuleOutcome.none();
};
```

## Variable Reference

The following variables separate experiment configuration from agent state and rule outcomes.

### Experiment Configuration

| Variable | Default | Role |
|---|---:|---|
| World width $W$ | `101` | Sets the number of lattice columns. |
| World height $H$ | `101` | Sets the number of lattice rows. |
| Boundary policy | `CLAMP` | Resolves moves that leave the lattice. |
| Agent count | `1` | Sets the number of rule-carrying agents. |
| Start position | `(50, 50)` | Places the agent at the lattice center. |
| Start direction | `NORTH` | Sets the initial pointing direction. |
| Initial cell state | `DISABLED` | Sets every cell's starting state. |
| Initial magnitude | `0.0` | Sets every cell's starting magnitude. |
| Viewport | `21 x 21` | Sets the displayed region kept around the agent. |
| Display interval | `650 ms` | Sets the wall-clock delay between displayed ticks. |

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
| $m_t(x)$ | Cell magnitude. Read by rules and written by outcomes; currently held at $0$. |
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

## Boundary Behavior

Under wrapping, an agent that crosses an edge reappears on the opposite edge. The toggle pair is then a bijection of the finite state space, so every orbit is periodic and the initial empty lattice eventually recurs.

Under clamping, a blocked move leaves the agent on its cell while the direction and the cell state still change. Two different prior states can then produce the same next state, so information is lost at the edge. Any corner at which the current and next directions both point outward is a permanent period-two trap; edges that are not corners cannot trap the agent.

