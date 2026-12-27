package greasenbrine.affinitybias.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import greasenbrine.affinitybias.config.AffinityParameters;
import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.rule.InteractionMatrix;
import greasenbrine.affinitybias.structures.entity.Node;

public final class NodeSimulation {
    private ExperimentConfig config;
    private List<Node> nodes;
    private SplittableRandom random;
    private InteractionMatrix interactions;
    private long tickCount;

    public NodeSimulation(ExperimentConfig config) {
        this.config = config;
        reset();
    }

    public void reset() {
        random = new SplittableRandom(config.seed());
        tickCount = 0;
        List<Node> initial = new ArrayList<>(config.nodeCount());
        interactions = new InteractionMatrix(config.affinityParameters());
        int typeCount = config.affinityParameters().typeCount();
        for (int i = 0; i < config.nodeCount(); i++) {
            initial.add(new Node(random.nextDouble(config.width()), random.nextDouble(config.height()),
                    0, 0, random.nextDouble(), random.nextInt(typeCount)));
        }
        nodes = List.copyOf(initial);
    }

    public void reconfigure(ExperimentConfig config) {
        this.config = config;
        reset();
    }

    public List<Node> getNodes() { return nodes; }

    public long getTickCount() { return tickCount; }

    public void update() {
        nodes = step(nodes);
        tickCount++;
    }

    List<Node> step(List<Node> current) {
        int n = current.size();
        double[] ax = new double[n], ay = new double[n];
        // Cells span at least one cutoff. Limit the number of empty buckets in sparse worlds.
        double cell = Math.max(config.interactionRadius(), Math.max(config.width(), config.height()) / Math.sqrt(Math.max(n, 1)));
        int cols = (int) Math.ceil(config.width() / cell), rows = (int) Math.ceil(config.height() / cell);
        int[] heads = new int[cols * rows], links = new int[n];
        java.util.Arrays.fill(heads, -1);
        for (int i = 0; i < n; i++) {
            Node a = current.get(i);
            int cx = Math.min(cols - 1, (int) (a.x() / cell));
            int cy = Math.min(rows - 1, (int) (a.y() / cell));
            for (int y = Math.max(0, cy - 1); y <= Math.min(rows - 1, cy + 1); y++) {
                for (int x = Math.max(0, cx - 1); x <= Math.min(cols - 1, cx + 1); x++) {
                    for (int j = heads[y * cols + x]; j >= 0; j = links[j]) {
                        interact(a, current.get(j), i, j, ax, ay);
                    }
                }
            }
            links[i] = heads[cy * cols + cx];
            heads[cy * cols + cx] = i;
        }
        return integrate(current, ax, ay);
    }

    private void interact(Node a, Node b, int i, int j, double[] ax, double[] ay) {
        double dx = b.x() - a.x(), dy = b.y() - a.y();
        double squared = dx * dx + dy * dy;
        if (squared >= config.interactionRadius() * config.interactionRadius()) return;
        double distance = Math.sqrt(squared);
        double strength;
        if (distance < config.coreRadius()) {
            strength = -config.coreStrength() * (1 - distance / config.coreRadius());
        } else {
            double t = (distance - config.coreRadius()) / (config.interactionRadius() - config.coreRadius());
            boolean inner = t < 0.5;
            double u = inner ? 2 * t : 2 * t - 1;
            AffinityParameters affinities = config.affinityParameters();
            double pairAffinityBias = affinities.biasScale() * (a.affinityBias() + b.affinityBias() - 1);
            strength = config.interactionStrength()
                    * (pairAffinityBias + interactions.coefficient(a.type(), b.type(), inner))
                    * (4 * u * (1 - u));
        }
        // An exact overlap has no radial direction; use a seeded unit vector.
        double angle = distance == 0 ? random.nextDouble(2 * Math.PI) : 0;
        double fx = strength * (distance == 0 ? Math.cos(angle) : dx / distance);
        double fy = strength * (distance == 0 ? Math.sin(angle) : dy / distance);
        ax[i] += fx; ay[i] += fy;
        ax[j] -= fx; ay[j] -= fy;
    }

    private List<Node> integrate(List<Node> current, double[] ax, double[] ay) {
        int n = current.size();
        List<Node> next = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            Node p = current.get(i);
            double angle = random.nextDouble(2 * Math.PI);
            double vx = config.velocityRetention() * p.vx() + ax[i] + config.jitter() * Math.cos(angle);
            double vy = config.velocityRetention() * p.vy() + ay[i] + config.jitter() * Math.sin(angle);
            double x = p.x() + vx, y = p.y() + vy;
            // Absorbing normal velocity at a wall leaves tangential motion unchanged.
            next.add(new Node(Math.max(0, Math.min(config.width(), x)), Math.max(0, Math.min(config.height(), y)),
                    x < 0 || x > config.width() ? 0 : vx, y < 0 || y > config.height() ? 0 : vy, p.affinityBias(), p.type()));
        }
        return List.copyOf(next);
    }
}