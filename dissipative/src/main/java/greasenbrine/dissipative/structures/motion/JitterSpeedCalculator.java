package greasenbrine.dissipative.structures.motion;

public final class JitterSpeedCalculator {
    private JitterSpeedCalculator() {
    }

    public static double calculateRelativeLeakage(double leakagePerTick,
                                                  double softEnergyLimit) {
        assert leakagePerTick >= 0 : "Leakage per tick must be non-negative";
        assert softEnergyLimit > 0 : "Soft energy limit must be positive";

        return leakagePerTick / softEnergyLimit;
    }

    public static double calculate(double leakagePerTick,
                                   double softEnergyLimit,
                                   double baselineJitterSpeed,
                                   double jitterSpeedGain,
                                   double maximumJitterSpeed) {
        assert baselineJitterSpeed >= 0 : "Baseline jitter speed must be non-negative";
        assert jitterSpeedGain >= 0 : "Jitter speed gain must be non-negative";
        assert maximumJitterSpeed >= 0 : "Maximum jitter speed must be non-negative";

        double relativeLeakage = calculateRelativeLeakage(leakagePerTick,
                                                          softEnergyLimit);
        double jitterSpeed = baselineJitterSpeed
                           + jitterSpeedGain * relativeLeakage;

        if (maximumJitterSpeed > 0) {
            return Math.min(maximumJitterSpeed, jitterSpeed);
        }

        return jitterSpeed;
    }
}
