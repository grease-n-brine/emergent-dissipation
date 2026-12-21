package greasenbrine.life.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;

import greasenbrine.life.simulation.world.BoundaryPolicy2D;

public final class ExperimentConfig {
    private static final String FILE_NAME = "V3-Life.ini";

    private final Properties properties;

    public ExperimentConfig() {
        properties = new Properties();

        Path overridePath = Paths.get(System.getProperty("user.dir"), "config", FILE_NAME);
        if (Files.isRegularFile(overridePath)) {
            load(overridePath);
        } else {
            loadResource("/config/" + FILE_NAME);
        }

        applyDefaults();
    }

    private void loadResource(String resourceName) {
        try (InputStream input = ExperimentConfig.class.getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IllegalStateException(
                        "Could not find packaged experiment configuration: " + resourceName);
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load packaged experiment configuration: " + resourceName,
                    exception);
        }
    }

    private void load(Path configPath) {
        try (InputStream input = Files.newInputStream(configPath)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not load experiment configuration: " + configPath,
                    exception);
        }
    }

    private void applyDefaults() {
        properties.putIfAbsent("name", "V3-Life");
        properties.putIfAbsent("random_seed", "7302026");
        properties.putIfAbsent("width", "160");
        properties.putIfAbsent("height", "100");
        properties.putIfAbsent("boundary", "WRAP");
        properties.putIfAbsent("rule", "B3/S23");
        properties.putIfAbsent("pattern", "random");
        properties.putIfAbsent("density", "0.30");
        properties.putIfAbsent("cell_size", "6");
        properties.putIfAbsent("tick_millis", "60");
    }

    public String getName() {
        return properties.getProperty("name");
    }

    public long getRandomSeed() {
        try {
            return Long.parseLong(properties.getProperty("random_seed").trim());
        } catch (NumberFormatException exception) {
            return 7302026L;
        }
    }

    public int getWidth() {
        return getInt("width", 160, 1);
    }

    public int getHeight() {
        return getInt("height", 100, 1);
    }

    public BoundaryPolicy2D getBoundaryPolicy() {
        try {
            return BoundaryPolicy2D.valueOf(
                    properties.getProperty("boundary").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return BoundaryPolicy2D.WRAP;
        }
    }

    public String getRule() {
        return properties.getProperty("rule").trim();
    }

    public String getPattern() {
        return properties.getProperty("pattern").trim();
    }

    public double getDensity() {
        return Math.max(0.0, Math.min(1.0, getDouble("density", 0.30)));
    }

    public int getCellSize() {
        return getInt("cell_size", 6, 1);
    }

    public int getTickMillis() {
        return getInt("tick_millis", 60, 1);
    }

    private int getInt(String key, int fallback, int minimum) {
        int value;

        try {
            value = Integer.parseInt(properties.getProperty(key).trim());
        } catch (NumberFormatException exception) {
            value = fallback;
        }

        return Math.max(minimum, value);
    }

    private double getDouble(String key, double fallback) {
        try {
            return Double.parseDouble(properties.getProperty(key).trim());
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }
}
