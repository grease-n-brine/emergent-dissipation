package greasenbrine.dissipative.ui;

import greasenbrine.dissipative.simulation.TwoNodeSimulation;
import greasenbrine.dissipative.structures.entity.Node;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

public class SimulationCanvas extends JPanel {
    private static final Color INK = new Color(32, 36, 42);
    private static final Color MUTED = new Color(105, 112, 120);
    private static final Color GRID = new Color(220, 222, 218);
    private static final Color FIRST_NODE = new Color(40, 99, 165);
    private static final Color SECOND_NODE = new Color(183, 100, 48);

    private final TwoNodeSimulation simulation;

    public SimulationCanvas(TwoNodeSimulation simulation) {
        this.simulation = simulation;
        setBackground(new Color(250, 250, 247));
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int plotWidth = (int) (width * 0.72);

        simulation.setGraphSize(plotWidth, height);
        drawPlot(g, plotWidth, height);
        drawEnergyPanel(g, plotWidth, width - plotWidth, height);

        g.dispose();
    }

    private void drawPlot(Graphics2D g, int plotWidth, int height) {
        g.setColor(GRID);
        g.setStroke(new BasicStroke(1));

        for (int x = 0; x <= plotWidth; x += 50) {
            g.drawLine(x, 0, x, height);
        }
        for (int y = 0; y <= height; y += 50) {
            g.drawLine(0, y, plotWidth, y);
        }

        g.setColor(MUTED);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        g.drawString("TICK " + simulation.getTick(), 12, 20);

        List<Node> nodes = simulation.getNodes();

        for (Node node : nodes) {
            drawNode(g, node);
        }

        g.setColor(new Color(235, 236, 232));
        g.drawLine(plotWidth, 0, plotWidth, height);
    }

    private void drawNode(Graphics2D g, Node node) {
        if (node.getPosition() == null) {
            return;
        }

        int x = (int) node.getPosition().getX();
        int y = (int) node.getPosition().getY();
        int radius = node.isDormant() ? 5 : 7;

        g.setColor(node.isDormant()
                ? MUTED
                : node.getId() == 1 ? FIRST_NODE : SECOND_NODE);
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);

        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        g.setColor(INK);
        g.drawString("N" + node.getId(), x + 10, y - 8);
        g.setColor(MUTED);
        g.drawString(String.format("E %.1f | S %.2f",
                                   node.getEnergy(),
                                   node.getStabilityFactor()),
                     x + 10, y + 5);
        g.drawString(String.format("v %.1f | L %.2f",
                                   Math.hypot(node.getVelocityX(), node.getVelocityY()),
                                   node.getLeakagePerTick()),
                     x + 10, y + 17);

        if (node.isDormant()) {
            g.drawString("dormant", x + 10, y + 29);
        }
    }

    private void drawEnergyPanel(Graphics2D g, int left, int panelWidth, int height) {
        g.setColor(INK);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 11));
        g.drawString("STATE", left + 14, 20);

        int plotTop = 44;
        int plotHeight = Math.min(140, height / 3);

        g.setColor(GRID);
        g.drawLine(left + 14, plotTop,
                   left + panelWidth - 14, plotTop);
        g.drawLine(left + 14, plotTop + plotHeight,
                   left + panelWidth - 14, plotTop + plotHeight);

        drawHistory(g, simulation.getEnergyHistoryOne(), left + 14, plotTop,
                    panelWidth - 28, plotHeight, FIRST_NODE);
        drawHistory(g, simulation.getEnergyHistoryTwo(), left + 14, plotTop,
                    panelWidth - 28, plotHeight, SECOND_NODE);

        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 10));
        g.setColor(FIRST_NODE);
        g.drawString("N1", left + 14, plotTop + plotHeight + 18);
        g.setColor(SECOND_NODE);
        g.drawString("N2", left + 48, plotTop + plotHeight + 18);

        int metricTop = plotTop + plotHeight + 48;
        g.setColor(INK);
        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));

        List<Node> nodes = simulation.getNodes();
        for (int index = 0; index < nodes.size(); index++) {
            Node node = nodes.get(index);
            g.setColor(index == 0 ? FIRST_NODE : SECOND_NODE);
            g.drawString("NODE " + node.getId(), left + 14, metricTop + index * 60);
            g.setColor(MUTED);
            g.drawString(String.format("energy   %.2f", node.getEnergy()),
                         left + 14, metricTop + 14 + index * 60);
            g.drawString(String.format("stability %.2f", node.getStabilityFactor()),
                         left + 14, metricTop + 28 + index * 60);
        }
    }

    private void drawHistory(Graphics2D g, List<Double> history,
                             int left, int top,
                             int plotWidth, int plotHeight,
                             Color color) {
        if (history.size() < 2) {
            return;
        }

        g.setColor(color);
        g.setStroke(new BasicStroke(1));

        int previousX = left;
        int previousY = energyY(history.get(0), top, plotHeight);

        for (int index = 1; index < history.size(); index++) {
            int x = left + (int) ((double) index
                    / Math.max(1, history.size() - 1) * plotWidth);
            int y = energyY(history.get(index), top, plotHeight);
            g.drawLine(previousX, previousY, x, y);
            previousX = x;
            previousY = y;
        }
    }

    private int energyY(double energy, int top, int plotHeight) {
        double normalized = Math.max(0, Math.min(1, energy / 100));
        return (int) (top + plotHeight - normalized * plotHeight);
    }
}
