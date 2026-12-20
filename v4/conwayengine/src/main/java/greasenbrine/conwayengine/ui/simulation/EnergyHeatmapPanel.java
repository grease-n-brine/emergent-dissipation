package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Objects;

import javax.swing.JPanel;

import greasenbrine.conwayengine.structures.Environment;

/** Renders visible substrate energy as normalized grayscale. */
public class EnergyHeatmapPanel extends JPanel {
    private final Environment environment;
    private final int cellSize;

    /**
     * Creates a heatmap for the environment's visible viewport.
     *
     * @param environment source of substrate energy
     * @param cellSize width and height of each rendered cell in pixels
     * @throws IllegalArgumentException if {@code cellSize} is not positive
     */
    public EnergyHeatmapPanel(Environment environment, int cellSize) {
        this.environment = Objects.requireNonNull(environment, "environment");

        if (cellSize <= 0) {
            throw new IllegalArgumentException("cellSize must be positive");
        }
        this.cellSize = cellSize;
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(environment.getWidth() * cellSize,
                environment.getHeight() * cellSize));
    }

    /**
    * Paints zero energy white and the visible maximum black, with grayscale values between them.
     *
     * @param graphics drawing context supplied by Swing
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D drawing = (Graphics2D) graphics.create();
        double maximumEnergy = findMaximumEnergy();

        try {
            for (int row = 0; row < environment.getHeight(); row++) {
                for (int column = 0; column < environment.getWidth(); column++) {
                    double energy = environment.getSubstrateEnergy(row, column);
                    double normalized = normalize(energy, maximumEnergy);
                    int shade = (int) Math.round(255 * (1.0 - normalized));
                    drawing.setColor(new Color(shade, shade, shade));
                    drawing.fillRect(column * cellSize, row * cellSize, cellSize, cellSize);
                }
            }
        } finally {
            drawing.dispose();
        }
    }

    /** Finds the largest substrate energy in the visible viewport. */
    private double findMaximumEnergy() {
        double maximumEnergy = 0.0;
        for (int row = 0; row < environment.getHeight(); row++) {
            for (int column = 0; column < environment.getWidth(); column++) {
                maximumEnergy = Math.max(maximumEnergy, environment.getSubstrateEnergy(row, column));
            }
        }
        return maximumEnergy;
    }

    /**
     * Scales energy to the interval from zero to one.
     *
     * @param energy substrate energy at one visible cell
     * @param maximumEnergy largest visible energy value
     * @return the relative energy, or zero when all visible energy is zero
     */
    private double normalize(double energy, double maximumEnergy) {
        return maximumEnergy == 0.0 ? 0.0 : Math.min(1.0, energy / maximumEnergy);
    }
}