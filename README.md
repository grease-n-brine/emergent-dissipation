# Emergent Dissipation: Stability-Modulated Brownian Node Dynamics

A toy simulation in Java investigating whether stability-modulated leakage, energy-stability conversion, Brownian motion, dormant-node recovery, and spatial cluster assembly can produce emergent organization.

Nodes do not move stability toward arbitrary whole-number states. Intrinsic stability remains fixed. Nodes instead decide whether to contribute, purchase, retain, or shed stability, allowing nearby nodes to assemble clusters whose aggregate stability approaches $1$.

---

## Research Thesis

The local rules are intentionally simple: nodes carry fixed intrinsic stability and movable energy; stability and energy can be exchanged at high cost; nearby nodes can pool stability and energy; and sufficiently stable clusters leak energy more slowly than isolated nodes.

The central experiment is whether availability, proximity, willingness, and the energy cost of stability create meaningful structures. The model does not assume that every node is compatible or that every nearby node joins a cluster.

---

## Core Mechanics

The model has five forms of state:

- **Energy:** determines whether a node remains active and whether it can purchase stability.
- **Intrinsic stability:** is fixed for a node and measures the stability it can contribute.
- **Effective stability:** includes purchased stability used by a node or cluster.
- **Position and velocity:** determine encounters and cluster formation.
- **Cluster membership:** combines nearby nodes and their available stability and energy.

## Per-Tick Execution Pipeline

```text
Configuration
  ↓
Node state
  ↓
Dissipation policy → intrinsic stability + effective stability
  ↓
Energy-stability conversion → purchase or shed stability
  ↓
Motion policy → agitation-controlled speed + heading
  ↓
Spatial update → position + boundary reflection
  ↓
Interaction policy → dormant-node recovery + cluster candidates
  ↓
Cluster policy → available stability, pooled energy, and shared leakage
```

Dissipation uses intrinsic and effective stability. Conversion changes stability and energy in opposite directions. Motion determines exploration. Spatial update determines encounters. Interaction policy revives nearby dormant nodes and evaluates cluster candidates. Cluster policy assembles only nodes that are nearby, available, sufficiently energetic, and willing to participate.

# Mathematical Definitions

## Units and Conventions

The experiment uses a discrete, two-dimensional simulation.

- **Tick:** one update cycle; state at tick $t$ advances to $t+1$.
- **Position:** Cartesian position units.
- **Velocity:** position units per tick.
- **Energy:** arbitrary energy units.
- **Stability:** dimensionless values in $[0,1]$ for intrinsic stability.
- **Purchased stability:** dimensionless stability units retained within a node or cluster.
- **Transfer radius and cluster radius:** position units.
- **Energy-to-stability cost:** energy units per stability unit.
- **Stability-to-energy yield:** energy units per stability unit.
- **Angles:** radians.

## Node State

For each active Node $i$ at tick $t$, the state consists of:

- Energy $E_i(t) \geq 0$, measured in energy units.
- Intrinsic stability $S_i(t) \in [0,1]$, dimensionless and fixed by the node's initial state.
- Purchased stability $P_i(t) \geq 0$, dimensionless stability acquired through energy conversion.
- Effective stability $S_i^{\text{eff}}(t)=S_i(t)+P_i(t)$, bounded when used in equations.
- Soft energy capacity $E_i^{\text{soft}}>0$, used as a storage bound.
- Position $\mathbf{x}_i(t) \in \mathbb{R}^2$, measured in position units.
- Velocity $\mathbf{v}_i(t) \in \mathbb{R}^2$, measured in position units per tick.
- Cluster membership $C_i(t)$, when the node participates in a cluster.

Intrinsic stability does not change toward $0$ or $1$. A node with $S_i=0.17$ remains $0.17$; it can contribute that stability and may also choose to purchase additional stability or shed purchased stability.

Agitation is determined by effective stability:

$$A_i(t)=1-\min\left(1,S_i^{\text{eff}}(t)\right)$$

Purchased stability therefore lowers agitation, leakage, and jitter speed. It has an energy cost and can be converted back into energy when the node chooses to shed it.

## Existence, Leakage, and Dormancy

For Node $i$, effective stability defines agitation:

$$A_i(t)=1-\min\left(1,S_i(t)+P_i(t)\right)$$

Stability-modulated leakage is:

$$L_i(t)=l_{\min}+A_i(t)l_{\text{unstable}}$$

where $l_{\min}\geq0$ and $l_{\text{unstable}}>0$ are measured in energy units per tick. The Node subtracts only this leakage:

$$E_i(t+1)=\max\left(0,E_i(t)-L_i(t)\right)$$

If $E_i(t+1)=0$, the Node becomes dormant. A dormant Node retains its position and has zero velocity. It does not move or leak energy.

### Dormant-Node Energy Transfer

After all active Nodes update and reflect at the boundary, an active donor $i$ may transfer energy to a nearby dormant Node $j$.

Transfer is eligible only when:

$$\lVert\mathbf{x}_i(t)-\mathbf{x}_j(t)\rVert\leq r_{\text{transfer}}$$

and:

$$E_i(t)-\delta>E_{\text{donor}}$$

where $\delta$ is the transfer amount and $E_{\text{donor}}$ is the donor floor.

The bounded transfer is:

$$E_i(t+1)=E_i(t)-\delta$$

$$E_j(t+1)=\min\left(E_j^{\text{soft}},E_j(t)+\delta\right)$$

A dormant Node becomes active when its accumulated energy reaches the reactivation threshold:

$$E_j(t+1)\geq E_{\text{reactivate}} \Rightarrow j\text{ becomes active}$$

Each Node donates or receives at most once per tick. This rule is independent of cluster membership and availability. The donor floor prevents an active Node from donating to depletion, and the soft limit prevents a dormant Node from receiving above its capacity.

## Brownian Motion

For a two-dimensional position and velocity:

$$\mathbf{x}_i(t)=(x_i(t),y_i(t))^{\top}, \qquad \mathbf{v}_i(t)=(v_{i,x}(t),v_{i,y}(t))^{\top}$$

Agitation controls jitter speed directly:

$$v_i^{\text{jitter}}(t)=\min\left(v_{\max},v_{\text{base}}+A_i(t)g_{\text{motion}}\right)$$

where $v_{\text{base}}$ is the baseline speed, $g_{\text{motion}}$ is the agitation-to-speed gain, and $v_{\max}$ is the maximum speed. The soft energy limit does not participate in motion.

At each tick, a seeded angular perturbation is sampled relative to the current heading:

$$\theta_i^{\text{noise}}(t)\sim U(-\theta_{\max},\theta_{\max})$$

If the Node has velocity, its heading is:

$$\phi_i(t)=\operatorname{atan2}(v_{i,y}(t),v_{i,x}(t))$$

and the proposed heading is:

$$\phi_i^{\text{Brownian}}(t)=\phi_i(t)+\theta_i^{\text{noise}}(t)$$

If the Node has no velocity, it samples:

$$\phi_i^{\text{Brownian}}(t)\sim U(0,2\pi)$$

The unit direction and position update are:

$$\mathbf{b}_i^{\text{Brownian}}(t)=\left(\cos\phi_i^{\text{Brownian}}(t),\sin\phi_i^{\text{Brownian}}(t)\right)^{\top}$$

$$\mathbf{v}_i(t+1)=v_i^{\text{jitter}}(t)\mathbf{b}_i^{\text{Brownian}}(t)$$

$$\mathbf{x}_i(t+1)=\mathbf{x}_i(t)+\mathbf{v}_i(t+1)$$

Movement incurs no additional energy cost. A Node reflects off the simulation boundary by reversing the velocity component normal to the boundary.

The Brownian motion remains reproducible by design.

## Cluster Availability

A node is eligible for cluster formation when it is active and has sufficient energy to participate. It must also be inside the cluster radius and willing to contribute stability.

Availability is an explicit local state:

$$W_i(t)=1$$

when a node participates, and $W_i(t)=0$ when it retains or sheds stability independently. Nodes may change availability as energy or purchased stability changes.

A cluster candidate is therefore limited by proximity, availability, energy, and aggregate stability capacity:

$$S_C(t)=\min\left(1,\sum_{i\in C(t)}W_i(t)C_i(t)\right)$$

No pairwise compatibility score is required. The model combines node contributions directly. Small stability values fill small gaps, while nodes near $1$ can complete a cluster with fewer members.

## Energy-Stability Conversion

Intrinsic stability $S_i(t)$ is fixed. Purchased stability $P_i(t)$ is additional stability that a node may acquire or shed.

Converting energy into stability is expensive:

$$\Delta P_i(t)=\frac{\Delta E_i^{E\rightarrow S}(t)}{k_{E\rightarrow S}}$$

$$E_i(t+1)=E_i(t)-\Delta E_i^{E\rightarrow S}(t)$$

$$P_i(t+1)=P_i(t)+\Delta P_i(t)$$

where $k_{E\rightarrow S}>0$ is the energy cost of one stability unit.

A node may instead shed purchased stability and recover energy:

$$\Delta E_i^{S\rightarrow E}(t)=k_{S\rightarrow E}\Delta P_i^{\text{shed}}(t)$$

$$P_i(t+1)=P_i(t)-\Delta P_i^{\text{shed}}(t)$$

$$E_i(t+1)=\min\left(E_i^{\text{soft}},E_i(t)+\Delta E_i^{S\rightarrow E}(t)\right)$$

The model is intentionally asymmetric:

$$k_{E\rightarrow S}>k_{S\rightarrow E}$$

Purchasing stability costs more energy than shedding stability recovers. This is a dissipative conversion and preserves energy as a limiting resource.

## Cluster Formation

A cluster candidate contains active nodes within a cluster radius:

$$\lVert\mathbf{x}_i(t)-\mathbf{x}_j(t)\rVert\leq r_{\text{cluster}}$$

A node may participate only when it is active, has enough energy, is available, and is willing to contribute stability.

Each available node contributes intrinsic stability and, if purchased, stability it has reserved for the cluster:

$$C_i(t)=S_i(t)+P_i^{C}(t)$$

For candidate cluster $C$, aggregate stability is:

$$S_C(t)=\min\left(1,\sum_{i\in C(t)}C_i(t)\right)$$

Thus, nodes with stability $0.17$ and $0.83$ combine directly toward a complete cluster:

$$0.17+0.83=1$$

Fractional stability can fill only the remaining gap:

$$C_i^{\text{accepted}}(t)=\min\left(C_i(t),1-S_C^{\text{before}}(t)\right)$$

A cluster reaches its complete state when:

$$S_C(t)=1$$

An incomplete cluster may contain nodes whose stability sum is below $1$. Radius, availability, energy, and willingness determine which nodes enter before the aggregate is complete.

A node that chooses to retain stability can remain outside the cluster. A node that has purchased stability can contribute it, while a node that sheds purchased stability reduces its cluster contribution and converts stability back into energy.

# Interaction and Recovery

Dormant-node recovery is implemented as direct node-to-node energy transfer. It requires proximity, a donor floor, and a recipient activation threshold.

A cluster requires proximity, participation energy, availability, willingness, and remaining stability capacity. Nodes contribute intrinsic and purchased stability directly.

The complete cycle is: dissipation creates scarcity, motion creates encounters, energy transfer restores activity, nearby nodes contribute stability, and clusters pool energy and reduce collective leakage.

## Cluster Dynamics

A cluster is a persistent set of nearby nodes that contribute stability and pool energy. It acts as one collective entity rather than as a separate sum of independently leaking nodes.

Cluster aggregate energy is:

$$E_C(t)=\sum_{i\in C(t)}E_i(t)$$

Cluster soft capacity is:

$$E_C^{\text{soft}}(t)=\sum_{i\in C(t)}E_i^{\text{soft}}$$

Cluster aggregate stability is the sum of accepted node contributions, capped at $1$:

$$S_C(t)=\min\left(1,\sum_{i\in C(t)}C_i(t)\right)$$

Cluster agitation is:

$$A_C(t)=1-S_C(t)$$

The complete-cluster leakage is:

$$L_C(t)=l_{\min}+A_C(t)l_{\text{unstable}}$$

A complete cluster with $S_C=1$ incurs only baseline leakage. An incomplete cluster incurs additional agitation leakage, but less than the sum of independent node leakage.

Cluster energy is updated once:

$$E_C(t+1)=\max\left(0,E_C(t)-L_C(t)\right)$$

If $E_C(t+1)=0$, the cluster becomes inactive and cannot move or form candidates until its member energies are replenished. Dormancy is not a claim that every contributing node became individually depleted; the cluster pool is depleted collectively.

Cluster heading is stability-weighted:

$$\mathbf{b}_C(t)=\operatorname{normalize}\left(\sum_{i\in C(t)}C_i(t)\frac{\mathbf{v}_i(t)}{\lVert\mathbf{v}_i(t)\rVert}\right)$$

Members blend this collective heading with their seeded Brownian heading. A node contributes more strongly to cluster direction when its accepted stability contribution is larger.

Cluster membership is recalculated from radius, availability, energy, and willingness. A node can remain in no cluster, contribute only its intrinsic stability, purchase stability for a cluster, or shed purchased stability and return energy to the system.

A complete cluster has an explicit advantage: total energy is held in one pool and the cluster leaks at the lowest stability-modulated rate. This is the reason clusters can persist longer than isolated nodes.