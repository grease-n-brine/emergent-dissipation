package greasenbrine.life.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import greasenbrine.life.simulation.world.LifeWorld2D;

public class GridPanel extends JPanel {
    private static final Color DEAD_COLOR = new Color(250, 250, 247);
    private static final Color ALIVE_COLOR = new Color(35, 55, 75);
    private static final Color GRID_COLOR = new Color(232, 232, 226);

    private final LifeWorld2D world;
    private final int cellSize;

    public GridPanel(LifeWorld2D world, int cellSize) {
        this.world = world;
        this.cellSize = cellSize;
        setBackground(DEAD_COLOR);
        setPreferredSize(new Dimension(world.getWidth() * cellSize, world.getHeight() * cellSize));

        MouseAdapter painter = new MouseAdapter() {
            private boolean paintAlive;

            @Override
            public void mousePressed(MouseEvent event) {
                int x = event.getX() / cellSize;
                int y = event.getY() / cellSize;
                if (world.contains(x, y)) {
                    paintAlive = !world.isAlive(x, y);
                    world.setAlive(x, y, paintAlive);
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                int x = event.getX() / cellSize;
                int y = event.getY() / cellSize;
                if (world.contains(x, y)) {
                    world.setAlive(x, y, paintAlive);
                    repaint();
                }
            }
        };
        addMouseListener(painter);
        addMouseMotionListener(painter);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();

        g.setColor(ALIVE_COLOR);
        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                if (world.isAlive(x, y)) {
                    g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
                }
            }
        }

        if (cellSize >= 5) {
            g.setColor(GRID_COLOR);
            int right = world.getWidth() * cellSize;
            int bottom = world.getHeight() * cellSize;
            for (int x = 0; x <= world.getWidth(); x++) {
                g.drawLine(x * cellSize, 0, x * cellSize, bottom);
            }
            for (int y = 0; y <= world.getHeight(); y++) {
                g.drawLine(0, y * cellSize, right, y * cellSize);
            }
        }

        g.dispose();
    }
}
