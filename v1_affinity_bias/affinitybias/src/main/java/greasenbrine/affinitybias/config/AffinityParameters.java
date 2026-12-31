package greasenbrine.affinitybias.config;

import java.util.List;
import java.util.Objects;


public record AffinityParameters(double biasScale, List<InteractionFamily> families) {
    public AffinityParameters {
        families = List.copyOf(Objects.requireNonNull(families, "families"));
        
        if (families.isEmpty()) {
            throw new IllegalArgumentException("At least one interaction family is required.");
        }
        int familyCount = families.size();
        for (int familyIndex = 0; familyIndex < familyCount; familyIndex++) {
            InteractionFamily current = families.get(familyIndex);
                if (current.inner().size() != familyCount || current.outer().size() != familyCount) {
                throw new IllegalArgumentException("Every family vector must have one value per family.");
                }
        }

        for (int first = 0; first < familyCount; first++) {
            for (int second = first + 1; second < familyCount; second++) {
                double firstInnerValue = families.get(first).inner().get(second);
                double secondInnerValue = families.get(second).inner().get(first);

                if (Double.compare(firstInnerValue, secondInnerValue) != 0) {
                    throw new IllegalArgumentException("Inner family coefficients must be reciprocal.");
                }
                double firstOuterValue = families.get(first).outer().get(second);
                double secondOuterValue = families.get(second).outer().get(first);

                if (Double.compare(firstOuterValue, secondOuterValue) != 0) {
                    throw new IllegalArgumentException("Outer family coefficients must be reciprocal.");
                }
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
}
