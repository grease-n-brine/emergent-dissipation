package greasenbrine.dissipative.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class ExperimentConfig {
    private final Properties properties;

    public ExperimentConfig() {
        properties = new Properties();

        Path configPath = findConfigPath();

        if (configPath != null) {
            load(configPath);
        }

        applyDefaults();
    }

    private void load(Path configPath) {
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load experiment configuration: " + configPath,
                    exception);
        }

        normalizeSectionedKeys(configPath);
    }

    private void normalizeSectionedKeys(Path configPath) {
        try {
            for (String line : Files.readAllLines(configPath)) {
                String trimmed = line.trim();

                if (trimmed.isEmpty()
                        || trimmed.startsWith("#")
                        || trimmed.startsWith(";")
                        || trimmed.startsWith("[")) {
                    continue;
                }

                int separator = trimmed.indexOf('=');
                if (separator > 0) {
                    String key = trimmed.substring(0, separator).trim();
                    String value = trimmed.substring(separator + 1).trim();
                    properties.setProperty(key, value);
                }
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not parse experiment configuration: " + configPath,
                    exception);
        }
    }

    private void applyDefaults() {
        properties.putIfAbsent("name", "V1-Node");
        properties.putIfAbsent("node_count", "50");
        properties.putIfAbsent("random_seed", "7302026");
        properties.putIfAbsent("width", "900");
        properties.putIfAbsent("height", "560");
        properties.putIfAbsent("initial_energy", "100");
        properties.putIfAbsent("soft_energy_limit", "100");
        properties.putIfAbsent("minimum_stability", "0.20");
        properties.putIfAbsent("maximum_stability", "0.95");
        properties.putIfAbsent("base_leakage_rate", "0.12");
        properties.putIfAbsent("instability_leakage_gain", "0.35");
        properties.putIfAbsent("baseline_jitter_speed", "1.2");
        properties.putIfAbsent("jitter_speed_gain", "4.0");
        properties.putIfAbsent("maximum_jitter_speed", "8.0");
        properties.putIfAbsent("maximum_turn_angle", "1.0471975511965976");
        properties.putIfAbsent("transfer_radius", "24.0");
        properties.putIfAbsent("transfer_amount", "2.0");
        properties.putIfAbsent("donor_floor", "20.0");
        properties.putIfAbsent("reactivation_threshold", "10.0");
        properties.putIfAbsent("maximum_samples", "300");
        properties.putIfAbsent("bond_radius", "24.0");
        properties.putIfAbsent("bond_threshold", "0.80");
        properties.putIfAbsent("minimum_participation_energy", "20.0");
        properties.putIfAbsent("cluster_direction_gain", "0.75");
        properties.putIfAbsent("cluster_stability_gain", "0.25");
        properties.putIfAbsent("cluster_leakage_retention", "0.65");
        properties.putIfAbsent("stability_conversion_cost", "25.0");
        properties.putIfAbsent("cluster_radius", "48.0");
    }

    public String getName() {
        return properties.getProperty("name");
    }

    public int getNodeCount() {
        return getInt("node_count", 50, 1);
    }

    public long getRandomSeed() {
        return getLong("random_seed", 7302026L);
    }

    public int getWidth() {
        return getInt("width", 900, 1);
    }

    public int getHeight() {
        return getInt("height", 560, 1);
    }

    public double getInitialEnergy() {
        return getDouble("initial_energy", 100.0, 0.0);
    }

    public double getSoftEnergyLimit() {
        return getDouble("soft_energy_limit", 100.0, 0.0);
    }

    public double getMinimumStability() {
        return getBoundedDouble("minimum_stability", 0.20);
    }

    public double getMaximumStability() {
        return getBoundedDouble("maximum_stability", 0.95);
    }

    public double getBaseLeakageRate() {
        return getDouble("base_leakage_rate", 0.12, 0.0);
    }

    public double getInstabilityLeakageGain() {
        return getDouble("instability_leakage_gain", 0.35, 0.0);
    }

    public double getBaselineJitterSpeed() {
        return getDouble("baseline_jitter_speed", 1.2, 0.0);
    }

    public double getJitterSpeedGain() {
        return getDouble("jitter_speed_gain", 4.0, 0.0);
    }

    public double getMaximumJitterSpeed() {
        return getDouble("maximum_jitter_speed", 8.0, 0.0);
    }

    public double getMaximumTurnAngle() {
        return getDouble("maximum_turn_angle",
                         1.0471975511965976,
                         0.0);
    }

    public double getTransferRadius() {
        return getDouble("transfer_radius", 24.0, 0.0);
    }

    public double getTransferAmount() {
        return getDouble("transfer_amount", 2.0, 0.0);
    }

    public double getDonorFloor() {
        return getDouble("donor_floor", 20.0, 0.0);
    }

    public double getReactivationThreshold() {
        return getDouble("reactivation_threshold", 10.0, 0.0);
    }

    public int getMaximumHistorySamples() {
        return getInt("maximum_samples", 300, 2);
    }

    public double getBondRadius() {
        return getDouble("bond_radius", 24.0, 0.0);
    }

    public double getBondThreshold() {
        return getDouble("bond_threshold", 0.80, 0.0);
    }

    public double getMinimumParticipationEnergy() {
        return getDouble("minimum_participation_energy", 20.0, 0.0);
    }

    public double getClusterDirectionGain() {
        return getDouble("cluster_direction_gain", 0.75, 0.0);
    }

    public double getClusterStabilityGain() {
        return getDouble("cluster_stability_gain", 0.25, 0.0);
    }

    public double getClusterLeakageRetention() {
        return getDouble("cluster_leakage_retention", 0.65, 0.0);
    }

    public double getStabilityConversionCost() {
        return getDouble("stability_conversion_cost", 25.0, 0.0);
    }

    public double getClusterRadius() {
        return getDouble("cluster_radius", 48.0, 0.0);
    }

    private int getInt(String key, int fallback, int minimum) {
        int value;

        try {
            value = Integer.parseInt(properties.getProperty(key));
        } catch (NumberFormatException exception) {
            value = fallback;
        }

        return Math.max(minimum, value);
    }

    private long getLong(String key, long fallback) {
        try {
            return Long.parseLong(properties.getProperty(key));
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    private double getDouble(String key, double fallback, double minimum) {
        double value;

        try {
            value = Double.parseDouble(properties.getProperty(key));
        } catch (NumberFormatException exception) {
            value = fallback;
        }

        return Math.max(minimum, value);
    }

    private double getBoundedDouble(String key, double fallback) {
        double value = getDouble(key, fallback, 0.0);
        return Math.max(0.0, Math.min(1.0, value));
    }

    private Path findConfigPath() {
        Path[] candidates = {
            Paths.get("dissipative", "config", "V1-Node.ini"),
            Paths.get("config", "V1-Node.ini")
        };

        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                return candidate;
            }
        }

        String userDir = System.getProperty("user.dir");
        Path configPath = Paths.get(userDir, "V1-Node.ini");

        if (Files.isRegularFile(configPath)) {
            return configPath;
        }

        return null;
    }
}
