package greasenbrine.staterule.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Properties;

import greasenbrine.staterule.motion.BoundaryPolicy2D;

public final class ExperimentConfig {
    private static final String FILE_NAME = "V2-StateRule.ini";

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
        properties.putIfAbsent("name", "V2-StateRule");
        properties.putIfAbsent("random_seed", "7302026");
        properties.putIfAbsent("width", "101");
        properties.putIfAbsent("height", "101");
        properties.putIfAbsent("boundary", "CLAMP");
        properties.putIfAbsent("agent_count", "1");
        properties.putIfAbsent("cell_size", "6");
        properties.putIfAbsent("tick_millis", "30");
        properties.putIfAbsent("steps_per_tick", "10");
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
        return getInt("width", 101, 2);
    }

    public int getHeight() {
        return getInt("height", 101, 2);
    }

    public BoundaryPolicy2D getBoundaryPolicy() {
        try {
            return BoundaryPolicy2D.valueOf(
                    properties.getProperty("boundary").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return BoundaryPolicy2D.CLAMP;
        }
    }

    public int getAgentCount() {
        return getInt("agent_count", 1, 1);
    }

    public int getCellSize() {
        return getInt("cell_size", 6, 1);
    }

    public int getTickMillis() {
        return getInt("tick_millis", 30, 1);
    }

    public int getStepsPerTick() {
        return getInt("steps_per_tick", 10, 1);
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
