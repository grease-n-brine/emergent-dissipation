package greasenbrine.dissipative.relativity;

import greasenbrine.dissipative.structures.entity.Node;

public final class BondAffinity {
    private final double preferredFraction;
    private final double tolerance;

    public BondAffinity(double preferredFraction, double tolerance) {
        this.preferredFraction = preferredFraction;
        this.tolerance = tolerance;
    }

    public double calculate(Node first, Node second) {
        // TODO: Calculate pair affinity.
        return 0;
    }

    public boolean canBond(Node first, Node second, double radius,
                           double affinityThreshold) {
        // TODO: Check dormancy, distance, and affinity threshold.
        return false;
    }

    private double getFractionalEnergy(Node node) {
        // TODO: Return node energy divided by its soft energy limit.
        return 0;
    }

    private double getReadiness(double fractionalEnergy) {
        // TODO: Calculate readiness around preferredFraction.
        return 0;
    }
}
