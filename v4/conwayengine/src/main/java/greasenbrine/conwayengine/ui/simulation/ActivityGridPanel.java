package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.util.Objects;

import javax.swing.JPanel;

import greasenbrine.conwayengine.structures.Environment;

/** Renders active cells as black squares on a white background. */
public class ActivityGridPanel extends JPanel {
    private final Environment environment;
    private final int cellSize;

    /**
     * Creates an activity view for the environment's visible viewport.
     *
     * @param environment source of cell activity
     * @param cellSize width and height of each rendered cell in pixels
     * @throws IllegalArgumentException if {@code cellSize} is not positive
     */
    public ActivityGridPanel(Environment environment, int cellSize) {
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
     * Paints every active cell in the visible viewport.
     *
     * @param graphics drawing context supplied by Swing
     */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.setColor(Color.BLACK);

        for (int row = 0; row < environment.getHeight(); row++) {
            for (int column = 0; column < environment.getWidth(); column++) {
                if (environment.isAlive(row, column)) {
                    graphics.fillRect(column * cellSize, row * cellSize, cellSize, cellSize);
                }
            }
        }
    }
}