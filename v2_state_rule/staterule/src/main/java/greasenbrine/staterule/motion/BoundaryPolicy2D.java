package greasenbrine.staterule.motion;

public enum BoundaryPolicy2D {
    WRAP;

    public int resolve(int coordinate, int extent) {
        if (extent <= 0) {
            throw new IllegalArgumentException("Extent must be positive.");
        }
        return Math.floorMod(coordinate, extent);
    }
}
