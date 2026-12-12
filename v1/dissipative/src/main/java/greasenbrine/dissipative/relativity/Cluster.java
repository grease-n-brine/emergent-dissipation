package greasenbrine.dissipative.relativity;

import java.util.HashMap;
import java.util.Map;

import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.entity.Node;

public class Cluster {
    private final long id;
    private final Map<Long, Entity> members;
    private double stability;
    private double totalEnergy;
    private double effectiveStability;
    private double leakageScale;
    private double directionX;
    private double directionY;
    private double centerX;
    private double centerY;

    public Cluster(long id) {
        this.id = id;
        members = new HashMap<>();
    }

    public Entity[] getEntities() {
        return members.values().toArray(Entity[]::new);
    }

    public void addMember(Entity member) {
        members.put(member.getId(), member);
    }

    public void removeMember(long memberID) {
        members.remove(memberID);
    }

    public long getId() {
        return id;
    }

    public boolean isMember(long memberID) {
        return members.containsKey(memberID);
    }

    public double getStability() {
        return stability;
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

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public void recalculateAggregate(double clusterLeakageRetention) {
        if (members.isEmpty()) {
            resetAggregate();
            return;
        }

        stability = 0;
        totalEnergy = 0;
        int memberCount = 0;

        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                stability += node.getEffectiveStability();
                totalEnergy += node.getEnergy();
                memberCount++;
            }
        }

        if (memberCount == 0) {
            resetAggregate();
            return;
        }

        stability = Math.min(1, stability);
        effectiveStability = stability;
        leakageScale = Math.max(0.10, Math.min(1,
                1 - effectiveStability * clusterLeakageRetention));

        double weightedDirectionX = 0;
        double weightedDirectionY = 0;
        double directionWeight = 0;

        for (Entity entity : members.values()) {
            if (!(entity instanceof Node node) || node.isDormant()) {
                continue;
            }

            double velocityMagnitude = Math.hypot(node.getVelocityX(),
                                                  node.getVelocityY());

            if (velocityMagnitude > 0) {
                double weight = node.getEffectiveStability();
                weightedDirectionX
                        += weight * node.getVelocityX() / velocityMagnitude;
                weightedDirectionY
                        += weight * node.getVelocityY() / velocityMagnitude;
                directionWeight += weight;
            }
        }

        if (directionWeight > 0) {
            directionX = weightedDirectionX / directionWeight;
            directionY = weightedDirectionY / directionWeight;
            double directionMagnitude = Math.hypot(directionX, directionY);

            if (directionMagnitude > 0) {
                directionX /= directionMagnitude;
                directionY /= directionMagnitude;
            }
        } else {
            directionX = 0;
            directionY = 0;
        }

        double weightedCenterX = 0;
        double weightedCenterY = 0;
        double centerWeight = 0;

        for (Entity entity : members.values()) {
            if (!(entity instanceof Node node) || node.isDormant()) {
                continue;
            }

            double weight = node.getEffectiveStability();
            weightedCenterX += weight * node.getPosition().getX();
            weightedCenterY += weight * node.getPosition().getY();
            centerWeight += weight;
        }

        if (centerWeight > 0) {
            centerX = weightedCenterX / centerWeight;
            centerY = weightedCenterY / centerWeight;
        } else {
            centerX = 0;
            centerY = 0;
        }
    }

    public void applyClusterLeakage(double minimumLeakage,
                                    double unstableLeakageGain) {
        if (members.isEmpty()) {
            return;
        }

        double clusterEnergy = 0;
        for (Entity entity : members.values()) {
            if (entity instanceof Node node && !node.isDormant()) {
                clusterEnergy += node.getEnergy();
            }
        }

        double agitation = 1 - effectiveStability;
        double clusterLeakage = minimumLeakage
                              + agitation * unstableLeakageGain;
        double remainingEnergy = Math.max(0,
                                          clusterEnergy - clusterLeakage);

        double remainingFraction = clusterEnergy == 0
                ? 0
                : remainingEnergy / clusterEnergy;

        for (Entity entity : members.values()) {
            if (!(entity instanceof Node node) || node.isDormant()) {
                continue;
            }

            if (remainingEnergy == 0) {
                node.setEnergy(0);
            } else {
                node.setEnergy(node.getEnergy() * remainingFraction);
            }
        }

        totalEnergy = remainingEnergy;
    }

    private void resetAggregate() {
        stability = 0;
        totalEnergy = 0;
        effectiveStability = 0;
        leakageScale = 1;
        directionX = 0;
        directionY = 0;
        centerX = 0;
        centerY = 0;
    }
}
