package greasenbrine.affinitybias.config;

import java.util.Map;

public record AffinityParameters(double biasScale, double innerSame, double innerAdjacent,
                                 double innerTwoSteps, double innerOpposite, double outerSame,
                                 double outerAdjacent, double outerTwoSteps, double outerOpposite,
                                 int typeCount, double variation, long interactionSeed,
                                 Map<String, Double> overrides) {
    public static final int MAX_TYPES = 20;

    public AffinityParameters {
        for (double value : new double[]{biasScale, innerSame, innerAdjacent, innerTwoSteps,
                innerOpposite, outerSame, outerAdjacent, outerTwoSteps, outerOpposite}) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Affinity parameters must be finite");
            }
        }
        if (typeCount < 1 || typeCount > MAX_TYPES) {
            throw new IllegalArgumentException("type_count must be between 1 and " + MAX_TYPES);
        }
        if (!(variation >= 0 && variation <= 1)) {
            throw new IllegalArgumentException("interaction_variation must be in [0, 1]");
        }
        for (double value : overrides.values()) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Vector overrides must be finite");
            }
        }
        overrides = Map.copyOf(overrides);
    }

    public static AffinityParameters defaults() {
        return new AffinityParameters(0.45, 0.90, 0.35, -0.65, -0.80,
                -0.50, 0.20, -0.35, 0.75, 6, 0, 5, Map.of());
    }
}
