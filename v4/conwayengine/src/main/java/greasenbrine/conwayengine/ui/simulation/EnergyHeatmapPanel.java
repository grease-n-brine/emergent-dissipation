package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Objects;

import javax.swing.JPanel;

import greasenbrine.conwayengine.structures.Environment;

public class EnergyHeatmapPanel extends JPanel {
    private final Environment environment;
    private final int cellSize;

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

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D drawing = (Graphics2D) graphics.create();
        double maximumEnergy = findMaximumEnergy();

        try {
            for (int row = 0; row < environment.getHeight(); row++) {
                for (int column = 0; column < environment.getWidth(); column++) {
                    double energy = environment.getSubstrateEnergy(row, column);
                    drawing.setColor(EnergyGradient.colorAt(normalize(energy, maximumEnergy)));
                    drawing.fillRect(column * cellSize, row * cellSize, cellSize, cellSize);
                }
            }
        } finally {
            drawing.dispose();
        }
    }

    private double findMaximumEnergy() {
        double maximumEnergy = 0.0;
        for (int row = 0; row < environment.getHeight(); row++) {
            for (int column = 0; column < environment.getWidth(); column++) {
                maximumEnergy = Math.max(maximumEnergy, environment.getSubstrateEnergy(row, column));
            }
        }
        return maximumEnergy;
    }

    private double normalize(double energy, double maximumEnergy) {
        return maximumEnergy == 0.0 ? 0.0 : Math.min(1.0, energy / maximumEnergy);
    }
}