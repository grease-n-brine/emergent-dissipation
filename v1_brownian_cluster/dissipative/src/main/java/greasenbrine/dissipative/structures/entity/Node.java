package greasenbrine.dissipative.structures.entity;

/**
 * Node
 * @param x Position X
 * @param y Position Y
 * @param vx Velocity Component X
 * @param vy Velocity Component Y
 * @param stability Intrinsic stability
 * @param family Interaction family
 */
public record Node(
                double x, 
                double y, 
                double vx, 
                double vy, 
                double stability, 
                Family family
                ) {}