package greasenbrine.staterule.structures.agent;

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

    public RuleAgent(long id, int x, int y, MovementDirection2D direction) {
        this(id, x, y, (MovementVector) direction);
    }

    public RuleAgent(long id, int x, int y, MovementVector movement) {
        this.id = id;
        this.position = new GridPosition2D(x, y);
        this.movement = movement;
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

    public void updateCellState(DiscreteWorld2D world, CellState state) {
        GridPosition2D current = getPosition();
        Cell2D cell = world.cellAt(current.getGridX(), current.getGridY());
        cell.clearToEmpty();
        cell.addState(state);
    }
}
