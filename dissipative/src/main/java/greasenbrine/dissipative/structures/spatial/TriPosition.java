package greasenbrine.dissipative.structures.spatial;

public class TriPosition extends Position {
    private double x;
    private double y;
    private double z;

    @Override
    public double[] getPosition() {
        return new double[]{x, y, z};
    }
}
