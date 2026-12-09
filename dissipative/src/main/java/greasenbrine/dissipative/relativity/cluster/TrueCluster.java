package greasenbrine.dissipative.relativity.cluster;

import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.entity.Node;
import java.util.HashMap;
import java.util.Map;

public class TrueCluster extends Cluster {
    private final long id;
    private final Map<Long, Entity> members;
    private double stability;
    private double weightedStability;
    private double totalEnergy;
    private double effectiveStability;
    private double leakageScale;
    private double directionX;
    private double directionY;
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

    public double getStability() {
        return stability;
    }

    public double getAffinity() {
        return affinity;
    }

    public double getWeightedStability() {
        return weightedStability;
    }

    public double getTotalEnergy() {
        return totalEnergy;
    }

    public double getEffectiveStability() {
        return effectiveStability;
    }

    public double getLeakageScale() {
        return leakageScale;
    }

    public double getDirectionX() {
        return directionX;
    }

    public double getDirectionY() {
        return directionY;
    }

    public void recalculateAggregate(double clusterLeakageRetention) {
        if (members.isEmpty()) {
            stability = 0;
            weightedStability = 0;
            totalEnergy = 0;
            effectiveStability = 0;
            leakageScale = 1;
            directionX = 0;
            directionY = 0;
            affinity = 0;
            return;
        }

        double totalStability = 0;
        int memberCount = 0;
        totalEnergy = 0;

        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                double nodeStability = node.getEffectiveStability();

                totalStability += nodeStability;
                totalEnergy += node.getEnergy();
                memberCount++;
            }
        }

        if (memberCount == 0) {
            stability = 0;
            weightedStability = 0;
            totalEnergy = 0;
            effectiveStability = 0;
            leakageScale = 1;
            return;
        }

        stability = Math.min(1, totalStability);
        weightedStability = stability;
        effectiveStability = stability;

        leakageScale = Math.max(0.10, Math.min(1,
                1 - effectiveStability * clusterLeakageRetention));

        double stabilityWeightedDirectionX = 0;
        double stabilityWeightedDirectionY = 0;
        double directionWeight = 0;

        for (Entity entity : members.values()) {
            if (!(entity instanceof Node node) || node.isDormant()) {
                continue;
            }

            double vx = node.getVelocityX();
            double vy = node.getVelocityY();
            double magnitude = Math.hypot(vx, vy);

            if (magnitude > 0) {
                double weight = node.getEffectiveStability();
                stabilityWeightedDirectionX
                        += weight * vx / magnitude;
                stabilityWeightedDirectionY
                        += weight * vy / magnitude;
                directionWeight += weight;
            }
        }

        if (directionWeight > 0) {
            directionX = stabilityWeightedDirectionX / directionWeight;
            directionY = stabilityWeightedDirectionY / directionWeight;
            double directionMagnitude = Math.hypot(directionX, directionY);

            if (directionMagnitude > 0) {
                directionX /= directionMagnitude;
                directionY /= directionMagnitude;
            }
        } else {
            directionX = 0;
            directionY = 0;
        }

        double stabilityDispersion = calculateStabilityDispersion();
        affinity = 1 - Math.min(1, stabilityDispersion);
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
