package greasenbrine.dissipative.simulation;

import greasenbrine.dissipative.config.ExperimentConfig;
import greasenbrine.dissipative.structures.entity.Node;
import greasenbrine.dissipative.structures.spatial.BiPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SplittableRandom;

public final class NodeSimulation {
    private final ExperimentConfig config;
    private final List<Node> nodes;

    private SplittableRandom random;
    private int width;
    private int height;

    public NodeSimulation(ExperimentConfig config, int width, int height) {
        this.config = config;
        this.width = width;
        this.height = height;
        nodes = new ArrayList<>();
        reset();
    }

    public void reset() {
        nodes.clear();
        random = new SplittableRandom(config.getRandomSeed());

        for (int id = 1; id <= config.getNodeCount(); id++) {
            double margin = 32;
            double x = margin + random.nextDouble()
                    * Math.max(1, width - margin * 2);
            double y = margin + random.nextDouble()
                    * Math.max(1, height - margin * 2);
            double stability = config.getMinimumStability()
                    + random.nextDouble()
                    * (config.getMaximumStability() - config.getMinimumStability());

            nodes.add(createNode(id, x, y, stability));
        }
    }

    public void update() {
        for (Node node : nodes) {
            node.update();
            keepInsideGraph(node);
        }
    }

    private Node createNode(int id, double x, double y, double stability) {
        Node node = new Node();
        node.setId(id);
        node.setEnergy(config.getInitialEnergy());
        node.setEnergySoftLimit(config.getSoftEnergyLimit());
        node.setStabilityFactor(stability);
        node.setBaseLeakageRate(config.getBaseLeakageRate());
        node.setInstabilityLeakageGain(config.getInstabilityLeakageGain());
        node.setBaselineJitterSpeed(config.getBaselineJitterSpeed());
        node.setJitterSpeedGain(config.getJitterSpeedGain());
        node.setMaximumJitterSpeed(config.getMaximumJitterSpeed());
        node.setSteeringSeed(random.nextLong());
        node.setMaximumTurnAngle(config.getMaximumTurnAngle());
        node.setPosition(new BiPosition(x, y));
        node.setVelocityX(0);
        node.setVelocityY(0);
        node.setDormant(false);
        return node;
    }

    private void keepInsideGraph(Node node) {
        if (node.isDormant() || node.getPosition() == null) {
            return;
        }

        double margin = 16;
        double x = node.getPosition().getX();
        double y = node.getPosition().getY();

        if (x < margin) {
            x = margin;
            node.setVelocityX(Math.abs(node.getVelocityX()));
        } else if (x > width - margin) {
            x = width - margin;
            node.setVelocityX(-Math.abs(node.getVelocityX()));
        }

        if (y < margin) {
            y = margin;
            node.setVelocityY(Math.abs(node.getVelocityY()));
        } else if (y > height - margin) {
            y = height - margin;
            node.setVelocityY(-Math.abs(node.getVelocityY()));
        }

        node.getPosition().set(x, y);
    }

    public List<Node> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    public void setGraphSize(int width, int height) {
        this.width = width;
        this.height = height;

        for (Node node : nodes) {
            keepInsideGraph(node);
        }
    }
}
