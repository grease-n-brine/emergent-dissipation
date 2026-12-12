package greasenbrine.shared.structures.position;

public interface Position {
    default double[] getPosition() {
        return new double[]{getX(), getY(), getZ()};
    }

    default double getX() {
        throw new UnsupportedOperationException("X coordinate is not implemented.");
    }

    default double getY() {
        throw new UnsupportedOperationException("Y coordinate is not implemented.");
    }

    default double getZ() {
        throw new UnsupportedOperationException("Z coordinate is not implemented.");
    }
}
