package greasenbrine.staterule.structures.position;

import greasenbrine.shared.structures.Position;

public class GridPosition2D implements Position {
    private int x;
    private int y;

    public GridPosition2D(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getGridX() {
        return x;
    }

    public int getGridY() {
        return y;
    }

    public void set(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public double getX() {
        return x;
    }

    @Override
    public double getY() {
        return y;
    }

    @Override
    public double getZ() {
        return 0;
    }
}
