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
            g.setColor(colorOf(kinds.get(agent.getId())));
            int x = agent.getPosition().getGridX() * cellSize;
            int y = agent.getPosition().getGridY() * cellSize;
            g.fillOval(x, y, cellSize, cellSize);
        }

        g.dispose();
    }

    private static Color colorOf(AgentKind kind) {
        if (kind == null) {
            return Color.BLACK;
        }
        return switch (kind) {
            case LANGTON, TURMITE -> new Color(35, 55, 75);
            case MIRRORED_LANGTON -> new Color(150, 60, 140);
            case BUILDER -> new Color(30, 110, 200);
            case ERASER -> new Color(200, 60, 40);
        };
    }
}
