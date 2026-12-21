package greasenbrine.elementary.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import greasenbrine.elementary.simulation.history.SpaceTimeHistory;

public class SpaceTimePanel extends JPanel {
    private static final Color DEAD_COLOR = new Color(250, 250, 247);
    private static final Color ALIVE_COLOR = new Color(35, 55, 75);

    private final SpaceTimeHistory history;
    private final int width;
    private final int cellSize;

    public SpaceTimePanel(SpaceTimeHistory history, int width, int cellSize) {
        this.history = history;
        this.width = width;
        this.cellSize = cellSize;
        setBackground(DEAD_COLOR);
        setPreferredSize(new Dimension(width * cellSize, history.capacity() * cellSize));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setColor(ALIVE_COLOR);

        for (int age = 0; age < history.size(); age++) {
            boolean[] row = history.get(age);
            for (int x = 0; x < width; x++) {
                if (row[x]) {
                    g.fillRect(x * cellSize, age * cellSize, cellSize, cellSize);
                }
            }
        }

        g.dispose();
    }
}
