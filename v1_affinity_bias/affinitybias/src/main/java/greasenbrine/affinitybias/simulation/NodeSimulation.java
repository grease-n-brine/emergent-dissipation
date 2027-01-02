package greasenbrine.affinitybias.simulation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SplittableRandom;

import greasenbrine.affinitybias.config.AffinityParameters;
import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.config.InteractionFamily;
import greasenbrine.affinitybias.structures.entity.Node;

public final class NodeSimulation {
    private ExperimentConfig config;
    private List<Node> nodes;
    private SplittableRandom random;
    private long tickCount;
    private final boolean seededAffinityBias;

    public NodeSimulation(ExperimentConfig config) {
        this(config, false);
    }

    public NodeSimulation(ExperimentConfig config, boolean seededAffinityBias) {
        this.config = config;
        this.seededAffinityBias = seededAffinityBias;
        reset();
    }

    /** Scatters a fresh population. The same seed gives the same initial state. */
    public void reset() {
        random = new SplittableRandom(config.seed());
        tickCount = 0;
        List<Node> initial = new ArrayList<>(config.nodeCount());
        int familyCount = config.affinityParameters().familyCount();
        int highBiasCount = (config.nodeCount() * 2) / 3;

        for (int i = 0; i < config.nodeCount(); i++) {
            double positionX = random.nextDouble(config.width());
            double positionY = random.nextDouble(config.height());
            double affinityBias = random.nextDouble();

            if (seededAffinityBias) {
                if (i < highBiasCount) {
                    affinityBias = 0.6000001 + random.nextDouble(0.3999999);
                } else {
                    affinityBias = random.nextDouble(0.6);
                }
            }
            int family = random.nextInt(familyCount);
            initial.add(new Node(positionX, positionY, 0, 0, affinityBias, family));
        }
        nodes = List.copyOf(initial);
    }

    public void reconfigure(ExperimentConfig config) {
        this.config = config;
        reset();
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public InteractionFamily getFamily(int familyIndex) {
        return config.affinityParameters().families().get(familyIndex);
    }

    public long getTickCount() {
        return tickCount;
    }

    /** Advances the simulation by exactly one discrete tick. */
    public void tick() {
        nodes = step(nodes);
        tickCount++;
    }

    /**
     * Works out the next tick from the current one. Nodes are bucketed into a grid so only nearby
     * pairs are checked, and every impulse is summed before anything moves.
     *
     * @param current nodes at this tick
     * @return nodes at the next tick
     */
    List<Node> step(List<Node> current) {
        int nodeCount = current.size();
        double[] totalImpulseX = new double[nodeCount];
        double[] totalImpulseY = new double[nodeCount];
        double bucketWidth = config.interactionRadius();
        int columnCount = (int) Math.ceil(config.width() / bucketWidth);
        int rowCount = (int) Math.ceil(config.height() / bucketWidth);
        int[] bucketHeads = new int[columnCount * rowCount];
        int[] nextNode = new int[nodeCount];
        Arrays.fill(bucketHeads, -1);

        for (int nodeIndex = 0; nodeIndex < nodeCount; nodeIndex++) {
            Node node = current.get(nodeIndex);
            int column = Math.min(columnCount - 1, (int) (node.x() / bucketWidth));
            int row = Math.min(rowCount - 1, (int) (node.y() / bucketWidth));

            for (int nearbyRow = Math.max(0, row - 1);
                 nearbyRow <= Math.min(rowCount - 1, row + 1);
                 nearbyRow++) {
                for (int nearbyColumn = Math.max(0, column - 1);
                     nearbyColumn <= Math.min(columnCount - 1, column + 1);
                     nearbyColumn++) {
                    int bucketIndex = nearbyRow * columnCount + nearbyColumn;

                    for (int otherNodeIndex = bucketHeads[bucketIndex];
                         otherNodeIndex >= 0;
                         otherNodeIndex = nextNode[otherNodeIndex]) {
                        Node otherNode = current.get(otherNodeIndex);
                        interact(node, otherNode, nodeIndex, otherNodeIndex,
                                totalImpulseX, totalImpulseY);
                    }
                }
            }
            int ownBucket = row * columnCount + column;
            nextNode[nodeIndex] = bucketHeads[ownBucket];
            bucketHeads[ownBucket] = nodeIndex;
        }
        return integrate(current, totalImpulseX, totalImpulseY);
    }

    /**
     * The pair rule. Core repulsion up close, then the inner and outer bands out to the cutoff.
     * Node b gets the exact opposite of whatever node a gets.
     *
     * @param a first node
     * @param b second node
     * @param i index of a
     * @param j index of b
     * @param ax summed x impulses, updated in place
     * @param ay summed y impulses, updated in place
     */
    private void interact(
            Node firstNode,
            Node secondNode,
            int firstIndex,
            int secondIndex,
            double[] totalImpulseX,
            double[] totalImpulseY) {
        double differenceX = secondNode.x() - firstNode.x();
        double differenceY = secondNode.y() - firstNode.y();
        double distanceSquared = differenceX * differenceX + differenceY * differenceY;
        double interactionRadius = config.interactionRadius();

        if (distanceSquared >= interactionRadius * interactionRadius) {
            return;
        }
        double distance = Math.sqrt(distanceSquared);
        double directionX;
        double directionY;

        if (distance == 0) {
            double angle = random.nextDouble(2 * Math.PI);
            directionX = Math.cos(angle);
            directionY = Math.sin(angle);
        } else {
            directionX = differenceX / distance;
            directionY = differenceY / distance;
        }
        double strength;

        if (distance < config.coreRadius()) {
            strength = -config.coreStrength() * (1 - distance / config.coreRadius());
        } else {
            double normalizedBandDistance = (distance - config.coreRadius())
                    / (config.interactionRadius() - config.coreRadius());
            boolean isInnerBand = normalizedBandDistance < 0.5;
            double bandPosition;

            if (isInnerBand) {
                bandPosition = 2 * normalizedBandDistance;
            } else {
                bandPosition = 2 * normalizedBandDistance - 1;
            }
            double bandShape = 4 * bandPosition * (1 - bandPosition);

            AffinityParameters affinities = config.affinityParameters();
            double pairAffinityBias = affinities.biasScale()
                    * (firstNode.affinityBias() + secondNode.affinityBias() - 1);
            double coefficient;

            if (isInnerBand) {
                coefficient = affinities.innerCoefficient(firstNode.type(), secondNode.type());
            } else {
                coefficient = affinities.outerCoefficient(firstNode.type(), secondNode.type());
            }
            strength = config.interactionStrength() * (pairAffinityBias + coefficient) * bandShape;
        }
        double forceX = strength * directionX;
        double forceY = strength * directionY;
        totalImpulseX[firstIndex] += forceX;
        totalImpulseY[firstIndex] += forceY;
        totalImpulseX[secondIndex] -= forceX;
        totalImpulseY[secondIndex] -= forceY;
    }

    /**
     * Turns the summed impulses into new velocities and positions, with damping, jitter, and walls.
     *
     * @param current nodes before moving
     * @param ax summed x impulse per node
     * @param ay summed y impulse per node
     * @return the moved nodes
     */
    private List<Node> integrate(
            List<Node> currentNodes,
            double[] totalImpulseX,
            double[] totalImpulseY) {
        List<Node> nextNodes = new ArrayList<>(currentNodes.size());

        for (int nodeIndex = 0; nodeIndex < currentNodes.size(); nodeIndex++) {
            Node currentNode = currentNodes.get(nodeIndex);
            double randomAngle = random.nextDouble(2 * Math.PI);
            double velocityX = config.velocityRetention() * currentNode.vx()
                    + totalImpulseX[nodeIndex]
                    + config.jitter() * Math.cos(randomAngle);
            double velocityY = config.velocityRetention() * currentNode.vy()
                    + totalImpulseY[nodeIndex]
                    + config.jitter() * Math.sin(randomAngle);
            double proposedX = currentNode.x() + velocityX;
            double proposedY = currentNode.y() + velocityY;
            double nextX = Math.max(0, Math.min(config.width(), proposedX));
            double nextY = Math.max(0, Math.min(config.height(), proposedY));
            double nextVelocityX = velocityX;
            double nextVelocityY = velocityY;

            if (proposedX < 0 || proposedX > config.width()) {
                nextVelocityX = 0;
            }

            if (proposedY < 0 || proposedY > config.height()) {
                nextVelocityY = 0;
            }

            // Absorbing normal velocity at a wall leaves tangential motion unchanged.
            Node movedNode = new Node(
                    nextX,
                    nextY,
                    nextVelocityX,
                    nextVelocityY,
                    currentNode.affinityBias(),
                    currentNode.type());
            nextNodes.add(movedNode);
        }
        return List.copyOf(nextNodes);
    }
}