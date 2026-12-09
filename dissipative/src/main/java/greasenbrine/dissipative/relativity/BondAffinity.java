package greasenbrine.dissipative.relativity;

import greasenbrine.dissipative.structures.entity.Node;

public final class BondAffinity {
    public BondAffinity() {
    }

    public double calculate(Node first, Node second) {
        if (first == null || second == null
                || first.isDormant() || second.isDormant()) {
            return 0;
        }

        double difference = Math.abs(first.getStabilityFactor()
                                     - second.getStabilityFactor());
        return 1 - Math.min(1, difference);
    }

    public boolean canBond(Node first, Node second,
                           double radius,
                           double affinityThreshold,
                           double minimumParticipationEnergy) {
        if (first == null || second == null
                || first.isDormant() || second.isDormant()
                || first.getPosition() == null
                || second.getPosition() == null
                || radius < 0
                || first.getEnergy() < minimumParticipationEnergy
                || second.getEnergy() < minimumParticipationEnergy) {
            return false;
        }

        double dx = first.getPosition().getX()
                  - second.getPosition().getX();
        double dy = first.getPosition().getY()
                  - second.getPosition().getY();

        return dx * dx + dy * dy <= radius * radius
                && calculate(first, second) > affinityThreshold;
    }
}
