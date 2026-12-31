package greasenbrine.affinitybias.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

import greasenbrine.affinitybias.simulation.NodeSimulation;
import greasenbrine.affinitybias.structures.entity.Node;

public class NodeFieldPanel extends JPanel {
    private final NodeSimulation simulation;

    public NodeFieldPanel(NodeSimulation simulation, int worldWidth, int worldHeight) {
        this.simulation = simulation;
        setPreferredSize(new Dimension(worldWidth, worldHeight));
        setBackground(new Color(250, 250, 247));
        setOpaque(true);
    }

    public void setWorldSize(int worldWidth, int worldHeight) {
        setPreferredSize(new Dimension(worldWidth, worldHeight));
        revalidate();
        repaint();
    }

    /** Draws each node at its world-coordinate pixel position. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();

        for (Node node : simulation.getNodes()) {
            drawNode(g, node);
        }
        g.dispose();
    }

    private void drawNode(Graphics2D g, Node node) {
        int x = (int) Math.round(node.x());
        int y = (int) Math.round(node.y());
        int radius = 3 + (int) Math.round(2 * node.affinityBias());
        g.setColor(new Color(simulation.getFamily(node.type()).colorRgb()));
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
    }
}