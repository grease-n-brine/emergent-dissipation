package greasenbrine.affinitybias.config;

import java.util.List;
import java.util.Objects;

public record AffinityParameters(
        double biasScale,
        List<InteractionFamily> families,
        List<Double> innerDistanceWeights,
        List<Double> outerDistanceWeights) {
    public AffinityParameters {
        families = List.copyOf(families);

        if (families.isEmpty()) {
            throw new IllegalArgumentException("At least one interaction family is required.");
        }
        int familyCount = families.size();
        int distanceCount = familyCount / 2 + 1;
        innerDistanceWeights = List.copyOf(innerDistanceWeights);
        outerDistanceWeights = List.copyOf(outerDistanceWeights);

        if (innerDistanceWeights.size() != distanceCount
                || outerDistanceWeights.size() != distanceCount) {
            throw new IllegalArgumentException("Distance weights must have family_count / 2 + 1 entries.");
        }
        for (int distance = 0; distance < distanceCount; distance++) {
            if (!Double.isFinite(innerDistanceWeights.get(distance))
                    || !Double.isFinite(outerDistanceWeights.get(distance))) {
                throw new IllegalArgumentException("Distance weights must be finite.");
            }
        }
    }

    public int familyCount() {
        return families.size();
    }

    public double innerCoefficient(int firstFamily, int secondFamily) {
        return innerDistanceWeights.get(familyDistance(firstFamily, secondFamily));
    }

    public double outerCoefficient(int firstFamily, int secondFamily) {
        return outerDistanceWeights.get(familyDistance(firstFamily, secondFamily));
    }

    private int familyDistance(int firstFamily, int secondFamily) {
        int familyCount = families.size();
        Objects.checkIndex(firstFamily, familyCount);
        Objects.checkIndex(secondFamily, familyCount);
        int forwardDistance = Math.abs(firstFamily - secondFamily);
        return Math.min(forwardDistance, familyCount - forwardDistance);
    }
}
