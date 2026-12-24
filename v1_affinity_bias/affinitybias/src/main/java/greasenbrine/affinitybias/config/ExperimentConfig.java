package greasenbrine.affinitybias.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public record ExperimentConfig(String name, int nodeCount, long seed, int width, int height,
                               double coreRadius, double interactionRadius, double coreStrength,
                               double interactionStrength, double velocityRetention, double jitter) {
    public ExperimentConfig {
        if (nodeCount < 1 || width < 1 || height < 1) {
            throw new IllegalArgumentException("node_count, width, and height must be positive");
        }
        if (!(coreRadius > 0 && interactionRadius > coreRadius && Double.isFinite(interactionRadius))) {
            throw new IllegalArgumentException("Expected 0 < core_radius < interaction_radius < infinity");
        }
        if (!(velocityRetention >= 0 && velocityRetention < 1)) {
            throw new IllegalArgumentException("velocity_retention must be in [0, 1)");
        }
        for (double value : new double[]{coreStrength, interactionStrength, jitter}) {
            if (!Double.isFinite(value) || value < 0) {
                throw new IllegalArgumentException("Interaction strengths and jitter must be finite and nonnegative");
            }
        }
    }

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
        return new ExperimentConfig(p.getProperty("name"), Integer.parseInt(p.getProperty("node_count")),
                Long.parseLong(p.getProperty("random_seed")), Integer.parseInt(p.getProperty("width")),
                Integer.parseInt(p.getProperty("height")), Double.parseDouble(p.getProperty("core_radius")),
                Double.parseDouble(p.getProperty("interaction_radius")), Double.parseDouble(p.getProperty("core_strength")),
                Double.parseDouble(p.getProperty("interaction_strength")), Double.parseDouble(p.getProperty("velocity_retention")),
                Double.parseDouble(p.getProperty("jitter")));
    }
}