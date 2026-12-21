package greasenbrine.staterule.simulation.world;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import greasenbrine.shared.structures.StateSpace;
import greasenbrine.staterule.motion.BoundaryPolicy2D;
import greasenbrine.staterule.motion.MovementAction2D;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.rule.RuleOutcome;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class DiscreteWorld2D implements StateSpace<Agent> {
    private final int width;
    private final int height;
    private final double cellSize;
    private final BoundaryPolicy2D boundaryPolicy;
    private final Cell2D[][] cells;
    private final Map<Long, Agent> agents;

    public DiscreteWorld2D(int width, int height) {
        this(width, height, 1.0, BoundaryPolicy2D.CLAMP);
    }

    public DiscreteWorld2D(int width, int height, double cellSize) {
        this(width, height, cellSize, BoundaryPolicy2D.CLAMP);
    }

    public DiscreteWorld2D(int width, int height, BoundaryPolicy2D boundaryPolicy) {
        this(width, height, 1.0, boundaryPolicy);
    }

    public DiscreteWorld2D(
            int width,
            int height,
            double cellSize,
            BoundaryPolicy2D boundaryPolicy) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        if (cellSize <= 0) {
            throw new IllegalArgumentException("Cell size must be positive.");
        }
        this.width = width;
        this.height = height;
        this.cellSize = cellSize;
        this.boundaryPolicy = Objects.requireNonNull(boundaryPolicy, "boundaryPolicy");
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
        agents.put(agent.getId(), agent);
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
            agent.update();
            applyRules(agent);
        }
    }

    private void applyRules(Agent agent) {
        GridPosition2D position = agent.getPosition();
        Cell2D cell = cellAt(position.getGridX(), position.getGridY());

        for (Rule rule : agent.getRules()) {
            RuleOutcome outcome = rule.apply(agent, cell);
            if (outcome == null) {
                throw new IllegalStateException("A rule returned no outcome.");
            }
            if (!outcome.hasEffect()) {
                continue;
            }
            if (outcome.hasDirectionChange()) {
                agent.setDirection(outcome.direction());
            }
            if (outcome.hasStateChange()) {
                cell.setState(outcome.state());
            }
            if (outcome.hasMagnitudeChange()) {
                cell.setMagnitude(outcome.magnitude());
            }
            if (outcome.hasMovement()) {
                applyMovement(agent, outcome.action());
            }
            break;
        }
    }

    private void applyMovement(Agent agent, MovementAction2D action) {
        MovementDirection2D direction = agent.getDirection();
        switch (action) {
            case STAY -> { }
            case TURN_LEFT -> agent.setDirection(direction.turnLeft());
            case TURN_RIGHT -> agent.setDirection(direction.turnRight());
            case FORWARD -> move(agent, direction);
            case BACKWARD -> move(agent, direction.opposite());
            case TURN_LEFT_AND_FORWARD -> {
                MovementDirection2D left = direction.turnLeft();
                agent.setDirection(left);
                move(agent, left);
            }
            case TURN_RIGHT_AND_FORWARD -> {
                MovementDirection2D right = direction.turnRight();
                agent.setDirection(right);
                move(agent, right);
            }
        }
    }

    private void move(Agent agent, MovementDirection2D direction) {
        GridPosition2D position = agent.getPosition();
        int nextX = position.getGridX() + direction.deltaX();
        int nextY = position.getGridY() + direction.deltaY();
        if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
            nextX = wrap(nextX, width);
            nextY = wrap(nextY, height);
        } else {
            nextX = clamp(nextX, 0, width - 1);
            nextY = clamp(nextY, 0, height - 1);
        }
        agent.setGridPosition(nextX, nextY);
    }

    private int wrap(int value, int upperExclusive) {
        int wrapped = value % upperExclusive;
        return wrapped < 0 ? wrapped + upperExclusive : wrapped;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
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
}
