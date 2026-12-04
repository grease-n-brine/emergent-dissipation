package greasenbrine.dissipative.motion;

import greasenbrine.dissipative.math.Coordinate;
import greasenbrine.dissipative.math.UniformRandom;

public final class BrownianSteering {
    // One seeded stream keeps steering reproducible for an experiment.
    private final UniformRandom random;

    // Limits a moving Node to bounded angular changes measured in radians.
    private final double maximumTurnAngle;

    public BrownianSteering(long seed, double maximumTurnAngle) {
        assert maximumTurnAngle >= 0 && maximumTurnAngle <= Math.PI
                : "Maximum turn angle must be between 0 and pi radians";

        this.random = new UniformRandom(seed);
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
            heading = Coordinate.getHeading(velocityX, velocityY);

            if (maximumTurnAngle > 0) {
                // The turn is sampled uniformly from [-maximumTurnAngle, maximumTurnAngle).
                double turn = random.nextDouble(-maximumTurnAngle, maximumTurnAngle);
                heading = Coordinate.normalize(heading + turn);
            }
        } else {
            // A stopped Node has no heading, so choose a fresh uniform angle in [0, 2pi).
            heading = random.nextDouble(0, Coordinate.FULL_TURN);
        }

        // The returned vector is unit length and contains [xDirection, yDirection].
        return Coordinate.getDirection(heading);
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
}
