package greasenbrine.elementary.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;

import greasenbrine.elementary.simulation.world.BoundaryPolicy1D;

public final class ExperimentConfig {
    private static final String FILE_NAME = "V3-Elementary.ini";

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
        properties.putIfAbsent("name", "V3-Elementary");
        properties.putIfAbsent("random_seed", "7302026");
        properties.putIfAbsent("width", "401");
        properties.putIfAbsent("generations", "300");
        properties.putIfAbsent("boundary", "WRAP");
        properties.putIfAbsent("rule", "110");
        properties.putIfAbsent("start", "right");
        properties.putIfAbsent("density", "0.50");
        properties.putIfAbsent("cell_size", "2");
        properties.putIfAbsent("tick_millis", "30");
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
        return getInt("width", 401, 1);
    }

    public int getGenerations() {
        return getInt("generations", 300, 1);
    }

    public BoundaryPolicy1D getBoundaryPolicy() {
        try {
            return BoundaryPolicy1D.valueOf(
                    properties.getProperty("boundary").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return BoundaryPolicy1D.WRAP;
        }
    }

    public int getRule() {
        return Math.max(0, Math.min(255, getInt("rule", 110, 0)));
    }

    public String getStart() {
        return properties.getProperty("start").trim().toLowerCase(Locale.ROOT);
    }

    public double getDensity() {
        try {
            double density = Double.parseDouble(properties.getProperty("density").trim());
            return Math.max(0.0, Math.min(1.0, density));
        } catch (NumberFormatException exception) {
            return 0.50;
        }
    }

    public int getCellSize() {
        return getInt("cell_size", 2, 1);
    }

    public int getTickMillis() {
        return getInt("tick_millis", 30, 1);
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
}
