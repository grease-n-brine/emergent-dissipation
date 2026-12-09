# Emergent Dissipation: Stability-Modulated Brownian Node Dynamics

A Java simulation investigating whether stability-dependent leakage, energy-stability conversion, and cluster assembly produce emergent spatial organization.

The model is intentionally small:

1. Nodes have intrinsic stability and energy.
2. Stability determines leakage and motion.
3. Nodes may convert stability into energy or energy into stability.
4. Every node checks whether a conversion is possible.
5. Nodes assemble clusters whose available stability reaches $1$.
6. Clusters pool energy and leak as one collective entity.

## Research Thesis

The system asks whether a limited, deterministic conversion rule can allow clusters to emerge through feasibility alone. Nearby nodes form candidate sets, then stability and energy capacity determine whether the aggregate reaches $1$. The exchange is symmetric:

- Stability $\rightarrow$ energy: stability is consumed and energy is generated.
- Energy $\rightarrow$ stability: energy is consumed and stability is generated.

Both directions use the same conversion cost. Conversion is expensive, so one stability unit is not freely interchangeable with one energy unit.

## Per-Tick Execution Pipeline

```text
Configuration
  ↓
Node state
  ↓
Dissipation → remaining energy + dormancy
  ↓
Conversion check → stability or energy capacity permits exchange
  ↓
Motion → jitter speed + Brownian heading
  ↓
Spatial update → position + boundary reflection
  ↓
Dormant recovery → active nodes transfer energy
  ↓
Cluster check → aggregate stability reaches 1
  ↓
Cluster update → pooled energy + collective leakage
```

# Mathematical Definitions

## Units and Conventions

- **Tick:** one update cycle; state at tick $t$ advances to $t+1$.
- **Position:** Cartesian position units.
- **Velocity:** position units per tick.
- **Energy:** arbitrary energy units.
- **Stability:** dimensionless value in $[0,1]$.
- **Conversion cost:** energy units per stability unit.
- **Angles:** radians.
- **Transfer radius:** position units.
- **Cluster effective range:** position units.

## Node State

For Node $i$ at tick $t$:

- Intrinsic stability $S_i(t) \in [0,1]$.
- Effective stability $S_i^{\text{eff}}(t) \in [0,1]$.
- Energy $E_i(t) \geq 0$.
- Soft energy capacity $E_i^{\text{soft}}>0$.
- Position $\mathbf{x}_i(t) \in \mathbb{R}^2$.
- Velocity $\mathbf{v}_i(t) \in \mathbb{R}^2$.

Intrinsic and effective stability need not be equal. A node may receive stability by spending energy or generate energy by shedding stability.

Agitation is:

$$A_i(t)=1-S_i^{\text{eff}}(t)$$

A node with lower effective stability is more agitated, loses energy faster, and moves faster.

## Energy, Leakage, Dormancy, and Conversion

A node loses energy according to effective stability:

$$L_i(t)=l_{\min}+A_i(t)l_{\text{unstable}}$$

$$E_i(t+1)=\max\left(0,E_i(t)-L_i(t)\right)$$

If energy reaches zero, the node becomes dormant.

Every active node checks two symmetric conversions using the same conversion cost $k_{S\leftrightarrow E}$.

### Stability to Energy

A node may shed stability $\Delta S_i(t)>0$ only if it leaves enough effective stability for the node and does not exceed the soft energy capacity:

$$S_i^{\text{eff}}(t+1)=S_i^{\text{eff}}(t)-\Delta S_i(t)$$

$$E_i(t+1)=\min\left(E_i^{\text{soft}},E_i(t)+k_{S\leftrightarrow E}\Delta S_i(t)\right)$$

Shedding stability is useful when a node needs energy and can spare stability. It is bounded by both current stability and soft-capacity headroom.

### Energy to Stability

A node may spend energy to gain effective stability:

$$\Delta S_i(t)=\frac{\Delta E_i(t)}{k_{S\leftrightarrow E}}$$

$$E_i(t+1)=E_i(t)-\Delta E_i(t)$$

$$S_i^{\text{eff}}(t+1)=\min\left(1,S_i^{\text{eff}}(t)+\Delta S_i(t)\right)$$

This conversion is feasible only when the node has enough energy and is below maximum effective stability. The conversion cost is the same in both directions; spending stability to gain energy or spending energy to gain stability uses the same unit cost.

A candidate set can close a stability gap through feasible energy-to-stability conversion. If the aggregate candidate stability is $0.80$, a node may spend energy to buy $0.20$ stability, provided the required energy is available and effective stability remains at or below $1$.

## Motion

Jitter speed depends directly on agitation:

$$v_i^{\text{jitter}}(t)=\min\left(v_{\max},v_{\text{base}}+A_i(t)g_{\text{motion}}\right)$$

At each tick, seeded angular noise perturbs the current heading:

$$\theta_i^{\text{noise}}(t)\sim U(-\theta_{\max},\theta_{\max})$$

$$\phi_i^{\text{Brownian}}(t)=\phi_i(t)+\theta_i^{\text{noise}}(t)$$

The resulting position update is:

$$\mathbf{b}_i^{\text{Brownian}}(t)=\left(\cos\phi_i^{\text{Brownian}}(t),\sin\phi_i^{\text{Brownian}}(t)\right)^{\top}$$

$$\mathbf{v}_i(t+1)=v_i^{\text{jitter}}(t)\mathbf{b}_i^{\text{Brownian}}(t)$$

$$\mathbf{x}_i(t+1)=\mathbf{x}_i(t)+\mathbf{v}_i(t+1)$$

Movement incurs no additional energy cost. A Node reflects off the simulation boundary by reversing the velocity component normal to the boundary.

## Cluster Formation

A cluster first requires nodes to be within a shared effective range:

$$\lVert\mathbf{x}_i(t)-\mathbf{x}_j(t)\rVert\leq r_{\text{cluster}}$$

The radius identifies candidate nodes; it does not determine cluster completion. Candidate nodes are then evaluated by their effective stability and feasible conversions.

A cluster is complete when its candidate set reaches aggregate stability $1$:

$$S_C(t)=\sum_{i\in C(t)}S_i^{\text{eff}}(t)$$

$$S_C(t)\geq1$$

Nodes outside the effective range are not candidates. Nodes inside the range remain candidates only if their energy and effective-stability capacity permit the required conversion.

A candidate node may buy stability when:

$$E_i(t)\geq k_{S\leftrightarrow E}\Delta S_i(t)$$

and:

$$S_i^{\text{eff}}(t)+\Delta S_i(t)\leq1$$

The remaining cluster gap is:

$$G_C(t)=1-S_C^{\text{before}}(t)$$

Feasible candidates contribute only enough stability to fill that gap:

$$\Delta S_i(t)=\min\left(1-S_i^{\text{eff}}(t),G_C(t),\frac{E_i(t)}{k_{S\leftrightarrow E}}\right)$$

For example, a $0.40$, $0.40$, and $0.20$ set is complete without conversion. If a candidate set sums to $0.80$, a nearby node may buy $0.20$ stability only if it has enough energy to spend. If feasible:

$$0.80+0.20=1$$

Candidate nodes that cannot close the gap do not create a complete cluster. Cluster membership follows effective stability and energy feasibility.

## Cluster Energy and Leakage

A cluster pools member energy:

$$E_C(t)=\sum_{i\in C(t)}E_i(t)$$

Cluster soft capacity is:

$$E_C^{\text{soft}}(t)=\sum_{i\in C(t)}E_i^{\text{soft}}$$

Cluster aggregate stability is:

$$S_C(t)=\min\left(1,\sum_{i\in C(t)}S_i^{\text{eff}}(t)\right)$$

Cluster agitation is:

$$A_C(t)=1-S_C(t)$$

The cluster leaks as one entity:

$$L_C(t)=l_{\min}+A_C(t)l_{\text{unstable}}$$

A complete cluster with $S_C=1$ incurs only baseline leakage. Cluster energy is updated once:

$$E_C(t+1)=\max\left(0,E_C(t)-L_C(t)\right)$$

Cluster heading is stability-weighted:

$$\mathbf{b}_C(t)=\operatorname{normalize}\left(\sum_{i\in C(t)}S_i^{\text{eff}}(t)\frac{\mathbf{v}_i(t)}{\lVert\mathbf{v}_i(t)\rVert}\right)$$

A complete cluster persists because it combines stability for lower leakage and pools energy in one collective entity.

The cluster mechanism is feasibility-driven. Nearby nodes are candidates, and a complete cluster requires enough stability, enough energy to execute a conversion, and sufficient aggregate capacity.