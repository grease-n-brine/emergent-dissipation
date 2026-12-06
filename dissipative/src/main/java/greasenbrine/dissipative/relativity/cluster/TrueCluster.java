package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.entity.Node;
import java.util.Map;
import java.util.HashMap;

public class TrueCluster extends Cluster {
    private long id;
    private Map<Long, Entity> members;
    private double fractionalEnergy;
    private double stability;
    private double affinity;

    public TrueCluster(long id) {
        this.id = id;
        members = new HashMap<>();
    }

    @Override
    public Entity[] getEntities() {
        return (Entity[]) members.values().toArray(Entity[]::new);
    }

    public void addMember(Entity e) {
        members.put(e.getId(), e);
    }

    public void removeMember(long id) {
        members.remove(id);
    }

    public long getId() {
        return id;
    }

    public boolean isMember(long id) {
        return members.containsKey(id);
    }

    public double getFractionalEnergy() {
        return fractionalEnergy;
    }

    public double getStability() {
        return stability;
    }

    public double getAffinity() {
        return affinity;
    }

    public void recalculateAffinity(double preferredFraction, double tolerance) {
        if (members.isEmpty()) {
            fractionalEnergy = 0;
            stability = 0;
            affinity = 0;
            return;
        }

        double totalEnergy = 0;
        double totalSoftLimit = 0;
        double totalStability = 0;
        
        int memberCount = 0;
        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                totalEnergy += node.getEnergy();
                totalSoftLimit += node.getEnergySoftLimit();
                totalStability += node.getStabilityFactor();
                memberCount++;
            }
        }

        if (memberCount == 0) {
            fractionalEnergy = 0;
            stability = 0;
            affinity = 0;
            return;
        }

        fractionalEnergy = totalSoftLimit == 0
                ? 0
                : totalEnergy / totalSoftLimit;
        stability = totalStability / memberCount;

        double difference = (fractionalEnergy - preferredFraction) / tolerance;
        double readiness = tolerance <= 0
                ? fractionalEnergy == preferredFraction ? 1 : 0
                : Math.exp(-(difference * difference));

        double fractionalEnergyDispersion = calculateFractionalEnergyDispersion();
        double stabilityDispersion = calculateStabilityDispersion();

        affinity = readiness
                * (1 - Math.min(1, fractionalEnergyDispersion))
                * (1 - Math.min(1, stabilityDispersion));
    }

    private double calculateFractionalEnergyDispersion() {
        if (members.isEmpty()) {
            return 0;
        }

        double squaredDifferenceTotal = 0;
        int memberCount = 0;

        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                double fractionalEnergy = node.getEnergySoftLimit() == 0
                        ? 0
                        : node.getEnergy() / node.getEnergySoftLimit();
                double difference = fractionalEnergy - this.fractionalEnergy;
                squaredDifferenceTotal += difference * difference;
                memberCount++;
            }
        }

        if (memberCount == 0) {
            return 0;
        }

        return Math.sqrt(squaredDifferenceTotal / memberCount);
    }

    private double calculateStabilityDispersion() {
        if (members.isEmpty()) {
            return 0;
        }

        double squaredDifferenceTotal = 0;
        int memberCount = 0;

        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                double difference = node.getStabilityFactor() - stability;
                squaredDifferenceTotal += difference * difference;
                memberCount++;
            }
        }

        if (memberCount == 0) {
            return 0;
        }

        return Math.sqrt(squaredDifferenceTotal / memberCount);
    }
}
