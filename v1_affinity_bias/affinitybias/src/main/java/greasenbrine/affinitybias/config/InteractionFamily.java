package greasenbrine.affinitybias.config;

import java.util.List;
import java.util.Objects;

public record InteractionFamily(int colorRgb, List<Double> inner, List<Double> outer) {
    public InteractionFamily {
        inner = finiteVector(inner, "inner");
        outer = finiteVector(outer, "outer");
    }

    private static List<Double> finiteVector(List<Double> values, String name) {
        List<Double> copy = List.copyOf(Objects.requireNonNull(values, name));

        for (double value : copy) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException(name + " family coefficients must be finite.");
            }
        }
        return copy;
    }
}
