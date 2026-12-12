package greasenbrine.dissipative.structures.entity;

import java.util.HashMap;
import java.util.Map;

import greasenbrine.dissipative.motion.BrownianSteering;
import greasenbrine.dissipative.motion.JitterSpeedCalculator;
import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.spatial.BiPosition;

public class Node extends Entity {
    private long id;
    private long clusterID;
    private double energy;
    private double stabilityFactor;
    private double effectiveStabilityFactor;
    private double stabilityConversionCost;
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

    private double clusterLeakageScale = 1;
    private double clusterDirectionX;
    private double clusterDirectionY;
    private double clusterDirectionGain;
    private double clusterCenterX;
    private double clusterCenterY;
    private double clusterCenterGain;
    private double wallNormalX;
    private double wallNormalY;
    private double wallRepulsionGain;

    public Node() {
        steeringSeed = 0L;
        maximumTurnAngle = Math.PI / 6;
        steering = new BrownianSteering(steeringSeed, maximumTurnAngle);
        effectiveStabilityFactor = 0;
        stabilityConversionCost = 25.0;
    }

    @Override
    public void update() {
        if (dormant) {
            velocityX = 0;
            velocityY = 0;
            return;
        }

        double leakage = getLeakagePerTick() * clusterLeakageScale;
        energy = Math.max(0, energy - leakage);

        if (energy == 0) {
            dormant = true;
            velocityX = 0;
            velocityY = 0;
            return;
        }

        double jitterSpeed = getJitterSpeed();
        double[] direction;

        if (clusterCenterGain > 0 && position != null) {
            double attractionX = clusterCenterX - position.getX();
            double attractionY = clusterCenterY - position.getY();
            direction = steering.getDirectionWithAttraction(
                    velocityX,
                    velocityY,
                    attractionX,
                    attractionY,
                    clusterCenterGain);
        } else {
            direction = steering.getDirection(velocityX, velocityY);
        }

        double wallMagnitude = Math.hypot(wallNormalX, wallNormalY);
        if (wallMagnitude > 0 && wallRepulsionGain > 0) {
            double targetX = direction[0]
                    + wallRepulsionGain * wallNormalX / wallMagnitude;
            double targetY = direction[1]
                    + wallRepulsionGain * wallNormalY / wallMagnitude;
            double targetMagnitude = Math.hypot(targetX, targetY);

            if (targetMagnitude > 0) {
                direction = new double[]{
                    targetX / targetMagnitude,
                    targetY / targetMagnitude
                };
            }
        }

        double clusterMagnitude = Math.hypot(clusterDirectionX,
                                             clusterDirectionY);
        if (clusterMagnitude > 0 && clusterDirectionGain > 0) {
            double targetX = direction[0]
                    + clusterDirectionGain * clusterDirectionX;
            double targetY = direction[1]
                    + clusterDirectionGain * clusterDirectionY;
            double targetMagnitude = Math.hypot(targetX, targetY);

            if (targetMagnitude > 0) {
                direction = new double[]{
                    targetX / targetMagnitude,
                    targetY / targetMagnitude
                };
            }
        }

        velocityX = direction[0] * jitterSpeed;
        velocityY = direction[1] * jitterSpeed;

        position.setX(position.getX() + velocityX);
        position.setY(position.getY() + velocityY);

        wallNormalX = 0;
        wallNormalY = 0;
        wallRepulsionGain = 0;
    }

    public Map<String, Object> toDictionaryMap() {
        Map<String, Object> nodeDict = new HashMap<>();
        nodeDict.put("id", id);
        nodeDict.put("clusterID", clusterID);
        nodeDict.put("energy", energy);
        nodeDict.put("stabilityFactor", stabilityFactor);
        nodeDict.put("effectiveStabilityFactor", effectiveStabilityFactor);
        nodeDict.put("stabilityConversionCost", stabilityConversionCost);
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
        nodeDict.put("clusterDirectionGain", clusterDirectionGain);
        nodeDict.put("clusterCenterX", clusterCenterX);
        nodeDict.put("clusterCenterY", clusterCenterY);
        nodeDict.put("clusterCenterGain", clusterCenterGain);

        return nodeDict;
    }

    public double getLeakagePerTick() {
        assert stabilityFactor >= 0 && stabilityFactor <= 1 : "Stability factor must be between 0 and 1";
        assert baseLeakageRate >= 0 : "Base leakage rate must be non-negative";
        assert instabilityLeakageGain >= 0 : "Instability leakage gain must be non-negative";

        double leakage = (baseLeakageRate + getAgitation() * instabilityLeakageGain);

        return leakage;
    }

    public double getJitterSpeed() {
        return JitterSpeedCalculator.calculate(getAgitation(),
                baselineJitterSpeed,
                jitterSpeedGain,
                maximumJitterSpeed);
    }

    public double getAgitation() {
        return (1 - effectiveStabilityFactor);
    }

    public double getEffectiveStability() {
        return effectiveStabilityFactor;
    }

    public void setEffectiveStability(double effectiveStability) {
        assert effectiveStability >= 0 && effectiveStability <= 1
                : "Effective stability must be between 0 and 1";
        effectiveStabilityFactor = effectiveStability;
    }

    public void setStabilityConversionCost(double cost) {
        assert cost >= 0 : "Stability conversion cost must be non-negative";
        stabilityConversionCost = cost;
    }

    public boolean canShedStability(double stabilityAmount) {
        return stabilityAmount >= 0
                && effectiveStabilityFactor - stabilityAmount >= 0
                && energy + stabilityConversionCost * stabilityAmount
                   <= energySoftLimit;
    }

    public boolean canBuyStability(double stabilityAmount) {
        return stabilityAmount >= 0
                && effectiveStabilityFactor + stabilityAmount <= 1
                && energy >= stabilityConversionCost * stabilityAmount;
    }

    public boolean shedStability(double stabilityAmount) {
        if (!canShedStability(stabilityAmount)) {
            return false;
        }

        effectiveStabilityFactor -= stabilityAmount;
        energy = Math.min(energySoftLimit,
                energy + stabilityConversionCost * stabilityAmount);
        return true;
    }

    public boolean buyStability(double stabilityAmount) {
        if (!canBuyStability(stabilityAmount)) {
            return false;
        }

        effectiveStabilityFactor += stabilityAmount;
        energy = Math.max(0,
                energy - stabilityConversionCost * stabilityAmount);
        return true;
    }

    public void applyLowEnergyStabilityShedding(double energyThreshold) {
        if (dormant || effectiveStabilityFactor <= stabilityFactor
                || energy >= energyThreshold
                || energySoftLimit <= 0
                || stabilityConversionCost <= 0) {
            return;
        }

        double stabilityToShed = Math.min(
                effectiveStabilityFactor - stabilityFactor,
                (energySoftLimit - energy) / stabilityConversionCost);

        if (stabilityToShed > 0) {
            shedStability(stabilityToShed);
        }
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

        this.energy = energy;
        if (energy == 0) {
            setDormant(true);
            velocityX = 0;
            velocityY = 0;
        }
    }

    public double getStabilityFactor() {
        return stabilityFactor;
    }

    public void setStabilityFactor(double stabilityFactor) {
        assert stabilityFactor >= 0 && stabilityFactor <= 1 : "Stability factor must be between 0 and 1";
        this.stabilityFactor = stabilityFactor;
        if (effectiveStabilityFactor == 0) {
            effectiveStabilityFactor = stabilityFactor;
        }
    }

    public double getEffectiveStabilityFactor() {
        return effectiveStabilityFactor;
    }

    public void setEffectiveStabilityFactor(double effectiveStabilityFactor) {
        assert effectiveStabilityFactor >= 0 && effectiveStabilityFactor <= 1 : "Effective stability factor must be between 0 and 1";
        this.effectiveStabilityFactor = effectiveStabilityFactor;
    }

    public double getStabilityConversionCost() {
        return stabilityConversionCost;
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

    public void setClusterMotion(double leakageScale,
                                 double directionX,
                                 double directionY,
                                 double directionGain,
                                 double centerX,
                                 double centerY,
                                 double centerGain) {
        assert leakageScale >= 0 : "Cluster leakage scale must be non-negative";
        assert directionGain >= 0 : "Cluster direction gain must be non-negative";
        assert centerGain >= 0 : "Cluster center gain must be non-negative";

        clusterLeakageScale = leakageScale;
        clusterDirectionX = directionX;
        clusterDirectionY = directionY;
        clusterDirectionGain = directionGain;
        clusterCenterX = centerX;
        clusterCenterY = centerY;
        clusterCenterGain = centerGain;
    }

    public void clearClusterMotion() {
        clusterLeakageScale = 1;
        clusterDirectionX = 0;
        clusterDirectionY = 0;
        clusterDirectionGain = 0;
        clusterCenterX = 0;
        clusterCenterY = 0;
        clusterCenterGain = 0;
    }

    public void setWallRepulsion(double normalX, double normalY, double gain) {
        double magnitude = Math.hypot(normalX, normalY);
        if (magnitude == 0 || gain <= 0) {
            wallNormalX = 0;
            wallNormalY = 0;
            wallRepulsionGain = 0;
            return;
        }

        wallNormalX += normalX;
        wallNormalY += normalY;
        double accumulatedMagnitude = Math.hypot(wallNormalX, wallNormalY);
        if (accumulatedMagnitude > 0) {
            wallNormalX /= accumulatedMagnitude;
            wallNormalY /= accumulatedMagnitude;
        }
        wallRepulsionGain = Math.max(wallRepulsionGain, gain);
    }
}