package greasenbrine.staterule.structures.position;

import greasenbrine.shared.structures.Position;

public class GridPosition3D implements Position {
    private int x;
    private int y;
    private int z;

    public GridPosition3D(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getGridX() {
        return x;
    }

    public int getGridY() {
        return y;
    }

    public int getGridZ() {
        return z;
    }

    public void set(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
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
        return z;
    }
}
