package greasenbrine.staterule.motion;

public enum MovementDirection2D implements MovementVector {
    NORTH(0, -1),
    EAST(1, 0),
    SOUTH(0, 1),
    WEST(-1, 0);

    private final int dx;
    private final int dy;

    MovementDirection2D(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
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
    public int deltaZ() throws UnsupportedOperationException {
        throw new UnsupportedOperationException("MovementDirection2D does not support deltaZ.");
    }

    public MovementDirection2D turnLeft() {
        return switch (this) {
            case NORTH -> WEST;
            case WEST -> SOUTH;
            case SOUTH -> EAST;
            case EAST -> NORTH;
        };
    }

    public MovementDirection2D turnRight() {
        return switch (this) {
            case NORTH -> EAST;
            case EAST -> SOUTH;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }
}
