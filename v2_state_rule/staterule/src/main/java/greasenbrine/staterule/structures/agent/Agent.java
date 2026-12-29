package greasenbrine.staterule.structures.agent;

import java.util.List;
import java.util.Objects;

import greasenbrine.shared.structures.Entity;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class Agent implements Entity {
    private final long id;
    private GridPosition2D position;
    private MovementDirection2D direction;
    private final List<Rule> rules;

    public Agent(
            long id,
            int x,
            int y,
            MovementDirection2D direction,
            Rule... rules) {
        this.id = id;
        this.position = new GridPosition2D(x, y);
        this.direction = Objects.requireNonNull(direction, "direction");
        this.rules = List.of(rules);
    }

    @Override
    public long getId() {
        return id;
    }

    @Override
    public GridPosition2D getPosition() {
        return position;
    }

    public MovementDirection2D getDirection() {
        return direction;
    }

    public void setDirection(MovementDirection2D direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
    }

    public void turnLeft() {
        setDirection(direction.turnLeft());
    }

    public void turnRight() {
        setDirection(direction.turnRight());
    }

    public void turnOpposite() {
        setDirection(direction.opposite());
    }

    public void moveForward() {
        switch (this.direction) {
            case NORTH -> position.set(position.getGridX(), position.getGridY() + 1);
            case SOUTH -> position.set(position.getGridX(), position.getGridY() - 1);
            case WEST -> position.set(position.getGridX() - 1, position.getGridY());
            case EAST -> position.set(position.getGridX() + 1, position.getGridY());
        }
    }

    public void moveBackward() {
        switch (this.direction) {
            case NORTH -> position.set(position.getGridX(), position.getGridY() - 1);
            case SOUTH -> position.set(position.getGridX(), position.getGridY() + 1);
            case WEST -> position.set(position.getGridX() + 1, position.getGridY());
            case EAST -> position.set(position.getGridX() - 1, position.getGridY());
        }
    }

    public void moveLeft() {
        switch (this.direction) {
            case NORTH -> position.set(position.getGridX() - 1, position.getGridY());
            case SOUTH -> position.set(position.getGridX() + 1, position.getGridY());
            case WEST -> position.set(position.getGridX(), position.getGridY() - 1);
            case EAST -> position.set(position.getGridX(), position.getGridY() + 1);
        }
    }

    public void moveRight() {
        switch (this.direction) {
            case NORTH -> position.set(position.getGridX() + 1, position.getGridY());
            case SOUTH -> position.set(position.getGridX() - 1, position.getGridY());
            case WEST -> position.set(position.getGridX(), position.getGridY() + 1);
            case EAST -> position.set(position.getGridX(), position.getGridY() - 1);
        }
    }

    public void setGridPosition(int x, int y) {
        position.set(x, y);
    }

    public List<Rule> getRules() {
        return rules;
    }

    public void setPosition(GridPosition2D position) {
        this.position = position;
    }
}
