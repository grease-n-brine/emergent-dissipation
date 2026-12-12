package greasenbrine.staterule.structures.agent;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import greasenbrine.shared.structures.rule.Rule;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.motion.MovementVector;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.cell.CellState;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class RuleAgent implements Agent {
    private final long id;
    private final GridPosition2D position;
    private MovementVector movement;
    private final List<Rule> rules;

    public RuleAgent(long id, int x, int y, MovementDirection2D direction, Rule... rules) {
        this(id, x, y, (MovementVector) direction, rules);
    }

    public RuleAgent(long id, int x, int y, MovementVector movement, Rule... rules) {
        this.id = id;
        this.position = new GridPosition2D(x, y);
        this.movement = movement;
        this.rules = new ArrayList<>();
        for (Rule rule : rules) {
            addRule(rule);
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

    @Override
    public MovementVector getMovement() {
        return movement;
    }

    @Override
    public void setMovement(MovementVector movement) {
        this.movement = movement;
    }

    @Override
    public void setGridPosition(int x, int y) {
        position.set(x, y);
    }

    public void turnLeft() {
        MovementVector movement = getMovement();
        if (movement instanceof MovementDirection2D direction) {
            setMovement(direction.turnLeft());
        }
    }

    public void turnRight() {
        MovementVector movement = getMovement();
        if (movement instanceof MovementDirection2D direction) {
            setMovement(direction.turnRight());
        }
    }

    public void addRule(Rule rule) {
        rules.add(Objects.requireNonNull(rule, "rule"));
    }

    public List<Rule> getRules() {
        return List.copyOf(rules);
    }

    public void updateCellState(DiscreteWorld2D world, CellState state) {
        GridPosition2D current = getPosition();
        Cell2D cell = world.cellAt(current.getGridX(), current.getGridY());
        cell.setState(state);
    }

    public void updateCell(DiscreteWorld2D world, CellState state, double value) {
        GridPosition2D current = getPosition();
        Cell2D cell = world.cellAt(current.getGridX(), current.getGridY());
        cell.setState(state);
        cell.setValue(value);
    }
}
