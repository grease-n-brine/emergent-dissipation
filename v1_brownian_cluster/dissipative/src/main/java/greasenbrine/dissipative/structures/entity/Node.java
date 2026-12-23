package greasenbrine.dissipative.structures.entity;

/** One tick's state. Intrinsic stability remains fixed throughout a run. */
public record Node(double x, double y, double vx, double vy, double stability, Family family) {}