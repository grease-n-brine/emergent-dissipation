package greasenbrine.dissipative.motion;

import java.util.SplittableRandom;

public final class BrownianSteering {
    // One seeded stream keeps steering reproducible for an experiment.
    private final SplittableRandom random;

    // Limits a moving Node to bounded angular changes measured in radians.
    private final double maximumTurnAngle;

    public BrownianSteering(long seed, double maximumTurnAngle) {
        assert maximumTurnAngle >= 0 && maximumTurnAngle <= Math.PI
                : "Maximum turn angle must be between 0 and pi radians";

        this.random = new SplittableRandom(seed);
        this.maximumTurnAngle = maximumTurnAngle;
    }

    public double getMaximumTurnAngle() {
        return maximumTurnAngle;
    }

    public double[] getDirection(double velocityX, double velocityY) {
        // Speed only indicates whether the Node has an existing heading.
        double currentSpeed = Math.hypot(velocityX, velocityY);
        double heading;

        if (currentSpeed > 0) {
            // Convert the existing 2D velocity vector into an angle in radians.
            heading = Math.atan2(velocityY, velocityX);

            if (maximumTurnAngle > 0) {
                // nextDouble() is in [0, 1); scaling and offseting it makes
                // the turn uniformly distributed in [-maximumTurnAngle, maximumTurnAngle).
                double turn = (random.nextDouble() * 2 - 1) * maximumTurnAngle;
                heading = normalizeAngle(heading + turn);
            }
        } else {
            // A stopped Node has no heading, so choose a fresh uniform angle in [0, 2pi).
            heading = random.nextDouble() * Math.PI * 2;
        }

        // The returned vector is unit length and contains [xDirection, yDirection].
        return new double[]{
            Math.cos(heading),
            Math.sin(heading)
        };
    }

    public double[] getDirectionWithAttraction(double velocityX,
                                               double velocityY,
                                               double attractionX,
                                               double attractionY,
                                               double attractionGain) {
        assert attractionGain >= 0 : "Attraction gain must be non-negative";

        double[] brownianDirection = getDirection(velocityX, velocityY);

        // A gain of zero preserves the Brownian-only direction.
        if (attractionGain == 0) {
            return brownianDirection;
        }

        // Convert the attraction vector to a unit direction.
        double attractionMagnitude = Math.hypot(attractionX, attractionY);

        if (attractionMagnitude == 0) {
            return brownianDirection;
        }

        // Add weighted Brownian and attraction directions, then normalize again.
        double targetX = brownianDirection[0]
                       + attractionGain * (attractionX / attractionMagnitude);
        double targetY = brownianDirection[1]
                       + attractionGain * (attractionY / attractionMagnitude);
        double targetMagnitude = Math.hypot(targetX, targetY);

        if (targetMagnitude == 0) {
            return brownianDirection;
        }

        return new double[]{
            targetX / targetMagnitude,
            targetY / targetMagnitude
        };
    }

    // Create an independent seeded branch while preserving the same turn limit.
    public BrownianSteering split() {
        return new BrownianSteering(random.nextLong(), maximumTurnAngle);
    }

    private double normalizeAngle(double angle) {
        // Maps an angle into [-pi, pi), so different headings remain comparable.
        double normalized = angle % (Math.PI * 2);

        if (normalized >= Math.PI) {
            normalized -= Math.PI * 2;
        } else if (normalized < -Math.PI) {
            normalized += Math.PI * 2;
        }

        return normalized;
    }
}
