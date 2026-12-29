package greasenbrine.staterule.motion;

public enum BoundaryPolicy2D {
    WRAP,
    CLAMP;

    public int resolve(int coordinate, int extent) {
        if (extent <= 0) {
            throw new IllegalArgumentException("Extent must be positive.");
        }
        return switch (this) {
            case WRAP -> Math.floorMod(coordinate, extent);
            case CLAMP -> Math.max(0, Math.min(coordinate, extent - 1));
        };
    }
}
