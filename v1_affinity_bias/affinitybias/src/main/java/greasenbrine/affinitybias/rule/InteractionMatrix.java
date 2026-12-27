package greasenbrine.affinitybias.rule;

import java.util.Objects;
import java.util.SplittableRandom;
import java.util.TreeMap;

import greasenbrine.affinitybias.config.AffinityParameters;

public final class InteractionMatrix {
    private final double[][] inner;
    private final double[][] outer;

    public InteractionMatrix(AffinityParameters parameters) {
        Objects.requireNonNull(parameters, "parameters");
        int count = parameters.typeCount();
        double[] innerDrive = {parameters.innerSame(), parameters.innerAdjacent(),
                parameters.innerTwoSteps(), parameters.innerOpposite()};
        double[] outerDrive = {parameters.outerSame(), parameters.outerAdjacent(),
                parameters.outerTwoSteps(), parameters.outerOpposite()};
        SplittableRandom random = new SplittableRandom(parameters.interactionSeed());
        inner = new double[count][count];
        outer = new double[count][count];
        for (int p = 0; p < count; p++) {
            for (int q = p; q < count; q++) {
                int steps = Math.min(q - p, count - (q - p));
                // With six types, position is just the number of steps around the ring.
                double position = count == 1 ? 0 : 3.0 * steps / (count / 2);
                inner[p][q] = inner[q][p] = value(innerDrive, position, parameters.variation(), random);
                outer[p][q] = outer[q][p] = value(outerDrive, position, parameters.variation(), random);
            }
        }
        // Hand-set pairs replace whatever was generated.
        new TreeMap<>(parameters.overrides()).forEach((key, value) -> {
            String[] parts = key.split("_");
            int p = Integer.parseInt(parts[1]), q = Integer.parseInt(parts[2]);
            if (p < count && q < count) {
                double[][] band = parts[0].equals("inner") ? inner : outer;
                band[p][q] = band[q][p] = value;
            }
        });
    }

    public double coefficient(int first, int second, boolean innerBand) {
        return innerBand ? inner[first][second] : outer[first][second];
    }

    private static double value(double[] drive, double position, double variation, SplittableRandom random) {
        int i = Math.min((int) position, 2);
        double t = position - i;
        double base = (1 - t) * drive[i] + t * drive[i + 1];
        return (1 - variation) * base + variation * random.nextDouble(-1, 1);
    }
}
