package greasenbrine.affinitybias.config;

import java.util.List;
import java.util.Objects;

public record AffinityParameters(double biasScale, List<InteractionFamily> families) {
    public AffinityParameters {
        if (!Double.isFinite(biasScale)) {
            throw new IllegalArgumentException("bias_scale must be finite.");
        }
        families = List.copyOf(Objects.requireNonNull(families, "families"));
        if (families.isEmpty()) {
            throw new IllegalArgumentException("At least one interaction family is required.");
        }

        int familyCount = families.size();
        for (int family = 0; family < familyCount; family++) {
            InteractionFamily current = families.get(family);
            if (current.inner().size() != familyCount) {
                throw new IllegalArgumentException(
                        "Family " + family + " inner vector must contain " + familyCount + " values.");
            }
            if (current.outer().size() != familyCount) {
                throw new IllegalArgumentException(
                        "Family " + family + " outer vector must contain " + familyCount + " values.");
            }
        }

        for (int first = 0; first < familyCount; first++) {
            for (int second = first + 1; second < familyCount; second++) {
                requireReciprocal(families, first, second, true);
                requireReciprocal(families, first, second, false);
            }
        }
    }

    public int familyCount() {
        return families.size();
    }

    public double innerCoefficient(int sourceFamily, int targetFamily) {
        return families.get(sourceFamily).inner().get(targetFamily);
    }

    public double outerCoefficient(int sourceFamily, int targetFamily) {
        return families.get(sourceFamily).outer().get(targetFamily);
    }

    private static void requireReciprocal(
            List<InteractionFamily> families,
            int first,
            int second,
            boolean innerBand) {
        List<Double> firstVector = innerBand ? families.get(first).inner() : families.get(first).outer();
        List<Double> secondVector = innerBand ? families.get(second).inner() : families.get(second).outer();
        if (Double.compare(firstVector.get(second), secondVector.get(first)) != 0) {
            String band = innerBand ? "inner" : "outer";
            throw new IllegalArgumentException(
                    "Reciprocal " + band + " coefficients for families " + first + " and " + second
                            + " must match.");
        }
    }
}
