package greasenbrine.dissipative.simulation;

import greasenbrine.dissipative.config.ExperimentConfig;
import greasenbrine.dissipative.relativity.Cluster;
import greasenbrine.dissipative.structures.entity.Node;
import greasenbrine.dissipative.structures.spatial.BiPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

public final class NodeSimulation {
    private final ExperimentConfig config;
    private final List<Node> nodes;

    private final Map<Long, Cluster> clusters;
    private long nextClusterID;

    private SplittableRandom random;
    private int width;
    private int height;

    public NodeSimulation(ExperimentConfig config, int width, int height) {
        this.config = config;
        this.width = width;
        this.height = height;
        nodes = new ArrayList<>();
        clusters = new HashMap<>();
        nextClusterID = 1;
        reset();
    }

    public void reset() {
        nodes.clear();
        clusters.clear();
        nextClusterID = 1;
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
        applyExternalEnergyGradient();

        for (Node node : nodes) {
            node.applyLowEnergyStabilityShedding(
                    config.getDonorFloor());
        }

        updateClusters();

        for (Cluster cluster : clusters.values()) {
            cluster.applyClusterLeakage(
                    config.getBaseLeakageRate(),
                    config.getInstabilityLeakageGain());
        }

        for (Node node : nodes) {
            node.update();
            keepInsideGraph(node);
        }

        transferEnergyToDormantNodes();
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
        node.setStabilityConversionCost(config.getStabilityConversionCost());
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

        while (x < margin || x > width - margin) {
            if (x < margin) {
                x = 2 * margin - x;
                node.setVelocityX(Math.abs(node.getVelocityX()));
                node.setWallRepulsion(1, 0, 3.0);
            } else {
                x = 2 * (width - margin) - x;
                node.setVelocityX(-Math.abs(node.getVelocityX()));
                node.setWallRepulsion(-1, 0, 3.0);
            }
        }

        while (y < margin || y > height - margin) {
            if (y < margin) {
                y = 2 * margin - y;
                node.setVelocityY(Math.abs(node.getVelocityY()));
                node.setWallRepulsion(0, 1, 3.0);
            } else {
                y = 2 * (height - margin) - y;
                node.setVelocityY(-Math.abs(node.getVelocityY()));
                node.setWallRepulsion(0, -1, 3.0);
            }
        }

        node.getPosition().set(x, y);
    }

    private void transferEnergyToDormantNodes() {
        Set<Long> donated = new HashSet<>();
        Set<Long> received = new HashSet<>();

        double transferRadius = config.getTransferRadius();
        double transferAmount = config.getTransferAmount();
        double donorFloor = config.getDonorFloor();
        double reactivationThreshold = config.getReactivationThreshold();
        double transferRadiusSquared = transferRadius * transferRadius;

        if (transferAmount <= 0 || transferRadius <= 0) {
            return;
        }

        for (Node donor : nodes) {
            if (donor.isDormant()
                    || donated.contains(donor.getId())
                    || donor.getPosition() == null
                    || donor.getEnergy() - transferAmount < donorFloor) {
                continue;
            }

            double donorX = donor.getPosition().getX();
            double donorY = donor.getPosition().getY();

            for (Node recipient : nodes) {
                if (!recipient.isDormant()
                        || received.contains(recipient.getId())
                        || recipient.getPosition() == null) {
                    continue;
                }

                double dx = recipient.getPosition().getX() - donorX;
                double dy = recipient.getPosition().getY() - donorY;

                if (dx * dx + dy * dy > transferRadiusSquared) {
                    continue;
                }

                double recipientEnergy = Math.min(
                        recipient.getEnergySoftLimit(),
                        recipient.getEnergy() + transferAmount);

                donor.setEnergy(donor.getEnergy() - transferAmount);
                recipient.setEnergy(recipientEnergy);

                donated.add(donor.getId());
                received.add(recipient.getId());

                if (recipientEnergy >= reactivationThreshold) {
                    recipient.setDormant(false);
                    recipient.setVelocityX(0);
                    recipient.setVelocityY(0);
                }

                break;
            }
        }
    }

    private void updateClusters() {
        Map<Long, Long> parent = new HashMap<>();

        for (Node node : nodes) {
            if (!node.isDormant()) {
                parent.put(node.getId(), node.getId());
                node.clearClusterMotion();
            } else {
                node.setClusterID(0);
                node.clearClusterMotion();
            }
        }

        double clusterRadius = config.getClusterRadius();
        double clusterRadiusSquared = clusterRadius * clusterRadius;

        for (int i = 0; i < nodes.size(); i++) {
            Node first = nodes.get(i);
            if (first.isDormant() || first.getPosition() == null) {
                continue;
            }

            for (int j = i + 1; j < nodes.size(); j++) {
                Node second = nodes.get(j);
                if (second.isDormant() || second.getPosition() == null) {
                    continue;
                }

                double dx = first.getPosition().getX()
                        - second.getPosition().getX();
                double dy = first.getPosition().getY()
                        - second.getPosition().getY();

                if (dx * dx + dy * dy <= clusterRadiusSquared) {
                    union(parent, first.getId(), second.getId());
                }
            }
        }

        clusters.clear();
        Map<Long, List<Node>> components = new HashMap<>();

        for (Node node : nodes) {
            if (node.isDormant()) {
                continue;
            }

            long root = find(parent, node.getId());
            components.computeIfAbsent(root, key -> new ArrayList<>())
                    .add(node);
        }

        for (List<Node> component : components.values()) {
            if (component.size() < 2) {
                component.get(0).setClusterID(0);
                component.get(0).clearClusterMotion();
                continue;
            }

            double aggregateStability = 0;
            double maximumPurchase = 0;

            for (Node member : component) {
                aggregateStability += member.getEffectiveStability();
                double purchaseHeadroom = 1
                        - member.getEffectiveStability();
                double energyHeadroom = member.getEnergy()
                        / config.getStabilityConversionCost();
                maximumPurchase += Math.max(0,
                        Math.min(purchaseHeadroom, energyHeadroom));
            }

            if (aggregateStability + maximumPurchase < 1) {
                for (Node member : component) {
                    member.setClusterID(0);
                    member.clearClusterMotion();
                }
                continue;
            }

            double gap = Math.max(0,
                    1 - aggregateStability);

            for (Node member : component) {
                if (gap <= 1e-9) {
                    break;
                }

                double purchase = Math.min(
                        gap,
                        Math.min(
                                1 - member.getEffectiveStability(),
                                member.getEnergy()
                                        / config.getStabilityConversionCost()));

                if (purchase > 0
                        && member.buyStability(purchase)) {
                    gap -= purchase;
                }
            }

            if (gap > 1e-9) {
                for (Node member : component) {
                    member.setClusterID(0);
                    member.clearClusterMotion();
                }
                continue;
            }

            long clusterID = nextClusterID++;
            Cluster cluster = new Cluster(clusterID);

            for (Node member : component) {
                member.setClusterID(clusterID);
                cluster.addMember(member);
            }

            cluster.recalculateAggregate(
                    config.getClusterLeakageRetention());
            clusters.put(clusterID, cluster);

            for (Node member : component) {
                member.setClusterMotion(
                        cluster.getLeakageScale(),
                        cluster.getDirectionX(),
                        cluster.getDirectionY(),
                        config.getClusterDirectionGain(),
                        cluster.getCenterX(),
                        cluster.getCenterY(),
                        config.getClusterCenterGain()
                                * member.getEffectiveStability());
            }
        }
    }

    private long find(Map<Long, Long> parent, long id) {
        long current = parent.get(id);
        if (current == id) {
            return id;
        }

        long root = find(parent, current);
        parent.put(id, root);
        return root;
    }

    private void union(Map<Long, Long> parent, long first, long second) {
        long firstRoot = find(parent, first);
        long secondRoot = find(parent, second);

        if (firstRoot != secondRoot) {
            parent.put(secondRoot, firstRoot);
        }
    }

    private void applyExternalEnergyGradient() {
        double gain = config.getExternalEnergyGain();
        double radius = config.getEnergyGradientRadius();

        if (gain <= 0 || radius <= 0) {
            return;
        }

        double centerX = width / 2.0;
        double centerY = height / 2.0;

        for (Node node : nodes) {
            if (node.isDormant() || node.getPosition() == null) {
                continue;
            }

            double dx = node.getPosition().getX() - centerX;
            double dy = node.getPosition().getY() - centerY;
            double normalizedDistanceSquared
                    = (dx * dx + dy * dy) / (radius * radius);
            double gradient = Math.exp(-normalizedDistanceSquared);

            node.setEnergy(Math.min(
                    node.getEnergySoftLimit(),
                    node.getEnergy() + gain * gradient));
        }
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
