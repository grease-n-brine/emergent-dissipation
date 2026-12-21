# Stability-Modulated Brownian Node Dynamics

> **Project Status: PAUSED.** Simpler, rule-based local and deterministic systems are more interpretable and remain the primary direction for exploration for now in other repositories.

![Stability-Modulated Brownian Node Dynamics simulation](assets/stability-modulated-brownian-node-dynamics.gif)

[View the MP4 video](assets/stability-modulated-brownian-node-dynamics.mp4)


A Java simulation investigating whether stability-dependent leakage, energy-stability conversion, and cluster assembly produce emergent spatial organization.

The default experiment contains 500 randomly positioned Nodes in an 1800 by 1100 field, allowing seeded intrinsic-stability variation to generate diverse local dynamics.

The model is compact:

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

## Quick Start

From the repository root, compile every Java source and launch the Swing simulation:

```sh
cd v1_brownian_cluster
rm -rf /tmp/stability-modulated-brownian-node-dynamics-classes
mkdir -p /tmp/stability-modulated-brownian-node-dynamics-classes
javac -d /tmp/stability-modulated-brownian-node-dynamics-classes $(find dissipative/src/main/java -name '*.java')
java -cp /tmp/stability-modulated-brownian-node-dynamics-classes:dissipative/src/main/resources greasenbrine.dissipative.Dissipative
```

The launch command requires a graphical macOS session. The compiled application loads `dissipative/src/main/resources/config/V1-Node.ini` unless an external `config/V1-Node.ini` override is present in the working directory.

## Per-Tick Execution Pipeline

```text
Configuration
  ↓
Central radial external-energy gradient
  ↓
Low-energy stability shedding
  ↓
Cluster identification and feasible stability conversion
  ↓
Cluster aggregate update + pooled leakage
  ↓
Node leakage and dormancy
  ↓
Brownian motion + cluster heading + weighted-centroid attraction
  ↓
Spatial update + boundary reflection
  ↓
Dormant-node energy transfer
```

## Mathematical Definitions

### Units and Conventions

- **Tick:** one update cycle; state at tick $t$ advances to $t+1$.
- **Position:** Cartesian position units.
- - **Velocity:** position units per tick.
- **Energy:** arbitrary energy units.
- **Stability:** dimensionless value in $[0,1]$.
- **Conversion cost:** energy units per stability unit.
- **Angles:** radians.
- **Transfer radius:** position units.
- **Cluster effective range:** position units.

### Node State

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

### Energy, Leakage, Dormancy, and Conversion

A node loses energy according to effective stability:

$$L_i(t)=l_{\min}+A_i(t)l_{\text{unstable}}$$

$$E_i(t+1)=\max\left(0,E_i(t)-L_i(t)\right)$$

If energy reaches zero, the node becomes dormant.

Every active node checks two symmetric conversions using the same conversion cost $k_{S\leftrightarrow E}$.

#### Stability to Energy

A node may shed stability $\Delta S_i(t)>0$ only if it leaves enough effective stability for the node and does not exceed the soft energy capacity:

$$S_i^{\text{eff}}(t+1)=S_i^{\text{eff}}(t)-\Delta S_i(t)$$

$$E_i(t+1)=\min\left(E_i^{\text{soft}},E_i(t)+k_{S\leftrightarrow E}\Delta S_i(t)\right)$$

Shedding stability is useful when a node needs energy and can spare stability. It is bounded by both current stability and soft-capacity headroom.

#### Energy to Stability

A node may spend energy to gain effective stability:

$$\Delta S_i(t)=\frac{\Delta E_i(t)}{k_{S\leftrightarrow E}}$$

$$E_i(t+1)=E_i(t)-\Delta E_i(t)$$

$$S_i^{\text{eff}}(t+1)=\min\left(1,S_i^{\text{eff}}(t)+\Delta S_i(t)\right)$$

This conversion is feasible only when the node has enough energy and is below maximum effective stability. The conversion cost is the same in both directions; spending stability to gain energy or spending energy to gain stability uses the same unit cost.

A candidate set can close a stability gap through feasible energy-to-stability conversion. If the aggregate candidate stability is $0.80$, a node may spend energy to buy $0.20$ stability, provided the required energy is available and effective stability remains at or below $1$.

### Motion

Jitter speed depends directly on agitation:

$$v_i^{\text{jitter}}(t)=\min\left(v_{\max},v_{\text{base}}+A_i(t)g_{\text{motion}}\right)$$

At each tick, seeded angular noise perturbs the current heading:

$$\theta_i^{\text{noise}}(t)\sim U(-\theta_{\max},\theta_{\max})$$

$$\phi_i^{\text{Brownian}}(t)=\phi_i(t)+\theta_i^{\text{noise}}(t)$$

The resulting position update is:

$$\mathbf{b}_i^{\text{Brownian}}(t)=\left(\cos\phi_i^{\text{Brownian}}(t),\sin\phi_i^{\text{Brownian}}(t)\right)^{\top}$$

$$\mathbf{v}_i(t+1)=v_i^{\text{jitter}}(t)\mathbf{b}_i^{\text{Brownian}}(t)$$

$$\mathbf{x}_i(t+1)=\mathbf{x}_i(t)+\mathbf{v}_i(t+1)$$

For a complete cluster $C$, the stability-weighted centroid is:

$$
\mathbf{x}_C(t)=
\frac{
\sum_{i\in C(t)}S_i^{\text{eff}}(t)\mathbf{x}_i(t)
}{
\sum_{i\in C(t)}S_i^{\text{eff}}(t)
}
$$

Each member moves toward this centroid according to `cluster_center_gain`, while effective stability scales its individual attraction. The cluster's aggregate heading and centroid attraction operate as separate biases on seeded Brownian steering.

The centroid attraction direction is:

$$\mathbf{b}_i^{\text{center}}(t)={normalize}\left(\mathbf{x}_C(t)-\mathbf{x}_i(t)\right)
$$

Brownian heading is first combined with centroid attraction using the stability-scaled center gain $g_{\text{center}}S_i^{\text{eff}}(t)$, and the cluster heading is then blended using $g_{\text{cluster}}$. This allows a cluster to gather while retaining seed-dependent Brownian variation:

$$\mathbf{b}_i^{\text{motion}}(t)={normalize}\left[{normalize}\left(\mathbf{b}_i^{\text{Brownian}}(t)+g_{\text{center}}S_i^{\text{eff}}(t)\mathbf{b}_i^{\text{center}}(t)\right)+g_{\text{cluster}}\mathbf{b}_C(t)\right]$$

$$\mathbf{v}_i(t+1)=v_i^{\text{jitter}}(t)\mathbf{b}_i^{\text{motion}}(t)$$

Movement incurs no additional energy cost.

### Cluster Formation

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

### Cluster Energy and Leakage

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

$$\mathbf{b}_C(t)={normalize}\left(\sum_{i\in C(t)}S_i^{\text{eff}}(t)\frac{\mathbf{v}_i(t)}{\lVert\mathbf{v}_i(t)\rVert}\right)$$

A complete cluster persists because it combines stability for lower leakage and pools energy in one collective entity.

The cluster mechanism is feasibility-driven. Nearby nodes are candidates, and a complete cluster requires enough stability, enough energy to execute a conversion, and sufficient aggregate capacity.

### External Energy Gradient

The environment supplies additional energy near the canvas center. For a Node position $\mathbf{x}_i$, the central field position is $\mathbf{x}_{source}= (w/2,h/2)$, and the normalized radial gradient is:

$$
G_i(t)=\exp\left(-\frac{\lVert\mathbf{x}_i(t)-\mathbf{x}_{source}\rVert^2}{r_{gradient}^2}\right)
$$

Environmental energy is added before node leakage:

$$
E_i(t)=\min\left(E_i^{\text{soft}},E_i(t)+g_{external}G_i(t)\right)
$$

Here, $g_{external}$ is the maximum gain at the field center and $r_{gradient}$ determines the distance scale of the gradient.

## Variable Reference

The following variables separate experiment configuration from node state and derived dynamics.

### Experiment Configuration

| Variable | Default | Role |
|---|---:|---|
| `name` | `V1-Node` | Identifies the experiment configuration. |
| `node_count` | `500` | Sets the initial number of Nodes. |
| `random_seed` | `7302026` | Reproduces seeded positions and steering decisions. |
| `width` | `1800` | Sets the initial horizontal field extent. |
| `height` | `1100` | Sets the initial vertical field extent. |
| `initial_energy` | `100` | Sets each Node's initial energy. |
| `soft_energy_limit` | `100` | Sets each Node's preferred energy bound and maximum normal storage value. |
| `minimum_stability` | `0.20` | Sets the lowest initially sampled intrinsic stability. |
| `maximum_stability` | `0.95` | Sets the highest initially sampled intrinsic stability. |
| `base_leakage_rate` | `0.12` | Sets the minimum energy loss incurred per tick. |
| `instability_leakage_gain` | `0.20` | Converts Node agitation into additional leakage. |
| `baseline_jitter_speed` | `2.5` | Sets the minimum motion speed for an active Node. |
| `jitter_speed_gain` | `5.0` | Determines how strongly agitation increases motion speed. |
| `maximum_jitter_speed` | `10.0` | Caps Node motion speed. |
| `maximum_turn_angle` | `1.0471975511965976` | Limits each Brownian turn to approximately $60^\circ$. |
| `transfer_radius` | `24.0` | Sets the spatial range for dormant-Node energy transfer. |
| `transfer_amount` | `2.0` | Sets the energy amount attempted by one transfer. |
| `donor_floor` | `20.0` | Prevents a donor from transferring below this energy level. |
| `reactivation_threshold` | `10.0` | Sets the minimum received energy required for activation. |
| `maximum_samples` | `300` | Sets the maximum retained history sample count. |
| `cluster_direction_gain` | `0.75` | Controls how strongly cluster heading biases member motion. |
| `cluster_center_gain` | `0.50` | Controls attraction toward the stability-weighted cluster centroid. |
| `cluster_leakage_retention` | `0.65` | Controls the strength of cluster leakage reduction. |
| `stability_conversion_cost` | `25.0` | Sets the same energy cost for gaining or shedding one stability unit. |
| `cluster_radius` | `48.0` | Sets the effective spatial range used to identify cluster candidates. |
| `external_energy_gain` | `0.30` | Maximum energy supplied per tick by the central radial gradient. |
| `energy_gradient_radius` | `180.0` | Controls the spatial falloff of environmental energy around the canvas center. |

### Node State

| Variable | Type | Interaction |
|---|---|---|
| $S_i(t)$ | Intrinsic stability | Fixed for a Node; lower stability increases agitation, leakage, and jitter speed. |
| $S_i^{\text{eff}}(t)$ | Effective stability | Intrinsic stability modified by energy-stability conversion. |
| $E_i(t)$ | Energy | Decreases through leakage and conversion; can increase through transfer or stability shedding. |
| $E_i^{\text{soft}}$ | Soft energy capacity | Caps normal stored energy and provides the maximum transfer or storage bound. |
| $\mathbf{x}_i(t)$ | Position | Determines spatial encounters and candidate cluster membership. |
| $\mathbf{v}_i(t)$ | Velocity | Combines Brownian heading, stability-weighted centroid attraction, and cluster heading; determines the position update. |
| $A_i(t)$ | Agitation | Equals $1-S_i^{\text{eff}}(t)$ and raises both leakage and jitter speed. |
| $L_i(t)$ | Leakage | Equals $l_{\min}+A_i(t)l_{\text{unstable}}$ and subtracts from node energy. |

### Conversion and Cluster Variables

| Variable | Meaning and interaction |
|---|---|
| $k_{S\leftrightarrow E}$ | Symmetric conversion cost. $k_{S\leftrightarrow E}\Delta S$ energy is required to gain $\Delta S$ stability, and the same factor determines energy recovery from shed stability. |
| $\Delta S_i(t)$ | Stability gained or shed by one conversion check. |
| $r_{\text{transfer}}$ | Maximum distance for dormant-node recovery. |
| $r_{\text{cluster}}$ | Effective cluster range; it identifies candidates but does not by itself complete a cluster. |
| $G_C(t)$ | Remaining cluster stability gap: $G_C(t)=1-S_C^{\text{before}}(t)$. |
| $S_C(t)$ | Aggregate stability of nearby candidates or a cluster, capped at $1$. |
| $A_C(t)$ | Cluster agitation: $A_C(t)=1-S_C(t)$. |
| $L_C(t)$ | Cluster leakage: $l_{\min}+A_C(t)l_{\text{unstable}}$. |
| $E_C(t)$ | Pooled cluster energy: $\sum_{i\in C(t)}E_i(t)$. |
| $E_C^{\text{soft}}$ | Pooled cluster capacity: $\sum_{i\in C(t)}E_i^{\text{soft}}$. |
| $\mathbf{b}_C(t)$ | Stability-weighted aggregate cluster heading. |
| $\mathbf{x}_C(t)$ | Stability-weighted cluster centroid: $\sum_i S_i^{\text{eff}}\mathbf{x}_i / \sum_i S_i^{\text{eff}}$. |
| $g_{\text{center}}$ | Cluster-centroid attraction gain; per-member attraction is scaled by effective stability. |

The main relationships are:

$$
S_i^{\text{eff}}\uparrow
\Rightarrow A_i\downarrow
\Rightarrow L_i\downarrow,\;v_i^{\text{jitter}}\downarrow
$$

$$
E_i\uparrow
\Rightarrow \text{energy-to-stability conversion becomes more feasible}
$$

$$
S_i^{\text{eff}}\downarrow
\Rightarrow \text{stability-to-energy conversion becomes more feasible at existing stability headroom}
$$

$$
S_C\uparrow
\Rightarrow A_C\downarrow
\Rightarrow L_C\downarrow
$$

Higher energy supports stability conversion, stability reduces motion and leakage, and pooled cluster stability reduces collective leakage. The cluster effective range controls candidate selection, while aggregate stability and conversion feasibility determine whether a cluster is complete.

## Boundary Reflection

A Node crossing a canvas boundary is mirrored back inside the field, and the corresponding normal velocity component is reversed. The boundary is therefore reflective rather than absorbing or clamping.
