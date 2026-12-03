# Emergence Beyond the Bare Rules: Stability-Modulated Dissipation, Selective Attraction in Stochastic Node Dynamics

A toy simulation in Java investigating whether minimal local rules (Brownian perturbation, stability-dependent energy leakage, selective attraction toward stabilizing neighbors, and utility-driven edge formation and pruning) can yield emergent mesoscale structures that are richer and harder to summarize than the bare equations suggest on the surface.

This project is built as an evolving, long-horizon research codebase with adaptive metrics and progressive system complexity. Every experiment is designed either to surface an emergent regime worth reporting or to sharpen the instruments used to detect one.

---

## Research Thesis & The Emergence Bet

On paper, the local rules are intentionally plain: a node wanders under Brownian noise, leaks energy at a rate tied to its internal stability, pulls gently toward compatible or stabilizing neighbors, and forms or sheds links under local budget pressure. Yet coupled nonlinear systems often cross thresholds where simple local primitives produce unexpected global organization, such as filaments, branching channels, metastable clusters, rhythmic oscillations, or abrupt phase shifts.

This repository is structured around pursuing that breakthrough honestly without assuming it is even possible to begin with in this scope and framing.

---

## Core Mechanics

### 1. Node & Interaction Domain
- **Node State & Relations:** Nodes carry internal state (such as energy, stability, or local attributes) and optional spatial coordinates or neighbor relations depending on the active experiment. Where spatial or temporal dimensions are used, interactions may be bounded by proximity, reach, internal stability and arbitrary properties that abstractly represent a gradient from positive to negative.
- **Flexible Structure:** Rather than locking every run into a fixed spatial-temporal network assumption, interaction rules can stay abstract or incorporate space and time only where they serve the search for emergent structures.

### 2. Energy, Capacity & Stability-Modulated Decay
- **Energy as Primary Driver:** Energy drives activity, state transitions, attraction, and connection dynamics across the system. These external injections push large amounts of energy into specific regions or nodes, potentially driving a trajectory to maximize stability as unstable structures decay energy at unsustainable rates before being able to form any meaningful structure and are therefore pruned out of the system when they lose all energy.
- **Node Energy Capacity:** Each node has a soft cap around how much energy it can hold, as it may resist applied energy by trying to form connections that dissipate energy efficiently. Energy cannot float around as a substate, it is only an internal dial of each node. Energy can also be directly transferred between two nodes of close proximity.
- **Internal Stability:** An arbitrary bounded metric on each node whose primary role is governing how fast its energy decays.  
- **Stability-Modulated Decay:** Every entity incurs a baseline decay rate per tick scaled by its internal stability.

### 3. Stochastic Diffusion & Selective Attraction
- **Stochastic Perturbation:** A seeded `SplittableRandom` stream drives reproducible random motion or state jitter each step, continuously moving nodes around across time.
- **Selective Attraction:** Nodes experience graded pull toward other nodes whose properties (opposite energy gradients, or compatible state) help move them toward stability. This creates a direct tension between random exploration and selective cohesion.

### 4. Connection Formation, Pruning & Dormancy
- **Cluster Formation:** A node can combine with any number of nodes to hopefully form structures.

# Mathematical Definitions

## Node State

For each Node $i$ at tick $t$, the Node state consists of:

- Energy $E_i(t) \geq 0$, the transferable currency used for existence, motion, and bonding.
- Stability $S_i(t) \in [0,1]$, where $S_i(t)=1$ is maximally stable and $S_i(t)=0$ is maximally unstable.
- Soft energy limit $C_i>0$, the preferred upper bound on stored energy.
- Position $\mathbf{x}_i(t) \in \mathbb{R}^2$ for spatial experiments.
- Bond set $N_i(t)$, containing the Nodes to which $i$ is currently connected.

Agitation is the complement of stability:

$$
A_i(t)=1-S_i(t)
$$

Agitated Nodes expend energy more quickly and thus move around more and may choose to expend energy to seek bonds as a way to regulate their energy.

## Existence, Leakage, and Dormancy

Every active Node incurs baseline leakage of its own internal energy. Stability-modulated leakage for each node *i* at tick *t* is defined in this framework as:

$$
L_i(t)=\left(l_{\min}+A_i(t)l_{\text{unstable}}\right)
$$

where $l_{\min}\geq 0$ and $l_{\text{unstable}}>0$ are leakage coefficients.

A Node that reaches zero energy enters a dormant state:

$$
E_i(t+\Delta t)=0
\;\Rightarrow\;
\text{Node }i\text{ becomes dormant}
$$

Dormant Nodes do not have the energy to move, form bonds, or exchange any. Externally applied energy can bring a dormant mode back to an operational state, which will be defined subsequently.

## Motion as an Energy-Driven Leakage Mechanism

Leakage does not represent energy that simply vanishes for no purpose. Each Node's stability-modulated leakage measures the energy the Node spends on maintaining activity. A portion of that energy becomes stochastic movement, because a Node cannot move or remain agitated without consuming available energy.

At tick $t$, define the desired Brownian displacement of Node $i$ as:

$$
\mathbf{d}_i(t)
=
M_i(t)\sqrt{\Delta t}\boldsymbol{\xi}_i(t)
$$

where $M_i(t)$ is the agitation-dependent motion scale and $\boldsymbol{\xi}_i(t)$ is a seeded two-dimensional standard normal vector.

The Node's willingness to perform this movement produces an action cost:

$$
K_i(t)=k_{\text{motion}}\lVert\mathbf{d}_i(t)\rVert
$$

where $k_{\text{motion}}>0$ is the energy cost per unit of realized displacement.

Stability-modulated leakage therefore consists of both compulsory leakage and the energy allocated to motion:

$$
L_i(t)
=
 l_{\min}+A_i(t)l_{\text{unstable}}+K_i(t)
$$

Here:

- $l_{\min}$ is the baseline cost of existence.
- $A_i(t)l_{\text{unstable}}$ represents extra energetic instability.
- $K_i(t)$ is the dissipative cost of performing Brownian movement.

If the Node lacks sufficient energy for its desired movement, movement is reduced rather than allowed to create negative energy:

$$
\mathbf{u}_i(t)
=
\min\left(1,\frac{E_i(t)}{E_i(t)+K_i(t)}\right)
\mathbf{d}_i(t)
$$

$$
K_i^{\text{realized}}(t)
=
\lVert\mathbf{u}_i(t)\rVert k_{\text{motion}}
$$

The fraction in the movement equation is the fraction of planned movement supported by the Node's available energy. It is $1$ when the Node can afford the full planned displacement and approaches $0$ as energy reaches zero.

The remaining available movement restriction is applied against energy before position updates. Realized movement is therefore a dissipative process: energy leaves the Node, and the energy does not become stored or transferable environmental energy.

This also gives the motion and leakage rules a direct feedback loop:

1. Stability decreases, so agitation increases.
2. Agitation increases the planned Brownian displacement.
3. Larger movement requires more energy.
4. Leakage therefore increases.
5. Loss of energy makes further movement less affordable.
6. If energy reaches zero, the Node becomes dormant.

This mechanism prevents instability from becoming purely stochastic. The Node pays for both the magnitude and frequency of its agitation.