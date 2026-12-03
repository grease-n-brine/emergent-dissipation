package greasenbrine.dissipative.structures.entity;

import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.spatial.BiPosition;

public class Node extends Entity {
    private final int id;
    private double energy;
    private double stabilityFactor;
    private final BiPosition position;
    private final double energySoftLimit;
    private final double baseLeakageRate;
    private final double unstableLeakageRate;
    private boolean dormant;

    public Node(int id, double energy, double stabilityFactor, BiPosition position,
                double energySoftLimit, double baseLeakageRate,
                double unstableLeakageRate) {
        this.id = id;
        this.energy = Math.max(0.0, energy);
        this.stabilityFactor = clamp(stabilityFactor, 0.0, 1.0);
        this.position = position;
        this.energySoftLimit = Math.max(0.0, energySoftLimit);
        this.baseLeakageRate = Math.max(0.0, baseLeakageRate);
        this.unstableLeakageRate = Math.max(0.0, unstableLeakageRate);
        this.dormant = this.energy == 0.0;
    }

    public int getId() {
        return id;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        this.energy = Math.max(0.0, energy);
        this.dormant = this.energy == 0.0;
    }

    public double getStabilityFactor() {
        return stabilityFactor;
    }

    public void setStabilityFactor(double stabilityFactor) {
        this.stabilityFactor = clamp(stabilityFactor, 0.0, 1.0);
    }

    public double getAgitation() {
        return 1.0 - stabilityFactor;
    }

    public BiPosition getPosition() {
        return position;
    }

    public double getEnergySoftLimit() {
        return energySoftLimit;
    }

    public double getBaseLeakageRate() {
        return baseLeakageRate;
    }

    public double getUnstableLeakageRate() {
        return unstableLeakageRate;
    }

    public boolean isDormant() {
        return dormant;
    }

    public double calculateLeakage() {
        if (dormant) {
            return 0.0;
        }

        return baseLeakageRate + getAgitation() * unstableLeakageRate;
    }

    @Override
    public void update() {
        if (dormant) {
            return;
        }

        energy = Math.max(0.0, energy - calculateLeakage());

        if (energy == 0.0) {
            dormant = true;
        }
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
