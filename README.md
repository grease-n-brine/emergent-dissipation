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

Leakage does not represent energy that disappears without purpose. A portion of stability-modulated leakage pays for maintaining activity and for realized movement.

The first experiment uses a two-dimensional continuous state space:

$$
\mathbf{x}_i(t)=
\begin{bmatrix}x_i(t)\\y_i(t)\end{bmatrix}
\in\mathbb{R}^2
$$

Each Node also stores velocity:

$$
\mathbf{v}_i(t)=
\begin{bmatrix}v_{i,x}(t)\\v_{i,y}(t)\end{bmatrix}
\in\mathbb{R}^2
$$

Velocity provides directional persistence. It is not replaced by a completely independent direction at every tick, because persistent motion gives attraction and eventual bond formation a coherent structure to act upon.

### Agitation-Dependent Desired Speed

The desired movement speed is tuned from Node state:

$$
v_i^{\text{desired}}(t)
=
v_{\text{baseline}}+g_{\text{agitation}}A_i(t)
$$

where:

- $v_{\text{baseline}}>0$ is the baseline desired speed per tick.
- $g_{\text{agitation}}\geq 0$ is the additional speed gained from one unit of agitation.
- $A_i(t)=1-S_i(t)$ is agitation.

This makes speed a gain-tuned function of stability. The resulting velocity can be shortened according to available energy, but it is not an independent random magnitude.

### Seeded Brownian Steering

At each tick, a seeded angular perturbation is sampled relative to the current heading:

$$
\theta_i^{\text{noise}}(t)\sim U(-\theta_{\max},\theta_{\max})
$$

The parameter $\theta_{\max}\in[0,\pi]$ limits how sharply a Node can turn in one tick. A small value produces persistent directional motion. A large value produces more irregular motion.

If the Node has velocity, its current heading is:

$$
\phi_i(t)
=
\operatorname{atan2}
\left(v_{i,y}(t),v_{i,x}(t)\right)
$$

The proposed Brownian heading is:

$$
\phi_i^{\text{Brownian}}(t)
=
\phi_i(t)+\theta_i^{\text{noise}}(t)
$$

Its unit direction vector is:

$$
\mathbf{b}_i^{\text{Brownian}}(t)
=
\begin{bmatrix}
\cos\phi_i^{\text{Brownian}}(t)\\
\sin\phi_i^{\text{Brownian}}(t)
\end{bmatrix}
$$

If the Node has no velocity, it uses a fresh seeded heading:

$$
\phi_i^{\text{Brownian}}(t)\sim U(0,2\pi)
$$

and the same unit-vector construction applies.

Selective attraction can later add a target direction $\mathbf{b}_i^{\text{attract}}(t)$:

$$
\mathbf{b}_i^{\text{target}}(t)
=
\operatorname{normalize}
\left(
\mathbf{b}_i^{\text{Brownian}}(t)
+
g_i^{\text{attract}}\mathbf{b}_i^{\text{attract}}(t)
\right)
$$

where $g_i^{\text{attract}}\geq0$ controls the strength of attraction relative to Brownian steering. For the first motion experiment, $g_i^{\text{attract}}=0$.

The target velocity is:

$$
\mathbf{v}_i^{\text{target}}(t)
=
v_i^{\text{desired}}(t)
\mathbf{b}_i^{\text{target}}(t)
$$

A Node therefore retains prior direction, experiences only bounded angular perturbation, and can later change course toward compatible neighbors. This reduces random restructuring while preserving reproducible Brownian exploration.

### Motion Energy and Speed Limiting

Compulsory leakage is reserved before motion:

$$
L_i^{\text{compulsory}}(t)
=
l_{\min}+A_i(t)l_{\text{unstable}}
$$

The energy available for movement is:

$$
B_i^{\text{motion}}(t)
=
\max\left(0,E_i(t)-L_i^{\text{compulsory}}(t)-B_i^{\text{safety}}\right)
$$

where $B_i^{\text{safety}}\geq0$ is an optional energy reserve retained after compulsory leakage.

The desired motion cost is:

$$
K_i^{\text{desired}}(t)
=
k_{\text{motion}}
\lVert\mathbf{v}_i^{\text{target}}(t)\rVert
$$

where $k_{\text{motion}}>0$ is the energy cost per position unit moved.

If the desired cost exceeds the available movement energy, the target velocity is shortened uniformly:

$$
r_i(t)
=
\min\left(1,
\frac{B_i^{\text{motion}}(t)}
{K_i^{\text{desired}}(t)}
\right)
$$

The realized velocity is:

$$
\mathbf{v}_i(t+1)
=
r_i(t)\mathbf{v}_i^{\text{target}}(t)
$$

and the position update is:

$$
\mathbf{x}_i(t+1)
=
\mathbf{x}_i(t)+\mathbf{v}_i(t+1)
$$

The realized motion cost is:

$$
K_i^{\text{realized}}(t)
=
r_i(t)K_i^{\text{desired}}(t)
$$

Total leakage for the tick is:

$$
L_i(t)
=
L_i^{\text{compulsory}}(t)
+
K_i^{\text{realized}}(t)
$$

### Consequences

1. $v_{\text{baseline}}$ gives every active Node baseline motion.
2. $g_{\text{agitation}}$ increases desired speed as stability decreases.
3. $\rho_i$ controls persistence of prior velocity.
4. $\theta_{\max}$ controls the severity of random steering.
5. Available energy limits velocity but does not create negative energy.
6. Realized velocity determines both position and motion cost.

Stable Nodes combine lower leakage with controlled, persistent motion. Highly agitated Nodes can demand more speed and produce larger mandatory movement leakage, potentially losing energy more quickly. Later, attraction and compatibility terms can be added to the target-velocity calculation without replacing the velocity and Brownian-motion system.