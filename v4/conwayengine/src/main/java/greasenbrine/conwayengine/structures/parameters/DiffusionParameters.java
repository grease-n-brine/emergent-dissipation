package greasenbrine.conwayengine.structures.parameters;

public record DiffusionParameters(double... diffusionCoefficient) {
    public DiffusionParameters {
        if (diffusionCoefficient == null || diffusionCoefficient.length == 0) {
            throw new IllegalArgumentException("diffusionCoefficient must have at least one element");
        }
        for (double coeff : diffusionCoefficient) {
            if (coeff <= 0) {
                throw new IllegalArgumentException("diffusionCoefficient elements must be positive");
            }
        }
    }

    public int getNumberOfCoefficients() {
        return diffusionCoefficient.length;
    }
}
