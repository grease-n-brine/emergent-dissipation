package greasenbrine.conwayengine.structures.parameters;

/**
 * Represents the diffusion parameters for the M0+ or required models in the Conway Engine simulation.
 * @param coefficient the diffusion coefficient, must be in [0, 1/8], 0 being no diffusion and 1/8 being maximum diffusion
 */
public record DiffusionParameters(double coefficient) {
    public DiffusionParameters {
        if (!Double.isFinite(coefficient) || coefficient < 0.0 || coefficient > 1.0 / 8.0) {
            throw new IllegalArgumentException("coefficient must be finite and in [0, 1/8]");
        }
    }
}
