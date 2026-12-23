# Local Stability Interactions

V1 is a two-dimensional simulation of 4,200 nodes moving in a continuous field. Each node has a fixed intrinsic stability and belongs to one of six interaction families. A neighbor can draw a node closer at one distance and push it away at another. The pattern on the screen is the accumulated result of those encounters: a node responds to the neighbors within reach on the current tick, and carries only its own velocity into the next.

![Two snapshots of the same field: six colors initially mixed and locally sorted after 300 ticks](assets/local-stability-field.png)

*Left: initialization. Right: tick 300, seed 7302026. Color identifies family; larger dots indicate higher intrinsic stability. Both panels show the full 1800 by 1100 field at the same scale.*

## Research Thesis

Can a population acquire a characteristic local spacing and composition from reciprocal attraction and repulsion alone? A coral node and a teal node illustrate the question. At a distance of 55 units they attract; at 30 units they repel. An isolated pair near 43 units therefore experiences an impulse toward that separation from either side. In a dense field each node also feels its other neighbors, so a preferred separation for two nodes leaves open what arrangement many nodes can sustain.

## Quick Start

Use JDK 17 or later and Maven. From the repository root:

```sh
mvn -pl v1_brownian_cluster/dissipative -am verify
cd v1_brownian_cluster
java -cp dissipative/target/classes greasenbrine.dissipative.Dissipative
```

The Swing viewer opens in a graphical session. **Pause** freezes the field, **Step** advances one tick while paused, and **Reset** reproduces the seeded initialization and random sequence. Resizing the window changes the display scale; the world dimensions remain fixed. The timer requests an update every 35 ms.

## Per-Tick Execution Pipeline

1. Read the current positions. Bin nodes into square spatial cells at least as wide as the interaction cutoff. These cells accelerate neighbor lookup; nodes move in continuous coordinates.
2. Visit each candidate pair once. Measure its Euclidean separation and discard pairs at or beyond the cutoff. Accumulate equal and opposite impulses for the two nodes.
3. After all pairs have been evaluated, retain a fraction of each node's velocity, add its accumulated impulse, and add one random kick.
4. Advance each position, apply the wall rule, and publish the next field. Family and intrinsic stability are unchanged.

## Mathematical Definitions

### Node State and Units

| Symbol | State | Initialization |
| --- | --- | --- |
| $\mathbf{x}_i=(x_i,y_i)$ | Position, in world units | Uniformly sampled over the rectangle |
| $\mathbf{v}_i$ | Velocity, in world units per tick | Zero |
| $s_i$ | Intrinsic stability, dimensionless | Uniform on $[0,1)$, fixed thereafter |
| $f_i$ | Interaction family | Uniformly sampled from six families, fixed thereafter |

### Family Affinity and Stability

Read the families cyclically: **coral, gold, leaf, teal, blue, violet**, then coral again. The shorter distance around this list selects a pair of affinity coefficients. For example, violet and coral are adjacent; coral and teal are opposite. For a given band, positive affinity favors attraction and negative affinity favors repulsion.

| Family separation | Example | Inner affinity | Outer affinity |
| --- | --- | ---: | ---: |
| Same | Coral / coral | 0.90 | −0.50 |
| Adjacent | Coral / gold | 0.35 | 0.20 |
| Two steps | Coral / leaf | −0.65 | −0.35 |
| Opposite | Coral / teal | −0.80 | 0.75 |

Both nodes contribute to the stability bias $b_{ij}=0.45(s_i+s_j-1)$. A mean stability of 0.5 leaves the affinity unchanged. Higher mean stability shifts both bands toward attraction. This can reverse a weak preference: two adjacent nodes with stability 0.1 each have inner coefficient $0.35-0.36=-0.01$. The repulsive core is independent of both stability and family.

### Radial Impulse

Let $r$ be the separation, $c$ the core radius, $R$ the cutoff, and $m=(c+R)/2$. The scalar impulse is positive toward the neighbor. In each affinity band, $u$ measures progress from its lower to its upper edge, and $h(u)=4u(1-u)$.

| Distance | Signed impulse | Default interval |
| --- | --- | --- |
| $0\le r<c$ | $-K_c(1-r/c)$ | 0 to 14 |
| $c\le r<m$ | $K(A_{\mathrm{inner}}+b_{ij})h((r-c)/(m-c))$ | 14 to 43 |
| $m\le r<R$ | $K(A_{\mathrm{outer}}+b_{ij})h((r-m)/(R-m))$ | 43 to 72 |
| $r\ge R$ | Zero | 72 and beyond |

The impulse vanishes at 14, 43, and 72 units. Within each affinity band its magnitude peaks halfway across, at 28.5 and 57.5 units respectively. At exact overlap a seeded random direction supplies the missing line of centers. The two impulses still cancel.

### Motion and Boundary Conditions

Let $\mathbf{I}_i$ be the sum of all pair impulses on node $i$. Before wall handling, the update is

$$
\mathbf{v}_i^*=\lambda\mathbf{v}_i+\mathbf{I}_i+J(\cos\theta_i,\sin\theta_i),\qquad
\mathbf{x}_i^*=\mathbf{x}_i+\mathbf{v}_i^*,\qquad \theta_i\sim U[0,2\pi).
$$

Each kick has fixed magnitude $J$ and a newly sampled direction. A coordinate that crosses a wall is clamped to that wall, and its velocity component is set to zero. The tangential component continues unless it also crosses a wall. Thus a node can slide along an edge and leave it when an impulse points inward.

## Configuration Reference

The [packaged settings](dissipative/src/main/resources/config/V1-Node.ini) supply the defaults. To change a run, place a partial override at `config/V1-Node.ini` relative to the launch directory and relaunch. Unspecified keys retain their packaged values.

| Key | Default | Role |
| --- | ---: | --- |
| `name` | V1: Local Stability Interactions | Window title |
| `node_count` | 4200 | Population, held constant during a run |
| `random_seed` | 7302026 | Initialization, kicks, and overlap directions |
| `width`, `height` | 1800, 1100 | World extents |
| `core_radius` | 14 | $c$, end of universal repulsion |
| `interaction_radius` | 72 | $R$, outer cutoff; must exceed $c$ |
| `core_strength` | 2.4 | $K_c$, repulsive impulse at contact |
| `interaction_strength` | 0.32 | $K$, common scale for the two affinity bands |
| `velocity_retention` | 0.80 | $\lambda$, fraction of velocity carried forward |
| `jitter` | 0.18 | $J$, random impulse magnitude per tick |

Set `interaction_strength=0` to examine core repulsion with damping and noise. Set `jitter=0` to examine the same seeded initial field without the recurring kicks. The affinity table and bias coefficient are fixed model constants.

## Measuring Local Organization

In the figure, 1,794 of 10,534 unordered pairs less than 28 units apart shared a family at initialization (17.03%). At tick 300 the count was 7,400 of 14,747 (50.18%). Both the number of close encounters in the snapshot and their family composition changed. This measurement describes local sorting in one trajectory; it does not measure how long any particular pair remained together.

To regenerate both snapshots and print the counts, run this from the V1 directory after the build above, with no external configuration override:

```sh
java -Djava.awt.headless=true -cp dissipative/target/classes tools/CaptureField.java assets/local-stability-field.png
```

See the [manuscript](MANUSCRIPT.tex) for the experimental question, pair dynamics, and interpretation of the measurement.