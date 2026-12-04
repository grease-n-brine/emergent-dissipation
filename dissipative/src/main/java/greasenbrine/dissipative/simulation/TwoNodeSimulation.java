package greasenbrine.dissipative.simulation;

import greasenbrine.dissipative.structures.entity.Node;
import greasenbrine.dissipative.structures.spatial.BiPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TwoNodeSimulation {
    private static final int DEFAULT_WIDTH = 900;
    private static final int DEFAULT_HEIGHT = 560;

    private final List<Node> nodes;
    private final List<Double> energyHistoryOne;
    private final List<Double> energyHistoryTwo;

    private int width;
    private int height;
    private long tick;

    public TwoNodeSimulation() {
        this(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public TwoNodeSimulation(int width, int height) {
        this.width = width;
        this.height = height;
        this.nodes = new ArrayList<>();
        this.energyHistoryOne = new ArrayList<>();
        this.energyHistoryTwo = new ArrayList<>();
        initializeNodes();
    }

    public void reset() {
        initializeNodes();
    }

    private void initializeNodes() {
        nodes.clear();
        energyHistoryOne.clear();
        energyHistoryTwo.clear();
        tick = 0;

        Node first = createNode(1, 100, 250, 0.75, 1L);
        Node second = createNode(2, 650, 310, 0.35, 2L);

        nodes.add(first);
        nodes.add(second);
        recordHistory();
    }

    public void update() {
        for (Node node : nodes) {
            node.update();
            keepInsideGraph(node);
        }

        tick++;
        recordHistory();
    }

    private Node createNode(int id, double x, double y,
                            double stability, long steeringSeed) {
        Node node = new Node();
        node.setId(id);
        node.setClusterID(1);
        node.setEnergy(100);
        node.setEnergySoftLimit(100);
        node.setStabilityFactor(stability);
        node.setBaseLeakageRate(0.12);
        node.setInstabilityLeakageGain(0.35);
        node.setBaselineJitterSpeed(1.2);
        node.setJitterSpeedGain(4.0);
        node.setMaximumJitterSpeed(8.0);
        node.setSteeringSeed(steeringSeed);
        node.setMaximumTurnAngle(Math.PI / 3);
        node.setVelocityX(0);
        node.setVelocityY(0);
        node.setPosition(new BiPosition(x, y));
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

    private void recordHistory() {
        if (nodes.size() >= 2) {
            energyHistoryOne.add(nodes.get(0).getEnergy());
            energyHistoryTwo.add(nodes.get(1).getEnergy());

            int maximumHistory = 300;
            while (energyHistoryOne.size() > maximumHistory) {
                energyHistoryOne.remove(0);
            }
            while (energyHistoryTwo.size() > maximumHistory) {
                energyHistoryTwo.remove(0);
            }
        }
    }

    public List<Node> getNodes() {
        return Collections.unmodifiableList(nodes);
    }

    public List<Double> getEnergyHistoryOne() {
        return Collections.unmodifiableList(energyHistoryOne);
    }

    public List<Double> getEnergyHistoryTwo() {
        return Collections.unmodifiableList(energyHistoryTwo);
    }

    public long getTick() {
        return tick;
    }

    public void setGraphSize(int width, int height) {
        this.width = width;
        this.height = height;

        for (Node node : nodes) {
            keepInsideGraph(node);
        }
    }
}
