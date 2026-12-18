package greasenbrine.conwayengine.structures.parameters;

public record DiffusionParameters(double... coefficients) {
    public DiffusionParameters {
        for (double coefficient : coefficients) {
            if (!Double.isFinite(coefficient) || coefficient < 0.0 || coefficient > 1.0 / 8.0) {
                throw new IllegalArgumentException("coefficient must be finite and in [0, 1/8]");
            }
        }
    }

    public double getCoefficient(int index) {
        return coefficients[index];
    }

    public double getCoefficient() {
        return coefficients[0];
    }

    public int getCoefficientCount() {
        return coefficients.length;
    }
}
