package greasenbrine.dissipative.structures.entity;

import greasenbrine.dissipative.motion.BrownianSteering;
import greasenbrine.dissipative.motion.JitterSpeedCalculator;
import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.spatial.BiPosition;
import java.util.HashMap;
import java.util.Map;

public class Node extends Entity {
    private long id;
    private long clusterID;
    private double energy;
    private double stabilityFactor;
    private BiPosition position;
    private double velocityX;
    private double velocityY;
    private double energySoftLimit;
    private double baseLeakageRate;
    private double instabilityLeakageGain;
    private double baselineJitterSpeed;
    private double jitterSpeedGain;
    private double maximumJitterSpeed;
    private BrownianSteering steering;
    private long steeringSeed;
    private double maximumTurnAngle;
    private boolean dormant;

    public Node() {
        steeringSeed = 0L;
        maximumTurnAngle = Math.PI / 6;
        steering = new BrownianSteering(steeringSeed, maximumTurnAngle);
    }

    @Override
    public void update() {
        if (dormant) {
            velocityX = 0;
            velocityY = 0;
            return;
        }

        double leakage = getLeakagePerTick();
        energy = Math.max(0, energy - leakage);

        if (energy == 0) {
            dormant = true;
            velocityX = 0;
            velocityY = 0;
            return;
        }

        double jitterSpeed = getJitterSpeed();
        double[] direction = steering.getDirection(velocityX, velocityY);

        velocityX = direction[0] * jitterSpeed;
        velocityY = direction[1] * jitterSpeed;

        position.setX(position.getX() + velocityX);
        position.setY(position.getY() + velocityY);
    }

    public Map<String, Object> toDictionaryMap() {
        Map<String, Object> nodeDict = new HashMap<>();
        nodeDict.put("id", id);
        nodeDict.put("clusterID", clusterID);
        nodeDict.put("energy", energy);
        nodeDict.put("stabilityFactor", stabilityFactor);
        nodeDict.put("position", position);
        nodeDict.put("velocityX", velocityX);
        nodeDict.put("velocityY", velocityY);
        nodeDict.put("energySoftLimit", energySoftLimit);
        nodeDict.put("baseLeakageRate", baseLeakageRate);
        nodeDict.put("instabilityLeakageGain", instabilityLeakageGain);
        nodeDict.put("baselineJitterSpeed", baselineJitterSpeed);
        nodeDict.put("jitterSpeedGain", jitterSpeedGain);
        nodeDict.put("maximumJitterSpeed", maximumJitterSpeed);
        nodeDict.put("steeringSeed", steeringSeed);
        nodeDict.put("maximumTurnAngle", maximumTurnAngle);
        nodeDict.put("dormant", dormant);
        
        return nodeDict;
    }

    public double getLeakagePerTick() {
        assert stabilityFactor >= 0 && stabilityFactor <= 1 : "Stability factor must be between 0 and 1";
        assert baseLeakageRate >= 0 : "Base leakage rate must be non-negative";
        assert instabilityLeakageGain >= 0 : "Instability leakage gain must be non-negative";
        
        double leakage = (baseLeakageRate + getAgitation() * instabilityLeakageGain);
        
        return leakage;
    }

    public double getRelativeLeakage() {
        return JitterSpeedCalculator.calculateRelativeLeakage(getLeakagePerTick(),
                                                              energySoftLimit);
    }

    public double getJitterSpeed() {
        return JitterSpeedCalculator.calculate(getLeakagePerTick(),
                                               energySoftLimit,
                                               baselineJitterSpeed,
                                               jitterSpeedGain,
                                               maximumJitterSpeed);
    }

    public double getAgitation() {
        return (1 - stabilityFactor);
    }

    // boilerplate getters and setters

    @Override
    public long getId() {
        return id;
    }

    public void setId(long id) {
        assert id >= 0 : "ID must be non-negative";
        this.id = id;
    }

    public long getClusterID() {
        return clusterID;
    }

    public void setClusterID(long clusterID) {
        assert clusterID >= 0 : "Cluster ID must be non-negative";
        this.clusterID = clusterID;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        assert energy >= 0 : "Energy must be non-negative";

        if (energy == 0) {
            setDormant(true);
        }
        this.energy = energy;
    }

    public double getStabilityFactor() {
        return stabilityFactor;
    }

    public void setStabilityFactor(double stabilityFactor) {
        assert stabilityFactor >= 0 && stabilityFactor <= 1 : "Stability factor must be between 0 and 1";
        this.stabilityFactor = stabilityFactor;
    }

    @Override
    public BiPosition getPosition() {
        return position;
    }

    public void setPosition(BiPosition position) {
        this.position = position;
    }

    public double getVelocityX() {
        return velocityX;
    }

    public void setVelocityX(double velocityX) {
        this.velocityX = velocityX;
    }

    public double getVelocityY() {
        return velocityY;
    }

    public void setVelocityY(double velocityY) {
        this.velocityY = velocityY;
    }

    public double getEnergySoftLimit() {
        return energySoftLimit;
    }

    public void setEnergySoftLimit(double energySoftLimit) {
        assert energySoftLimit >= 0 : "Energy soft limit must be non-negative";
        this.energySoftLimit = energySoftLimit;
    }

    public double getBaseLeakageRate() {
        return baseLeakageRate;
    }

    public void setBaseLeakageRate(double baseLeakageRate) {
        assert baseLeakageRate >= 0 : "Base leakage rate must be non-negative";
        this.baseLeakageRate = baseLeakageRate;
    }

    public double getInstabilityLeakageGain() {
        return instabilityLeakageGain;
    }

    public void setInstabilityLeakageGain(double instabilityLeakageGain) {
        assert instabilityLeakageGain >= 0 : "Instability leakage gain must be non-negative";
        this.instabilityLeakageGain = instabilityLeakageGain;
    }

    public double getBaselineJitterSpeed() {
        return baselineJitterSpeed;
    }

    public void setBaselineJitterSpeed(double baselineJitterSpeed) {
        assert baselineJitterSpeed >= 0 : "Baseline jitter speed must be non-negative";
        this.baselineJitterSpeed = baselineJitterSpeed;
    }

    public double getJitterSpeedGain() {
        return jitterSpeedGain;
    }

    public void setJitterSpeedGain(double jitterSpeedGain) {
        assert jitterSpeedGain >= 0 : "Jitter speed gain must be non-negative";
        this.jitterSpeedGain = jitterSpeedGain;
    }

    public double getMaximumJitterSpeed() {
        return maximumJitterSpeed;
    }

    public void setMaximumJitterSpeed(double maximumJitterSpeed) {
        assert maximumJitterSpeed >= 0 : "Maximum jitter speed must be non-negative";
        this.maximumJitterSpeed = maximumJitterSpeed;
    }

    public long getSteeringSeed() {
        return steeringSeed;
    }

    public void setSteeringSeed(long steeringSeed) {
        this.steeringSeed = steeringSeed;
        steering = new BrownianSteering(steeringSeed, maximumTurnAngle);
    }

    public double getMaximumTurnAngle() {
        return maximumTurnAngle;
    }

    public void setMaximumTurnAngle(double maximumTurnAngle) {
        assert maximumTurnAngle >= 0 && maximumTurnAngle <= Math.PI
                : "Maximum turn angle must be between 0 and pi radians";

        this.maximumTurnAngle = maximumTurnAngle;
        steering = new BrownianSteering(steeringSeed, maximumTurnAngle);
    }

    public boolean isDormant() {
        return dormant;
    }

    public void setDormant(boolean dormant) {
        this.dormant = dormant;
    }
}