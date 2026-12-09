# Emergent Dissipation: Stability-Modulated Brownian Node Dynamics

A toy simulation in Java studying whether stability-modulated energy leakage, agitation-controlled Brownian motion, dormant-node recovery, and stability-compatible bonds produce emergent spatial organization.

The model keeps a single causal chain: stability regulates leakage and motion, energy determines survival, position determines encounters, and compatible nodes may form bonds.

---

## Research Thesis

The local rules are intentionally simple. Each node initializes at an intermediate stability value, then spends energy to move toward the nearest whole endpoint, $0$ or $1$. More agitated nodes lose energy and move faster. Active nodes may donate energy to nearby dormant nodes, and compatible nodes may form persistent bonds.

The research question is whether these local rules produce spatial organization that is not apparent from the individual equations.

---

## Core Mechanics

The model is defined by four forms of state:

- **Energy:** determines whether a node is active or dormant.
- **Stability:** determines leakage, motion speed, and bond compatibility.
- **Position and velocity:** determine movement and candidate encounters.
- **Bonds:** represent persistent relationships between compatible nearby nodes.
- **Clusters:** aggregate bonded nodes into one collective stability and heading state.

The soft energy capacity defines the maximum stored energy and does not control individual motion.

## Per-Tick Execution Pipeline

```text
Configuration
  ↓
Node state
  ↓
Stability policy   → nearest endpoint + energy cost
  ↓
Motion policy      → agitation-controlled speed + heading
  ↓
Spatial update     → position + boundary reflection
  ↓
Interaction policy → dormant-node recovery + pair bonds
  ↓
Cluster policy     → pooled energy + weighted heading
```

Dissipation determines survival. Stability quantization determines whether a node spends energy to approach $0$ or $1$. Motion determines exploration. Spatial update determines encounters. Interaction policy applies two local rules: active nodes may revive nearby dormant nodes, and compatible active nodes may form persistent bonds. Cluster policy combines bonded nodes into a collective stability state and a stability-weighted heading.

# Mathematical Definitions

## Units and Conventions

The first experiment uses a discrete, bidimensional grid environment.

- **Tick:** one update cycle; the state at tick $t$ advances to $t+1$.
- **Position:** arbitrary Cartesian simulation units, denoted by `position units`.
- **Distance:** Euclidean position units.
- **Velocity:** position units per tick.
- **Energy:** arbitrary internal currency units, denoted by `energy units`.
- **Leakage:** energy units per tick.
- **Stability and agitation:** dimensionless values in $[0,1]$.
- **Stability quantization gain:** dimensionless strength per tick.
- **Stability quantization cost:** energy units per stability-unit change.
- **Transfer amount:** energy units per interaction.
- **Transfer radius:** position units.
- **Activation and donor thresholds:** energy units.
- **Angles:** radians.
- **Cluster direction gain:** dimensionless heading weight.
- **Cluster stability gain:** dimensionless aggregate stability bonus.
- **Cluster leakage retention:** fraction controlling reduced cluster leakage.

## Node State

For each active Node $i$ at tick $t$, the state consists of:

- Energy $E_i(t) \geq 0$, measured in energy units.
- Stability $S_i(t) \in [0,1]$, dimensionless.
- Soft energy capacity $E_i^{\text{soft}}>0$, used as a maximum reference for transfer and storage.
- Position $\mathbf{x}_i(t) \in \mathbb{R}^2$, measured in position units.
- Velocity $\mathbf{v}_i(t) \in \mathbb{R}^2$, measured in position units per tick.
- Bond set $N_i(t)$, containing nodes connected to $i$.

Agitation is the complement of stability:

$$A_i(t)=1-S_i(t)$$

Agitated nodes expend energy more quickly and use greater jitter speed.

## Existence, Leakage, and Dormancy

For Node $i$, stability defines agitation:

$$A_i(t)=1-S_i(t)$$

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

Each Node donates or receives at most once per tick. This rule does not depend on affinity, stability compatibility, or existing bonds. The donor floor prevents an active Node from donating to depletion, and the soft limit prevents a dormant Node from receiving above its capacity.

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

## Pair Compatibility and Bonds

Pairs within a bonding radius are candidates for a persistent bond.

A node is eligible to bond only when it is active and has enough energy to participate. The bond decision is otherwise based on stability compatibility:

$$C_{ij}(t)=1-|S_i(t)-S_j(t)|$$

where $C_{ij}(t)\in[0,1]$. Values near $1$ indicate similar stability; values near $0$ indicate strongly different stability.

A candidate pair must satisfy:

$$\lVert\mathbf{x}_i(t)-\mathbf{x}_j(t)\rVert\leq r_{\text{bond}}$$

and:

$$C_{ij}(t)>C_{\text{bond}}$$

The pair is accepted only when both nodes are active and remain above the configured minimum participation energy.

Energy determines whether a node can participate, and stability determines whether the pair is compatible.

## Stability Quantization

Each Node is drawn toward the nearest whole stability value:

$$T_i(t)=\operatorname{round}(S_i(t))$$

where $T_i(t)$ is either $0$ or $1$. The remaining gap is:

$$G_i(t)=|T_i(t)-S_i(t)|$$

The Node's fractional energy provides drive:

$$D_i(t)=\min\left(1,\frac{E_i(t)}{E_i^{\text{soft}}}\right)$$

The proposed stability change is:

$$\Delta S_i(t)=G_i(t)g_{\text{quantize}}D_i(t)$$

where $g_{\text{quantize}}>0$ controls quantization strength. The change is bounded by the available gap and the energy required to realize it:

$$\Delta S_i(t)=\min\left(G_i(t),\frac{E_i(t)}{c_{\text{quantize}}},G_i(t)g_{\text{quantize}}D_i(t)\right)$$

The cost is:

$$C_i^{\text{quantize}}(t)=c_{\text{quantize}}\Delta S_i(t)$$

The stability update is:

$$S_i(t+1)=S_i(t)+\operatorname{sign}(T_i(t)-S_i(t))\Delta S_i(t)$$

$$E_i(t+1)=E_i(t)-C_i^{\text{quantize}}(t)$$

A node is allowed to become exactly $0$ or $1$. Stability then remains at that endpoint without further quantization cost.

Nodes that remain fractional do not attain a whole-number endpoint. Their fractional stability can still match nearby nodes through the stability compatibility score, allowing them to participate in bonds while the endpoint nodes act as more stable, lower-agitation anchors.

# Interaction and Recovery

Dormant-node recovery is implemented as direct node-to-node energy transfer. It requires proximity, a donor floor, and a recipient activation threshold.

A persistent bond requires proximity, participation energy, and stability compatibility. Compatible bonded nodes form a cluster with aggregate stability, pooled energy, and a stability-weighted heading.

The complete cycle is: dissipation creates scarcity, motion creates encounters, energy transfer restores activity, compatible proximity creates bonds, and pooled cluster energy reduces collective leakage.

## Cluster Dynamics

A cluster is a persistent component formed by compatible bonded nodes. It has a member set, aggregate stability, total energy, and a collective heading.

The stability-weighted cluster stability is:

$$S_C(t)=\frac{\sum_{i\in C(t)}S_i(t)^2}{\sum_{i\in C(t)}S_i(t)}$$

The pooled fractional energy of the cluster is:

$$f_C(t)=\frac{\sum_{i\in C(t)}E_i(t)}{\sum_{i\in C(t)}E_i^{\text{soft}}}$$

Pooled energy raises effective cluster stability:

$$S_C^{\text{eff}}(t)=\min\left(1,S_C(t)+g_C f_C(t)\right)$$

where $g_C$ controls the aggregate-energy benefit.

The cluster member leakage scale is:

$$m_C(t)=\max\left(m_{\min},1-r_C S_C^{\text{eff}}(t)\right)$$

where $r_C$ is the cluster leakage-retention gain and $m_{\min}$ prevents cluster leakage from reaching zero. Each member $i$ therefore incurs:

$$L_i^{C}(t)=m_C(t)L_i(t)$$

Cluster heading is the stability-weighted average of member velocity directions:

$$\mathbf{b}_C(t)=\operatorname{normalize}\left(\sum_{i\in C(t)}S_i(t)rac{\mathbf{v}_i(t)}{\lVert\mathbf{v}_i(t)\rVert}\right)$$

Members blend this collective heading with their seeded Brownian heading. The blend gain is $g_{C}^{\text{direction}}$; larger values make stable-cluster members follow the collective direction more strongly.

This gives clusters a reason to persist: pooled energy increases effective stability, effective stability reduces leakage, and stability-weighted heading gives the cluster a coherent direction.