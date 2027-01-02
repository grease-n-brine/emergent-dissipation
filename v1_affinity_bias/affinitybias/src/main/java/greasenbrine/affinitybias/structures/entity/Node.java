package greasenbrine.affinitybias.structures.entity;

/**
 * Node
 * @param x Position X
 * @param y Position Y
 * @param vx Velocity Component X
 * @param vy Velocity Component Y
 * @param affinityBias Fixed affinity bias
 * @param type Index of the node's interaction family
 */
public record Node(
                double x,
                double y,
                double vx,
                double vy,
                double affinityBias,
                int type
                ) {}