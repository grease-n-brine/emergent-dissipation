package greasenbrine.staterule.motion;

public enum MovementDirection3D implements MovementVector {
    NORTH(0, -1, 0),
    EAST(1, 0, 0),
    SOUTH(0, 1, 0),
    WEST(-1, 0, 0),
    UP(0, 0, 1),
    DOWN(0, 0, -1);

    private final int dx;
    private final int dy;
    private final int dz;

    MovementDirection3D(int dx, int dy, int dz) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
    }

    @Override
    public int deltaX() {
        return dx;
    }

    @Override
    public int deltaY() {
        return dy;
    }

    @Override
    public int deltaZ() {
        return dz;
    }
}
