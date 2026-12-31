package greasenbrine.affinitybias.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public record ExperimentConfig(String name, int nodeCount, long seed, int width, int height,
                               double coreRadius, double interactionRadius, double coreStrength,
                               double interactionStrength, double velocityRetention, double jitter,
                               AffinityParameters affinityParameters, int tickMillis) {
    public ExperimentConfig {
        if (nodeCount < 1 || width < 1 || height < 1 || tickMillis < 1) {
            throw new IllegalArgumentException("node_count, width, height, and tick_millis must be positive");
        }
        if (!(coreRadius > 0 && interactionRadius > coreRadius && Double.isFinite(interactionRadius))) {
            throw new IllegalArgumentException("Expected 0 < core_radius < interaction_radius < infinity");
        }
        if (!(velocityRetention >= 0 && velocityRetention < 1)) {
            throw new IllegalArgumentException("velocity_retention must be in [0, 1)");
        }
        double[] strengths = {coreStrength, interactionStrength, jitter};

        for (double strength : strengths) {
            if (!Double.isFinite(strength) || strength < 0) {
                throw new IllegalArgumentException(
                        "Interaction strengths and jitter must be finite and nonnegative");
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
            if (defaults == null) {
                throw new IllegalStateException("Missing " + resource);
            }
            p.load(defaults);
            Path override = Path.of(System.getProperty("user.dir"), resource);
            
            if (Files.isRegularFile(override)) {
                try (InputStream input = Files.newInputStream(override)) {
                    p.load(input);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load " + resource, e);
        }
        String name = p.getProperty("name");
        int nodeCount = Integer.parseInt(p.getProperty("node_count"));
        long seed = Long.parseLong(p.getProperty("random_seed"));
        int width = Integer.parseInt(p.getProperty("width"));
        int height = Integer.parseInt(p.getProperty("height"));
        double coreRadius = Double.parseDouble(p.getProperty("core_radius"));
        double interactionRadius = Double.parseDouble(p.getProperty("interaction_radius"));
        double coreStrength = Double.parseDouble(p.getProperty("core_strength"));
        double interactionStrength = Double.parseDouble(p.getProperty("interaction_strength"));
        double velocityRetention = Double.parseDouble(p.getProperty("velocity_retention"));
        double jitter = Double.parseDouble(p.getProperty("jitter"));
        AffinityParameters affinityParameters = affinityParameters(p);
        int tickMillis = Integer.parseInt(p.getProperty("tick_millis", "5"));

        return new ExperimentConfig(
                name,
                nodeCount,
                seed,
                width,
                height,
                coreRadius,
                interactionRadius,
                coreStrength,
                interactionStrength,
                velocityRetention,
                jitter,
                affinityParameters,
                tickMillis);
    }

    private static AffinityParameters affinityParameters(Properties properties) {
        int familyCount = Integer.parseInt(properties.getProperty("family_count"));
        List<InteractionFamily> families = new ArrayList<>();

        for (int family = 0; family < familyCount; family++) {
            String prefix = "family." + family + ".";
            int color = Integer.decode(properties.getProperty(prefix + "color"));
            List<Double> inner = parseVector(properties.getProperty(prefix + "inner"));
            List<Double> outer = parseVector(properties.getProperty(prefix + "outer"));
            families.add(new InteractionFamily(color, inner, outer));
        }
        return new AffinityParameters(
                Double.parseDouble(properties.getProperty("bias_scale", "0.45")),
                families);
    }

    private static List<Double> parseVector(String value) {
        String[] entries = value.split(",", -1);
        List<Double> vector = new ArrayList<>(entries.length);

        for (String entry : entries) {
            vector.add(Double.valueOf(entry.trim()));
        }
        return vector;
    }
}