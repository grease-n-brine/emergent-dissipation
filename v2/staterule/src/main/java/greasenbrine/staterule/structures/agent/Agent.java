package greasenbrine.staterule.structures.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import greasenbrine.shared.structures.Entity;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class Agent implements Entity {
    private final long id;
    private final GridPosition2D position;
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
        this.rules = new ArrayList<>();

        for (Rule rule : rules) {
            this.rules.add(Objects.requireNonNull(rule, "rule"));
        }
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

    public void setGridPosition(int x, int y) {
        position.set(x, y);
    }

    public GridPosition2D getForwardPosition() {
        return getPositionAt(direction);
    }

    public GridPosition2D getBackwardPosition() {
        return getPositionAt(direction.opposite());
    }

    public GridPosition2D getLeftPosition() {
        return getPositionAt(direction.turnLeft());
    }

    public GridPosition2D getRightPosition() {
        return getPositionAt(direction.turnRight());
    }

    private GridPosition2D getPositionAt(MovementDirection2D targetDirection) {
        int x = position.getGridX() + targetDirection.deltaX();
        int y = position.getGridY() + targetDirection.deltaY();
        return new GridPosition2D(x, y);
    }

    public void addRule(Rule rule) {
        rules.add(Objects.requireNonNull(rule, "rule"));
    }

    public void addRules(Rule... rules) {
        for (Rule rule : rules) {
            addRule(rule);
        }
    }

    public boolean removeRule(Rule rule) {
        return rules.remove(rule);
    }

    public void clearRules() {
        rules.clear();
    }

    public List<Rule> getRules() {
        return List.copyOf(rules);
    }
}
