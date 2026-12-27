package greasenbrine.affinitybias.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public record ExperimentConfig(String name, int nodeCount, long seed, int width, int height,
                               double coreRadius, double interactionRadius, double coreStrength,
                               double interactionStrength, double velocityRetention, double jitter,
                               AffinityParameters affinityParameters, int tickMillis) {
    public ExperimentConfig {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (nodeCount < 1 || width < 1 || height < 1 || tickMillis < 1) {
            throw new IllegalArgumentException("node_count, width, height, and tick_millis must be positive");
        }
        if (!(coreRadius > 0 && interactionRadius > coreRadius && Double.isFinite(interactionRadius))) {
            throw new IllegalArgumentException("Expected 0 < core_radius < interaction_radius < infinity");
        }
        if (!(velocityRetention >= 0 && velocityRetention < 1)) {
            throw new IllegalArgumentException("velocity_retention must be in [0, 1)");
        }
        if (affinityParameters == null) {
            throw new IllegalArgumentException("affinity parameters are required");
        }
        for (double value : new double[]{coreStrength, interactionStrength, jitter}) {
            if (!Double.isFinite(value) || value < 0) {
                throw new IllegalArgumentException("Interaction strengths and jitter must be finite and nonnegative");
            }
        }
    }

    /**
     * Reads the packaged INI, then lays config/V1-AffinityBias.ini from the working directory on top
     * if there is one.
     *
     * @return the checked configuration
     * @throws IllegalStateException if a file cannot be read
     * @throws IllegalArgumentException if a value is out of range
     */
    public static ExperimentConfig load() {
        String resource = "config/V1-AffinityBias.ini";
        Properties p = new Properties();
        try (InputStream defaults = ExperimentConfig.class.getResourceAsStream("/" + resource)) {
            if (defaults == null) throw new IllegalStateException("Missing " + resource);
            p.load(defaults);
            Path override = Path.of(System.getProperty("user.dir"), resource);
            if (Files.isRegularFile(override)) {
                try (InputStream input = Files.newInputStream(override)) { p.load(input); }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + resource, e);
        }
        // Hand-set pairs, e.g. inner_0_3=-0.5
        Map<String, Double> overrides = new HashMap<>();
        for (String key : p.stringPropertyNames()) {
            if (key.matches("(inner|outer)_\\d+_\\d+")) {
                overrides.put(key, Double.parseDouble(p.getProperty(key)));
            }
        }
        return new ExperimentConfig(p.getProperty("name"), Integer.parseInt(p.getProperty("node_count")),
                Long.parseLong(p.getProperty("random_seed")), Integer.parseInt(p.getProperty("width")),
                Integer.parseInt(p.getProperty("height")), Double.parseDouble(p.getProperty("core_radius")),
                Double.parseDouble(p.getProperty("interaction_radius")), Double.parseDouble(p.getProperty("core_strength")),
                Double.parseDouble(p.getProperty("interaction_strength")), Double.parseDouble(p.getProperty("velocity_retention")),
                Double.parseDouble(p.getProperty("jitter")), new AffinityParameters(
                    Double.parseDouble(p.getProperty("bias_scale", "0.45")),
                    Double.parseDouble(p.getProperty("inner_same", "0.90")),
                    Double.parseDouble(p.getProperty("inner_adjacent", "0.35")),
                    Double.parseDouble(p.getProperty("inner_two_steps", "-0.65")),
                    Double.parseDouble(p.getProperty("inner_opposite", "-0.80")),
                    Double.parseDouble(p.getProperty("outer_same", "-0.50")),
                    Double.parseDouble(p.getProperty("outer_adjacent", "0.20")),
                    Double.parseDouble(p.getProperty("outer_two_steps", "-0.35")),
                    Double.parseDouble(p.getProperty("outer_opposite", "0.75")),
                    Integer.parseInt(p.getProperty("type_count", "6")),
                    Double.parseDouble(p.getProperty("interaction_variation", "0")),
                    Long.parseLong(p.getProperty("interaction_seed", "5")), overrides),
                Integer.parseInt(p.getProperty("tick_millis", "5")));
    }
}