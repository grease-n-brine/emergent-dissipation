package greasenbrine.dissipative.math;

import java.util.SplittableRandom;

public final class UniformRandom {
    private final SplittableRandom random;

    public UniformRandom(long seed) {
        this.random = new SplittableRandom(seed);
    }

    public double nextDouble(double minimum, double maximum) {
        assert minimum <= maximum : "Minimum must not exceed maximum";

        if (minimum == maximum) {
            return minimum;
        }

        return minimum + random.nextDouble() * (maximum - minimum);
    }

    public long nextLong() {
        return random.nextLong();
    }

    public UniformRandom split() {
        return new UniformRandom(random.nextLong());
    }
}
