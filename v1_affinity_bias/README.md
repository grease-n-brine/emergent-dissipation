# Local Affinity Bias Driven Emergent Organization

V1 is a two-dimensional simulation of nodes moving in a continuous field. Each node has a fixed affinity bias and one of six interaction families. Family colors and inner/outer distance weights are defined in the INI configuration.

### Seeded Affinity-Bias Run

Run `AffinityBiasSeeded` to reproduce the seeded six-family configuration. The run uses random seed 5, 10,000 nodes, a 1260 × 840 field, and six family colors. It keeps the family and position randomness tied to the same seed.

For each node, the seed determines whether it belongs to the high-bias group or low-bias group. Exactly two thirds receive an affinity bias above 0.6. The remaining third receive an affinity bias below 0.6.

| Setting | Value |
| --- | ---: |
| Affinity bias gain | 0.70 |
| Core radius | 14 |
| Interaction radius | 50 |
| Core strength | 1.0 |
| Interaction strength | 0.1 |
| Velocity retention | 0.95 |
| Jitter | 0.3 |

## Mathematical Definitions

### Node State and Units

| Symbol | State | Initialization |
| --- | --- | --- |
| $\mathbf{x}_i=(x_i,y_i)$ | Position, in world units | Uniformly sampled over the rectangle |
| $\mathbf{v}_i$ | Velocity, in world units per tick | 0 |
| $\beta_i$ | Affinity bias, dimensionless | Uniform on $[0,1)$, fixed after random initialization |
| $\tau_i$ | Interaction type | Uniformly sampled from $L$ types, fixed after random initialization |

### Distance-Based Interaction Weights

Families are arranged by index on a ring. For family indices $p$ and $q$, their circular distance is $d(p,q)=\min(|p-q|,L-|p-q|)$, where $L$ is `family_count`. For nodes $i$ and $j$, $d_{ij}=d(\tau_i,\tau_j)$. The inner and outer arrays supply one coefficient for each distance from zero through $\lfloor L/2\rfloor$. In the seeded six-family run, these distances are same family, adjacent family, two steps apart, and opposite family. The pair-specific node bias is $b_{ij}=s_b(\beta_i+\beta_j-1)$, where $s_b$ is `bias_scale`. The repulsive core is independent of family and affinity bias. Positive effective coefficients favor attraction. Negative effective coefficients favor repulsion.

### Radial Impulse

Let $r$ be the separation, $c$ the core radius, $R$ the cutoff, and $m=(c+R)/2$. The scalar impulse is positive toward the neighbor. In each affinity band, $u$ measures progress from its lower to its upper edge, and $h(u)=4u(1-u)$.

| Region | Signed impulse |
| --- | --- |
| Core, $0\le r<c$ | $-K_c(1-r/c)$ |
| Inner band, $c\le r<m$ | $K(A_{\mathrm{inner}}(d_{ij})+b_{ij})h((r-c)/(m-c))$ |
| Outer band, $m\le r<R$ | $K(A_{\mathrm{outer}}(d_{ij})+b_{ij})h((r-m)/(R-m))$ |
| Beyond cutoff, $r\ge R$ | Zero |

The impulse is zero at $r=c$, $r=m$, and $r=R$. Within each affinity band, its magnitude peaks at the band midpoint. At exact overlap, a seeded random direction supplies the missing line of centers. The two impulses still cancel.

### Motion and Boundary Conditions

Let $\mathbf{I}_i$ be the sum of all pair impulses on node $i$. Before wall handling, the update is

$$\mathbf{v}_i^*=\lambda\mathbf{v}_i+\mathbf{I}_i+J(\cos\theta_i,\sin\theta_i) $$

$$\mathbf{x}_i^*=\mathbf{x}_i+\mathbf{v}_i^*$$

$$\theta_i\sim U[0,2\pi)$$

The final term is a random velocity change with fixed magnitude $J$. Its direction is sampled for each node on each tick. A coordinate that crosses a wall is clamped to that wall, and its velocity component is set to zero. The tangential component continues unless it also crosses a wall. Thus a node can slide along an edge and leave it when an impulse points inward.

## Configuration Reference


| Key | Role |
| --- | --- |
| `name` | Window title |
| `node_count` | Population, held constant during a run |
| `random_seed` | Initialization and later random choices |
| `family_count` | Number of interaction families |
| `family.N.color` | Family color in `#RRGGBB` form |
| `inner_distance_weights` | Inner-band weights, ordered from distance 0 outward |
| `outer_distance_weights` | Outer-band weights, ordered from distance 0 outward |
| `width`, `height` | World dimensions |
| `core_radius` | $c$, extent of universal repulsion |
| `interaction_radius` | $R$, outer cutoff, greater than $c$ |
| `core_strength` | $K_c$, scale of core repulsion |
| `interaction_strength` | $K$, scale for affinity-based interactions |
| `bias_scale` | Gain on the pairwise affinity-bias term |
| `velocity_retention` | $\lambda$, fraction of previous velocity retained |
| `jitter` | $J$, magnitude of random velocity change per tick |

Each distance-weight array must have $\lfloor\texttt{family\_count}/2\rfloor+1$ entries. For four families, each array has three values: self, next neighbor, and opposite family. To add a family, increase the numerical value of `family_count`, add and specify a new color, and resize both arrays to the new number of ring distances. The INI file in resources supplies the simulation settings and family definitions.