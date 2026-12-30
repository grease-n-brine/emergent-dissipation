package greasenbrine.staterule.simulation.world;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import greasenbrine.shared.structures.StateSpace;
import greasenbrine.staterule.motion.BoundaryPolicy2D;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class DiscreteWorld2D implements StateSpace<Agent> {
    private final int width;
    private final int height;
    private final BoundaryPolicy2D boundaryPolicy;
    private final Cell2D[][] cells;
    private final Map<Long, Agent> agents;

    public DiscreteWorld2D(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.boundaryPolicy = BoundaryPolicy2D.WRAP;
        this.cells = new Cell2D[height][width];
        this.agents = new LinkedHashMap<>();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell2D(x, y);
            }
        }
    }

    public Cell2D cellAt(int x, int y) {
        if (!contains(x, y)) {
            throw new IndexOutOfBoundsException("Cell is outside world bounds.");
        }
        return cells[y][x];
    }

    public void addAgent(Agent agent) {
        Objects.requireNonNull(agent, "agent");

        if (agents.putIfAbsent(agent.getId(), agent) != null) {
            throw new IllegalArgumentException("Agent IDs must be unique.");
        }
    }

    public Agent removeAgent(long id) {
        return agents.remove(id);
    }

    public List<Agent> getAgents() {
        return List.copyOf(agents.values());
    }

    public int countActivated() {
        int activated = 0;

        for (Cell2D[] row : cells) {
            for (Cell2D cell : row) {
                if (cell.isActivated()) {
                    activated++;
                }
            }
        }
        return activated;
    }

    public void step() {
        for (Agent agent : getAgents()) {
            agent.getRule().apply(this, agent);
        }
    }

    public void move(Agent agent, MovementDirection2D direction) {
        GridPosition2D position = agent.getPosition();
        int nextX = boundaryPolicy.resolve(position.getGridX() + direction.deltaX(), width);
        int nextY = boundaryPolicy.resolve(position.getGridY() + direction.deltaY(), height);
        agent.setGridPosition(nextX, nextY);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public int getDimensions() {
        return 2;
    }

    @Override
    public int getExtent(int axis) {
        return switch (axis) {
            case 0 -> width;
            case 1 -> height;
            default -> throw new IllegalArgumentException("Axis must be 0 (x) or 1 (y).");
        };
    }
}
