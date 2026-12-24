import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Locale;

import javax.imageio.ImageIO;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;
import greasenbrine.affinitybias.structures.entity.Node;
import greasenbrine.affinitybias.ui.simulation.NodeFieldPanel;

/** Headless reproduction of the two field snapshots and their pair counts. */
class CaptureField {
    public static void main(String[] args) throws Exception {
        ExperimentConfig c = ExperimentConfig.load();
        NodeSimulation sim = new NodeSimulation(c);
        NodeFieldPanel panel = new NodeFieldPanel(sim, c.width(), c.height());
        panel.setSize(c.width(), c.height());
        BufferedImage image = new BufferedImage(c.width() * 2, c.height() + 60, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        for (int frame = 0; frame < 2; frame++) {
            if (frame == 1) for (int tick = 0; tick < 300; tick++) sim.update();
            long same = 0, total = 0;
            List<Node> nodes = sim.getNodes();
            for (int i = 0; i < nodes.size(); i++) {
                Node a = nodes.get(i);
                for (int j = 0; j < i; j++) {
                    Node b = nodes.get(j);
                    double dx = a.x() - b.x(), dy = a.y() - b.y();
                    if (dx * dx + dy * dy < 28 * 28) {
                        total++;
                        if (a.family() == b.family()) same++;
                    }
                }
            }
            String caption = String.format(Locale.ROOT, "Tick %d: %.2f%% same-family pairs within 28 units",
                    frame * 300, 100.0 * same / total);
            System.out.printf("%s (%d/%d)%n", caption, same, total);
            g.setColor(Color.BLACK);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 32));
            g.drawString(caption, frame * c.width() + 12, 42);
            Graphics2D field = (Graphics2D) g.create(frame * c.width(), 60, c.width(), c.height());
            panel.paint(field);
            field.dispose();
        }
        g.dispose();
        ImageIO.write(image, "png", new File(args[0]));
    }
}