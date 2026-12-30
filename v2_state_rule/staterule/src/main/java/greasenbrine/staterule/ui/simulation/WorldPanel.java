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
    private static final Color AGENT_COLOR = Color.BLACK;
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

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        for (Agent agent : world.getAgents()) {
            drawAgent(g, agent);
        }

        g.dispose();
    }

    private void drawAgent(Graphics2D graphics, Agent agent) {
        GridPosition2D position = agent.getPosition();
        int centerX = position.getGridX() * cellSize + cellSize / 2;
        int centerY = position.getGridY() * cellSize + cellSize / 2;

        int directionX = agent.getDirection().deltaX();
        int directionY = agent.getDirection().deltaY();
        int size = cellSize;

        int tipX = centerX + directionX * size / 2;
        int tipY = centerY + directionY * size / 2;

        int perpendicularX = -directionY;
        int perpendicularY = directionX;
        int rearX = centerX - directionX * size / 2;
        int rearY = centerY - directionY * size / 2;

        int[] xPoints = {
                tipX,
                rearX + perpendicularX * size / 2,
                rearX - perpendicularX * size / 2
        };
        int[] yPoints = {
                tipY,
                rearY + perpendicularY * size / 2,
                rearY - perpendicularY * size / 2
        };

        graphics.setColor(AGENT_COLOR);
        graphics.fillPolygon(xPoints, yPoints, 3);
    }
}
