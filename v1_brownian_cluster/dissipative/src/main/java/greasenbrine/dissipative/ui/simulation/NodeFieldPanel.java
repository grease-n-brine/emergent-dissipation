package greasenbrine.dissipative.ui.simulation;

import greasenbrine.dissipative.simulation.NodeSimulation;
import greasenbrine.dissipative.structures.entity.Node;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

public class NodeFieldPanel extends JPanel {
    private static final Color DORMANT_NODE = new Color(160, 162, 158);

    private final NodeSimulation simulation;

    public NodeFieldPanel(NodeSimulation simulation) {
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
        simulation.setGraphSize(width, height);

        List<Node> nodes = simulation.getNodes();

        for (Node node : nodes) {
            drawNode(g, node);
        }

        g.dispose();
    }

    private void drawNode(Graphics2D g, Node node) {
        if (node.getPosition() == null) {
            return;
        }

        int x = (int) node.getPosition().getX();
        int y = (int) node.getPosition().getY();
        int radius;

        if (node.isDormant()) {
            radius = 4;
            g.setColor(DORMANT_NODE);
        } else {
            double stability = node.getEffectiveStability();
            float hue = (float) (0.62 - 0.62 * stability);
            radius = 5 + (int) Math.round(3 * stability);
            g.setColor(Color.getHSBColor(hue, 0.58f, 0.72f));
        }

        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
    }
}