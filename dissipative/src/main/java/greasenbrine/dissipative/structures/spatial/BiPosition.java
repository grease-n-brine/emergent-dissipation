package greasenbrine.dissipative.structures.spatial;

import greasenbrine.dissipative.structures.Position;

public class BiPosition extends Position {
    private double x;
    private double y;

    public BiPosition() {
    }

    public BiPosition(double x, double y) {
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

    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public double[] getPosition() {
        return new double[]{x, y};
    }

    // Unsupported operations, throwing placeholder exceptions

    @Override
    public double getZ() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
