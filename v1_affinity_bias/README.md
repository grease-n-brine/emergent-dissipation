# Local Affinity Bias Driven Emergent Organization

V1 is a two-dimensional simulation of nodes moving in a continuous field. Each node has a fixed affinity bias and one of up to 20 interaction types. Each type has a generated interaction vector holding an inner and an outer value toward every type, so a neighbor can draw a node closer at one distance and push it away at another.

![Demo of local affinity bias interactions](assets/demo.gif)

## Mathematical Definitions

### Node State and Units

| Symbol | State | Initialization |
| --- | --- | --- |
| $\mathbf{x}_i=(x_i,y_i)$ | Position, in world units | Uniformly sampled over the rectangle |
| $\mathbf{v}_i$ | Velocity, in world units per tick | Zero |
| $\beta_i$ | Affinity bias, dimensionless | Uniform on $[0,1)$, fixed after random initialization |
| $\tau_i$ | Interaction type | Uniformly sampled from $L$ types, fixed after random initialization |

### Interaction Vectors

Types sit on a ring. The ring distance between two types, scaled to $[0,1]$, selects a value from four drive points, interpolated linearly:

| Ring position | Inner value | Outer value |
| --- | ---: | ---: |
| 0 (same type) | 0.90 | −0.50 |
| 1/3 | 0.35 | 0.20 |
| 2/3 | −0.65 | −0.35 |
| 1 (farthest) | −0.80 | 0.75 |

Each coefficient is $(1-\eta)\cdot\text{drive}+\eta\cdot U[-1,1)$, where $\eta$ is `interaction_variation`. The default of six types with $\eta=0$ is deterministic and places each ring distance on one row of the table. Raise $\eta$ and change `interaction_seed` to randomize. Coefficients are symmetric between the two types. The pair-specific node bias $b_{ij}=0.45(\beta_i+\beta_j-1)$ is added to either band. The repulsive core is independent of type and bias. Positive effective coefficients favor attraction; negative coefficients favor repulsion.

### Radial Impulse

Let $r$ be the separation, $c$ the core radius, $R$ the cutoff, and $m=(c+R)/2$. The scalar impulse is positive toward the neighbor. In each affinity band, $u$ measures progress from its lower to its upper edge, and $h(u)=4u(1-u)$.

| Region | Signed impulse |
| --- | --- |
| Core, $0\le r<c$ | $-K_c(1-r/c)$ |
| Inner band, $c\le r<m$ | $K(A_{\mathrm{inner}}+b_{ij})h((r-c)/(m-c))$ |
| Outer band, $m\le r<R$ | $K(A_{\mathrm{outer}}+b_{ij})h((r-m)/(R-m))$ |
| Beyond cutoff, $r\ge R$ | Zero |

The impulse is zero at $r=c$, $r=m$, and $r=R$. Within each affinity band, its magnitude peaks at the band midpoint. At exact overlap, a seeded random direction supplies the missing line of centers. The two impulses still cancel.

### Motion and Boundary Conditions

Let $\mathbf{I}_i$ be the sum of all pair impulses on node $i$. Before wall handling, the update is

$$
\mathbf{v}_i^*=\lambda\mathbf{v}_i+\mathbf{I}_i+J(\cos\theta_i,\sin\theta_i),\qquad
\mathbf{x}_i^*=\mathbf{x}_i+\mathbf{v}_i^*,\qquad \theta_i\sim U[0,2\pi).
$$

The final term is a random velocity change with fixed magnitude $J$. Its direction is sampled for each node on each tick. A coordinate that crosses a wall is clamped to that wall, and its velocity component is set to zero. The tangential component continues unless it also crosses a wall. Thus a node can slide along an edge and leave it when an impulse points inward.

## Configuration Reference

The [packaged settings](affinitybias/src/main/resources/config/V1-AffinityBias.ini) provide the defaults. To override them, place a partial file at `config/V1-AffinityBias.ini` relative to the launch directory. Unspecified values retain their packaged settings.

| Key | Role |
| --- | --- |
| `name` | Window title |
| `node_count` | Population, held constant during a run |
| `random_seed` | Initialization and later random choices |
| `type_count` | $L$, number of interaction types, 1 to 20 |
| `interaction_variation` | $\eta$, 0 for drive values only, 1 for fully random |
| `interaction_seed` | Seed for the random part of the interaction vectors |
| `inner_same` to `outer_opposite` | Drive values |
| `inner_P_Q`, `outer_P_Q` | Optional hand-set coefficient between types P and Q, counted from 0 |
| `width`, `height` | World extents |
| `core_radius` | $c$, extent of universal repulsion |
| `interaction_radius` | $R$, outer cutoff, greater than $c$ |
| `core_strength` | $K_c$, scale of core repulsion |
| `interaction_strength` | $K$, scale for affinity-based interactions |
| `velocity_retention` | $\lambda$, fraction of previous velocity retained |
| `jitter` | $J$, magnitude of random velocity change per tick |

These settings and the pairwise affinity-bias coefficient `bias_scale` are configurable in the sidebar and INI file.