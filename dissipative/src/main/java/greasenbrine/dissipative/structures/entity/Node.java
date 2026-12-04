package greasenbrine.dissipative.structures.entity;

import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.spatial.BiPosition;
import java.util.HashMap;
import java.util.Map;

public class Node extends Entity {
    private int id;
    private int clusterID;
    private double energy;
    private double stabilityFactor;
    private BiPosition position;
    private double velocityX;
    private double velocityY;
    private double energySoftLimit;
    private double baseLeakageRate;
    private double instabilityLeakageGain;
    private boolean dormant;

    @Override
    public void update() {
        // TODO: Implement Node behavior.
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
        nodeDict.put("dormant", dormant);
        
        return nodeDict;
    }

    public double getLeakagePerTick() {
        double leakage = (baseLeakageRate + getAgitation() * instabilityLeakageGain);
        return leakage;
    }

    public double getAgitation() {
        return (1 - stabilityFactor);
    }

    // boilerplate getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getClusterID() {
        return clusterID;
    }

    public void setClusterID(int clusterID) {
        this.clusterID = clusterID;
    }

    public double getEnergy() {
        return energy;
    }

    public void setEnergy(double energy) {
        this.energy = energy;
    }

    public double getStabilityFactor() {
        return stabilityFactor;
    }

    public void setStabilityFactor(double stabilityFactor) {
        this.stabilityFactor = stabilityFactor;
    }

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
        this.energySoftLimit = energySoftLimit;
    }

    public double getBaseLeakageRate() {
        return baseLeakageRate;
    }

    public void setBaseLeakageRate(double baseLeakageRate) {
        this.baseLeakageRate = baseLeakageRate;
    }

    public double getInstabilityLeakageGain() {
        return instabilityLeakageGain;
    }

    public void setInstabilityLeakageGain(double instabilityLeakageGain) {
        this.instabilityLeakageGain = instabilityLeakageGain;
    }

    public boolean isDormant() {
        return dormant;
    }

    public void setDormant(boolean dormant) {
        this.dormant = dormant;
    }
}