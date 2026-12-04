package greasenbrine.dissipative.structures.spatial;

import greasenbrine.dissipative.structures.entity.Position;

public class BiPosition extends Position {
    private double x;
    private double y;
    
    @Override
    public double[] getPosition() {
        return new double[]{x, y};
    }
}
