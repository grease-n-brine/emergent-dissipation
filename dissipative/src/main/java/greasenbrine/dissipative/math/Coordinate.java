package greasenbrine.dissipative.math;

public final class Coordinate {
    public static final double FULL_TURN = Math.PI * 2;

    private Coordinate() {
    }

    public static double normalize(double angle) {
        double normalized = angle % FULL_TURN;

        if (normalized >= Math.PI) {
            normalized -= FULL_TURN;
        } else if (normalized < -Math.PI) {
            normalized += FULL_TURN;
        }

        return normalized;
    }

    public static double[] getDirection(double heading) {
        return new double[]{
            Math.cos(heading),
            Math.sin(heading)
        };
    }

    public static double getHeading(double componentX, double componentY) {
        if (Math.hypot(componentX, componentY) == 0) {
            throw new IllegalArgumentException("Cannot calculate heading of a zero-length vector");
        }

        return Math.atan2(componentY, componentX);
    }
}
