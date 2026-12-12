package greasenbrine.shared.structures.spatial;

import greasenbrine.shared.structures.position.Position;

public class TriPosition implements Position {
    private double x;
    private double y;
    private double z;

    public TriPosition() {
    }

    public TriPosition(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void set(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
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
    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    @Override
    public double[] getPosition() {
        return new double[]{x, y, z};
    }
}
