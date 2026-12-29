# Ordered Local Rules on a Two-State Lattice

> **Project Status: Under Development.** V2 studies how deterministic agents and local rules produce persistent structure on a finite lattice.

Each cell has a binary state and a finite scalar magnitude. Disabled and activated denote state $0$ and $1$, while magnitude remains independent and can represent an additional local value such as color or age.

Agents have an integer position and a four-direction heading. Each update reads the occupied cell and applies the agent's rule. Agents are processed in insertion order, so later agents can observe cell writes made earlier in the same tick.

Opposite edges join, giving the lattice wrapped boundary conditions.

## Langton's Ant

A disabled cell is activated and the ant turns right. An activated cell is disabled and the ant turns left. In both cases, the ant moves forward using the new heading.

Let $\sigma_t(x)$ be the binary state of cell $x$ at tick $t$, $p_t$ the ant's position, and $h_t$ its heading. The occupied cell is toggled:

$$\sigma_{t+1}(p_t)=1-\sigma_t(p_t).$$

The heading update is

$$h_{t+1}=h_t+1-2\sigma_t(p_t)\pmod 4,$$

and the next position is

$$p_{t+1}=B\left(p_t+\delta(h_{t+1})\right)$$
where
$$B(x,y)=(x\bmod W,y\bmod H).$$

The state before the flip determines the turn.