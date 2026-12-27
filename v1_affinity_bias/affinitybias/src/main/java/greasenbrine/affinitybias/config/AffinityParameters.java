package greasenbrine.affinitybias.config;

import greasenbrine.affinitybias.structures.entity.Family;

public record AffinityParameters(double biasScale, double innerSame, double innerAdjacent,
                                 double innerTwoSteps, double innerOpposite, double outerSame,
                                 double outerAdjacent, double outerTwoSteps, double outerOpposite,
                                 int typeCount, double variation, long interactionSeed) {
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
    }

    public AffinityParameters(double biasScale, double innerSame, double innerAdjacent,
                              double innerTwoSteps, double innerOpposite, double outerSame,
                              double outerAdjacent, double outerTwoSteps, double outerOpposite) {
        this(biasScale, innerSame, innerAdjacent, innerTwoSteps, innerOpposite, outerSame,
                outerAdjacent, outerTwoSteps, outerOpposite, 4, 0.25, 5);
    }

    public static AffinityParameters defaults() {
        return new AffinityParameters(0.45, 0.90, 0.35, -0.65, -0.80,
                -0.50, 0.20, -0.35, 0.75, 4, 0.25, 5);
    }

    public double familyAffinity(Family first, Family second, boolean inner) {
        int separation = first.separation(second);
        if (inner) {
            return switch (separation) {
                case 0 -> innerSame;
                case 1 -> innerAdjacent;
                case 2 -> innerTwoSteps;
                case 3 -> innerOpposite;
                default -> throw new IllegalStateException("Unexpected family separation: " + separation);
            };
        }
        return switch (separation) {
            case 0 -> outerSame;
            case 1 -> outerAdjacent;
            case 2 -> outerTwoSteps;
            case 3 -> outerOpposite;
            default -> throw new IllegalStateException("Unexpected family separation: " + separation);
        };
    }
}
