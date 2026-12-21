package greasenbrine.dissipative.motion;

public final class JitterSpeedCalculator {
    private JitterSpeedCalculator() {
    }

    public static double calculate(double agitation,
                                   double baselineJitterSpeed,
                                   double jitterSpeedGain,
                                   double maximumJitterSpeed) {
        assert agitation >= 0 && agitation <= 1
                : "Agitation must be between 0 and 1";
        assert baselineJitterSpeed >= 0
                : "Baseline jitter speed must be non-negative";
        assert jitterSpeedGain >= 0
                : "Jitter speed gain must be non-negative";
        assert maximumJitterSpeed >= 0
                : "Maximum jitter speed must be non-negative";

        double jitterSpeed = baselineJitterSpeed
                           + jitterSpeedGain * agitation;

        if (maximumJitterSpeed > 0) {
            return Math.min(maximumJitterSpeed, jitterSpeed);
        }

        return jitterSpeed;
    }
}
