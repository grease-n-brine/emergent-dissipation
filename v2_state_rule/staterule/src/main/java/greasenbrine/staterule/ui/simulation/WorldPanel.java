package greasenbrine.staterule.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;

import javax.swing.JPanel;

import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class WorldPanel extends JPanel {
    private static final Color DISABLED_COLOR = new Color(250, 250, 247);
    private static final Color ACTIVATED_COLOR = new Color(80, 170, 95);
    private static final Color AGENT_COLOR = new Color(35, 55, 75);
    private static final Color DIRECTION_COLOR = new Color(245, 245, 235);
    private final DiscreteWorld2D world;
    private final int cellSize;

    public WorldPanel(DiscreteWorld2D world, int cellSize) {
        this.world = Objects.requireNonNull(world, "world");

        if (cellSize <= 0) {
            throw new IllegalArgumentException("Cell size must be positive.");
        }
        this.cellSize = cellSize;
        setBackground(DISABLED_COLOR);
        setPreferredSize(new Dimension(
                world.getWidth() * cellSize,
                world.getHeight() * cellSize));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();

        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                Cell2D cell = world.cellAt(x, y);
                
                if (cell.isActivated()) {
                    g.setColor(ACTIVATED_COLOR);
                } else {
                    continue;
                }
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (Agent agent : world.getAgents()) {
            drawAgent(g, agent);
        }

        g.dispose();
    }

    private void drawAgent(Graphics2D graphics, Agent agent) {
        GridPosition2D position = agent.getPosition();
        int centerX = position.getGridX() * cellSize + cellSize / 2;
        int centerY = position.getGridY() * cellSize + cellSize / 2;
        int diameter = Math.max(2, cellSize - 1);
        int radius = Math.max(1, cellSize / 3);

        graphics.setColor(AGENT_COLOR);
        graphics.fillOval(centerX - diameter / 2, centerY - diameter / 2, diameter, diameter);
        graphics.setColor(DIRECTION_COLOR);
        graphics.drawLine(
                centerX,
                centerY,
                centerX + agent.getDirection().deltaX() * radius,
                centerY + agent.getDirection().deltaY() * radius);
    }
}
