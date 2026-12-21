package greasenbrine.dissipative.structures.spatial;

import greasenbrine.dissipative.structures.Position;

public class TriPosition extends Position {
    private double x;
    private double y;
    private double z;

    @Override
    public double[] getPosition() {
        return new double[]{x, y, z};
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
