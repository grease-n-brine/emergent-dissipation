package greasenbrine.affinitybias.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import greasenbrine.affinitybias.simulation.NodeSimulation;
import greasenbrine.affinitybias.structures.entity.Node;

public class NodeFieldPanel extends JPanel {
    // One color per interaction type, up to AffinityParameters.MAX_TYPES.
    static final Color[] PALETTE = {
            new Color(0xc55147), new Color(0xb17f16), new Color(0x579446), new Color(0x148e89),
            new Color(0x5274b8), new Color(0x9758a5), new Color(0xd9732b), new Color(0xc94f8c),
            new Color(0x6b6f2a), new Color(0x2f4570), new Color(0x8a5a44), new Color(0x6c5bd1),
            new Color(0x1f9ed1), new Color(0x8fb32e), new Color(0x8b2f45), new Color(0x3f3f3f),
            new Color(0xe0a458), new Color(0x3ac48a), new Color(0xc383e0), new Color(0x969696)};
    private int worldWidth, worldHeight;
    private final NodeSimulation simulation;

    public NodeFieldPanel(NodeSimulation simulation, int worldWidth, int worldHeight) {
        this.simulation = simulation;
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        setPreferredSize(new Dimension(900, 600));
        setBackground(new Color(250, 250, 247));
        setOpaque(true);
    }

    public void setWorldSize(int worldWidth, int worldHeight) {
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        revalidate();
        repaint();
    }

    /** Draws every node, scaled to fit the panel and centered. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                           RenderingHints.VALUE_ANTIALIAS_ON);

        double scale = Math.min((double) getWidth() / worldWidth, (double) getHeight() / worldHeight);
        g.translate((getWidth() - worldWidth * scale) / 2, (getHeight() - worldHeight * scale) / 2);
        g.scale(scale, scale);
        for (Node node : simulation.getNodes()) {
            drawNode(g, node);
        }

        g.dispose();
    }

    private void drawNode(Graphics2D g, Node node) {
        int x = (int) Math.round(node.x());
        int y = (int) Math.round(node.y());
        int radius = 3 + (int) Math.round(2 * node.affinityBias());
        g.setColor(PALETTE[node.type()]);
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
    }
}