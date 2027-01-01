V1 Interesting Configurations
Saved 2027-01-01
Working run default: 10,000 nodes in a 1260 x 840 field.

Run 1: Alternating family response (saved baseline)
Family-distance weights for four families are ordered self, neighbor, opposite.
Inner: self attract, neighbor repel, opposite near-neutral to attract.
Outer: self repel, neighbor attract, opposite repel.

[experiment]
name=V1: Local Affinity Bias Interactions
node_count=5000
random_seed=5

[world]
width=900
height=600

[interaction]
core_radius=14
interaction_radius=50
core_strength=1
interaction_strength=0.1

[affinity]
bias_scale=0.35
family_count=4
inner_distance_weights=+0.90, -0.75, +0.35
outer_distance_weights=-0.55, +0.80, -0.40
family.0.color=#C55147
family.1.color=#B17F16
family.2.color=#579446
family.3.color=#148E89

[motion]
velocity_retention=0.90
jitter=0.2

Run 2: Opposite-family band reversal (skipped)
This changes only distance-2 weights from Run 1. Same-family and neighbor weights,
seed, and all other settings stay fixed. Opposite families repel in the inner band
and attract in the outer band, testing the effect of reversing their radial response.
Skipped because the families just clumped together in a metastable cluster.

[experiment]
name=V1: Local Affinity Bias Interactions
node_count=5000
random_seed=5

[world]
width=900
height=600

[interaction]
core_radius=14
interaction_radius=50
core_strength=1
interaction_strength=0.1

[affinity]
bias_scale=0.35
family_count=4
inner_distance_weights=+0.90, -0.75, -0.80
outer_distance_weights=-0.55, +0.80, +0.80
family.0.color=#C55147
family.1.color=#B17F16
family.2.color=#579446
family.3.color=#148E89

[motion]
velocity_retention=0.90
jitter=0.2

** Run 3: Family segregation (retained for manuscript analysis)
Same-family pairs attract in both bands and different families repel in both bands.
This tests whether separating the signs by family distance prevents one mixed clump. Four large family clumps and wants
to retain the run to study how congregated families interact at the end.

[experiment]
name=V1: Local Affinity Bias Interactions
node_count=5000
random_seed=5

[world]
width=900
height=600

[interaction]
core_radius=14
interaction_radius=50
core_strength=1
interaction_strength=0.1

[affinity]
bias_scale=0.35
family_count=4
inner_distance_weights=+0.90, -0.85, -0.85
outer_distance_weights=+0.60, -0.75, -0.75
family.0.color=#C55147
family.1.color=#B17F16
family.2.color=#579446
family.3.color=#148E89

[motion]
velocity_retention=0.90
jitter=0.2

