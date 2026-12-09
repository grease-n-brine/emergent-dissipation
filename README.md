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

The system asks whether a limited, deterministic conversion rule can allow clusters to emerge through feasibility alone. A cluster does not require affinity, preference, or an availability state. It requires enough stability, enough energy capacity or energy supply, and a way to execute the conversion.

The proposed exchange is symmetric:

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

A three-node cluster can therefore close a stability gap through feasible local conversions. For example, if the gap is $0.20$, a node can shed $0.20$ stability and gain $k_{S\leftrightarrow E}(0.20)$ energy, provided that capacity is available. That conversion may bring the cluster closer to total stability $1$ without adding an affinity or preference rule.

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

A cluster is a set of active nodes whose available effective stability can fill the cluster target:

$$S_C(t)=\sum_{i\in C(t)}S_i^{\text{eff}}(t)$$

A cluster is complete when:

$$S_C(t)\geq1$$

No cluster radius, pair affinity, or willingness rule determines membership. Nodes are considered by aggregate capacity and the conversions they can perform.

A candidate node may contribute stability or convert energy into stability if the conversion is feasible:

$$\Delta E_i(t)=k_{S\leftrightarrow E}\Delta S_i(t)$$

$$S_i^{\text{eff}}(t+1)=S_i^{\text{eff}}(t)-\Delta S_i(t)$$

$$E_i(t+1)=\min\left(E_i^{\text{soft}},E_i(t)+k_{S\leftrightarrow E}\Delta S_i(t)\right)$$

The remaining cluster gap is:

$$G_C(t)=1-S_C^{\text{before}}(t)$$

A node contributes only enough stability to fill the remaining gap:

$$\Delta S_i(t)=\min\left(S_i^{\text{eff}}(t),G_C(t),\frac{E_i^{\text{soft}}-E_i(t)}{k_{S\leftrightarrow E}}\right)$$

This is one feasibility condition: stability is accepted only when the node can shed it and the resulting energy does not exceed the soft capacity.

For example, suppose three nodes have stability values $0.40$, $0.40$, and $0.20$. Their initial aggregate is $1.00$, so they form a complete cluster without conversion. If a candidate set sums to $0.80$, a node may shed $0.20$ stability if it can generate enough energy and remain within the soft limit. That filled stability creates the same complete aggregate:

$$0.80+0.20=1$$

The node can also spend energy to buy stability when:

$$E_i(t)\geq k_{S\leftrightarrow E}\Delta S_i(t)$$

and:

$$S_i^{\text{eff}}(t)+\Delta S_i(t)\leq1$$

Every node checks these feasibility conditions directly. No preference or availability is required.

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