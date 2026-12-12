package greasenbrine.staterule.simulation.world;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import greasenbrine.shared.structures.Grid;
import greasenbrine.shared.structures.Position;
import greasenbrine.staterule.motion.MovementDynamics2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.rule.RuleContext;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.agent.RuleAgent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.cell.CellState;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class DiscreteWorld2D implements Grid<Agent>, RuleContext {
    private final int width;
    private final int height;
    private final double cellSize;
    private final Cell2D[][] cells;
    private final Map<Long, Agent> agents;

    public DiscreteWorld2D(int width, int height) {
        this(width, height, 1.0);
    }

    public DiscreteWorld2D(int width, int height, double cellSize) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        if (cellSize <= 0) {
            throw new IllegalArgumentException("Cell size must be positive.");
        }
        this.width = width;
        this.height = height;
        this.cellSize = cellSize;
        this.cells = new Cell2D[height][width];
        this.agents = new LinkedHashMap<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = new Cell2D(x, y);
            }
        }
    }

    public Cell2D cellAt(int x, int y) {
        if (!isInBounds(x, y)) {
            throw new IndexOutOfBoundsException("Cell is outside world bounds.");
        }
        return cells[y][x];
    }

    @Override
    public boolean hasStateAt(Position position, CellState state) {
        if (!(position instanceof GridPosition2D gridPosition)) {
            return false;
        }
        return cellAt(gridPosition.getGridX(), gridPosition.getGridY()).hasState(state);
    }

    public void addAgent(Agent agent) {
        agents.put(agent.getId(), agent);
    }

    public Agent removeAgent(long id) {
        return agents.remove(id);
    }

    public Collection<Agent> getAgents() {
        return List.copyOf(agents.values());
    }

    public void step(MovementDynamics2D dynamics) {
        List<Agent> orderedAgents = new ArrayList<>(agents.values());
        for (Agent agent : orderedAgents) {
            agent.update();
            if (agent instanceof RuleAgent ruleAgent) {
                for (Rule rule : ruleAgent.getRules()) {
                    rule.apply(ruleAgent, this);
                }
            }
            GridPosition2D next = dynamics.nextPosition(agent, width, height);
            agent.setGridPosition(next.getGridX(), next.getGridY());
        }
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getCellSize() {
        return cellSize;
    }

    public int getColumnCount() {
        return width;
    }

    public int getRowCount() {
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

    private boolean isInBounds(int x, int y) {
        return contains(x, y);
    }
}
