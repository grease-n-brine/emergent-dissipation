package greasenbrine.shared.structures.spatial;

import greasenbrine.shared.structures.position.Position;

public class BiPosition implements Position {
    private double x;
    private double y;

    public BiPosition() {
    }

    public BiPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    @Override
    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    @Override
    public double[] getPosition() {
        return new double[]{x, y};
    }

    @Override
    public double getZ() {
        throw new UnsupportedOperationException("A 2D position has no Z coordinate.");
    }
}
