package greasenbrine.conwayengine.structures.parameters;

public record DiffusionParameters(double coefficient) {
    public DiffusionParameters {
        if (!Double.isFinite(coefficient) || coefficient < 0.0 || coefficient > 1.0 / 8.0) {
            throw new IllegalArgumentException("coefficient must be finite and in [0, 1/8]");
        }
    }
}
