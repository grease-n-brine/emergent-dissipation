package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;

final class EnergyGradient {
    static final Color LOW = new Color(255, 248, 225); // cream
    static final Color HIGH = new Color(230, 81, 0); // amber

    private EnergyGradient() {
    }

    static Color colorAt(double value) {
        double normalized = Math.max(0.0, Math.min(1.0, value));
        return new Color(
                interpolate(LOW.getRed(), HIGH.getRed(), normalized),
                interpolate(LOW.getGreen(), HIGH.getGreen(), normalized),
                interpolate(LOW.getBlue(), HIGH.getBlue(), normalized));
    }

    private static int interpolate(int start, int end, double amount) {
        return (int) Math.round(start + (end - start) * amount);
    }
}