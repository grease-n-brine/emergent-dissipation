package greasenbrine.staterule.ui.simulation;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class GridPanel extends JPanel {
    private static final int VIEWPORT_SIZE = 21;
    private static final Color DISABLED_COLOR = new Color(220, 85, 78);
    private static final Color ACTIVATED_COLOR = new Color(80, 170, 95);
    private static final Color GRID_COLOR = new Color(90, 90, 90);
    private static final Color AGENT_COLOR = new Color(35, 55, 75);
    private static final Color AGENT_ARROW_COLOR = new Color(245, 245, 235);

    private final DiscreteWorld2D grid;
    private final Agent agent;

    public GridPanel(DiscreteWorld2D grid, Agent agent) {
        this.grid = grid;
        this.agent = agent;
        setBackground(new Color(250, 250, 247));
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int firstColumn = getViewportStart(
                agent.getPosition().getGridX(),
                grid.getColumnCount());
        int firstRow = getViewportStart(
                agent.getPosition().getGridY(),
                grid.getRowCount());

        double cellWidth = getWidth() / (double) VIEWPORT_SIZE;
        double cellHeight = getHeight() / (double) VIEWPORT_SIZE;

        for (int viewRow = 0; viewRow < VIEWPORT_SIZE; viewRow++) {
            int row = firstRow + viewRow;
            if (row >= grid.getRowCount()) {
                break;
            }

            for (int viewColumn = 0; viewColumn < VIEWPORT_SIZE; viewColumn++) {
                int column = firstColumn + viewColumn;
                if (column >= grid.getColumnCount()) {
                    break;
                }

                Cell2D cell = grid.cellAt(column, row);
                int x = (int) Math.round(viewColumn * cellWidth);
                int y = (int) Math.round(viewRow * cellHeight);
                int right = (int) Math.round((viewColumn + 1) * cellWidth);
                int bottom = (int) Math.round((viewRow + 1) * cellHeight);

                g.setColor(cell.isActivated()
                        ? ACTIVATED_COLOR
                        : DISABLED_COLOR);
                g.fillRect(x, y, right - x, bottom - y);

                g.setColor(GRID_COLOR);
                g.setStroke(new BasicStroke(1));
                g.drawRect(x, y, right - x - 1, bottom - y - 1);
            }
        }

        drawAgent(g, firstColumn, firstRow, cellWidth, cellHeight);
        g.dispose();
    }

    private int getViewportStart(int agentCoordinate, int worldExtent) {
        int start = agentCoordinate - VIEWPORT_SIZE / 2;
        return Math.max(0, Math.min(start, worldExtent - VIEWPORT_SIZE));
    }

    private void drawAgent(
            Graphics2D g,
            int firstColumn,
            int firstRow,
            double cellWidth,
            double cellHeight) {
        GridPosition2D position = agent.getPosition();
        double centerX = (position.getGridX() - firstColumn + 0.5) * cellWidth;
        double centerY = (position.getGridY() - firstRow + 0.5) * cellHeight;

        double diameter = Math.min(cellWidth, cellHeight) * 0.58;
        int size = (int) Math.round(diameter);
        int x = (int) Math.round(centerX - diameter / 2.0);
        int y = (int) Math.round(centerY - diameter / 2.0);

        g.setColor(AGENT_COLOR);
        g.fillOval(x, y, size, size);

        Polygon arrow = createArrow(
                centerX,
                centerY,
                diameter,
                agent.getDirection());
        g.setColor(AGENT_ARROW_COLOR);
        g.fillPolygon(arrow);
    }

    private Polygon createArrow(
            double centerX,
            double centerY,
            double diameter,
            MovementDirection2D direction) {
        int cx = (int) Math.round(centerX);
        int cy = (int) Math.round(centerY);
        int length = (int) Math.round(diameter * 0.46);

        return switch (direction) {
            case NORTH -> new Polygon(
                    new int[]{cx, cx - length / 2, cx + length / 2},
                    new int[]{cy - length, cy + length / 3, cy + length / 3},
                    3);
            case EAST -> new Polygon(
                    new int[]{cx + length, cx - length / 3, cx - length / 3},
                    new int[]{cy, cy - length / 2, cy + length / 2},
                    3);
            case SOUTH -> new Polygon(
                    new int[]{cx, cx - length / 2, cx + length / 2},
                    new int[]{cy + length, cy - length / 3, cy - length / 3},
                    3);
            case WEST -> new Polygon(
                    new int[]{cx - length, cx + length / 3, cx + length / 3},
                    new int[]{cy, cy - length / 2, cy + length / 2},
                    3);
        };
    }
}
