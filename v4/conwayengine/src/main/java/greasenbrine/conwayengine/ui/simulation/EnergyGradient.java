package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;

/** Maps normalized energy values to the heatmap's cream-to-amber palette. */
final class EnergyGradient {
    static final Color LOW = new Color(255, 248, 225); // cream
    static final Color HIGH = new Color(230, 81, 0); // amber

    /** Prevents instances of this static utility class. */
    private EnergyGradient() {
    }

    /**
     * Interpolates a color for a normalized value.
     *
     * @param value normalized energy, clamped to the interval from zero to one
     * @return the corresponding palette color
     */
    static Color colorAt(double value) {
        double normalized = Math.max(0.0, Math.min(1.0, value));
        return new Color(
                interpolate(LOW.getRed(), HIGH.getRed(), normalized),
                interpolate(LOW.getGreen(), HIGH.getGreen(), normalized),
                interpolate(LOW.getBlue(), HIGH.getBlue(), normalized));
    }

    /**
     * Linearly interpolates and rounds one RGB channel.
     *
     * @param start starting channel value
     * @param end ending channel value
     * @param amount interpolation fraction from zero to one
     * @return the interpolated channel value
     */
    private static int interpolate(int start, int end, double amount) {
        return (int) Math.round(start + (end - start) * amount);
    }
}