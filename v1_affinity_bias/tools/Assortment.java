import java.util.List;
import java.util.Locale;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;
import greasenbrine.affinitybias.structures.entity.Node;

/** Same-type share of close pairs, with affinity on and off. */
class Assortment {
    public static void main(String[] args) {
        ExperimentConfig c = ExperimentConfig.load();
        for (double strength : new double[]{c.interactionStrength(), 0}) {
            for (int seed = 1; seed <= 5; seed++) {
                NodeSimulation sim = new NodeSimulation(new ExperimentConfig(c.name(), c.nodeCount(), seed,
                        c.width(), c.height(), c.coreRadius(), c.interactionRadius(), c.coreStrength(),
                        strength, c.velocityRetention(), c.jitter(), c.affinityParameters(), c.tickMillis()));
                System.out.printf(Locale.ROOT, "K=%.2f seed=%d", strength, seed);
                for (int tick = 0; tick <= 1000; tick++) {
                    if (tick == 0 || tick == 300 || tick == 1000) {
                        System.out.printf(Locale.ROOT, " t%d=%.2f", tick, sameType(sim.getNodes()));
                    }
                    sim.update();
                }
                System.out.println();
            }
        }
    }

    private static double sameType(List<Node> nodes) {
        long same = 0, total = 0;
        for (int i = 0; i < nodes.size(); i++) {
            Node a = nodes.get(i);
            for (int j = 0; j < i; j++) {
                Node b = nodes.get(j);
                double dx = a.x() - b.x(), dy = a.y() - b.y();
                if (dx * dx + dy * dy < 28 * 28) {
                    total++;
                    if (a.type() == b.type()) same++;
                }
            }
        }
        return 100.0 * same / total;
    }
}
