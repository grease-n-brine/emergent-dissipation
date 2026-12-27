package greasenbrine.affinitybias.rule;

import java.util.Objects;
import java.util.SplittableRandom;

import greasenbrine.affinitybias.config.AffinityParameters;

public final class InteractionMatrix {
    private final double[][] inner;
    private final double[][] outer;

    public InteractionMatrix(AffinityParameters parameters) {
        Objects.requireNonNull(parameters, "parameters");
        int count = parameters.typeCount();
        double variation = parameters.variation();
        double[] innerDrive = {parameters.innerSame(), parameters.innerAdjacent(),
                parameters.innerTwoSteps(), parameters.innerOpposite()};
        double[] outerDrive = {parameters.outerSame(), parameters.outerAdjacent(),
                parameters.outerTwoSteps(), parameters.outerOpposite()};
        SplittableRandom random = new SplittableRandom(parameters.interactionSeed());
        inner = new double[count][count];
        outer = new double[count][count];
        for (int p = 0; p < count; p++) {
            for (int q = p; q < count; q++) {
                int ringDistance = Math.min(q - p, count - (q - p));
                // Position among the four drive values, from 0 (same type) to 3 (farthest on the ring).
                double position = count == 1 ? 0 : 3.0 * ringDistance / (count / 2);
                inner[p][q] = inner[q][p] = blend(interpolate(innerDrive, position), random, variation);
                outer[p][q] = outer[q][p] = blend(interpolate(outerDrive, position), random, variation);
            }
        }
    }

    public double coefficient(int first, int second, boolean innerBand) {
        return innerBand ? inner[first][second] : outer[first][second];
    }

    private static double interpolate(double[] drive, double position) {
        int lower = Math.min((int) position, drive.length - 2);
        double fraction = position - lower;
        return (1 - fraction) * drive[lower] + fraction * drive[lower + 1];
    }

    private static double blend(double drive, SplittableRandom random, double variation) {
        return (1 - variation) * drive + variation * random.nextDouble(-1, 1);
    }
}
