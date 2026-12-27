import java.util.List;
import java.util.Locale;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;
import greasenbrine.affinitybias.structures.entity.Node;

class Assortment {
    public static void main(String[] args) {
        ExperimentConfig c = ExperimentConfig.load();
        for (double strength : new double[]{c.interactionStrength(), 0}) {
            for (long seed = 1; seed <= 5; seed++) {
                NodeSimulation sim = new NodeSimulation(new ExperimentConfig(c.name(), c.nodeCount(), seed,
                        c.width(), c.height(), c.coreRadius(), c.interactionRadius(), c.coreStrength(),
                        strength, c.velocityRetention(), c.jitter(), c.affinityParameters(), c.tickMillis()));
                StringBuilder line = new StringBuilder(String.format(Locale.ROOT, "K=%.2f seed=%d", strength, seed));
                for (int tick : new int[]{0, 300, 1000}) {
                    while (sim.getTickCount() < tick) sim.update();
                    line.append(String.format(Locale.ROOT, " t%d=%.2f", tick, same(sim.getNodes(), 2 * c.coreRadius())));
                }
                System.out.println(line);
            }
        }
    }

    private static double same(List<Node> nodes, double radius) {
        long same = 0, total = 0;
        for (int i = 0; i < nodes.size(); i++) {
            Node a = nodes.get(i);
            for (int j = 0; j < i; j++) {
                Node b = nodes.get(j);
                double dx = a.x() - b.x(), dy = a.y() - b.y();
                if (dx * dx + dy * dy < radius * radius) {
                    total++;
                    if (a.type() == b.type()) same++;
                }
            }
        }
        return 100.0 * same / total;
    }
}
