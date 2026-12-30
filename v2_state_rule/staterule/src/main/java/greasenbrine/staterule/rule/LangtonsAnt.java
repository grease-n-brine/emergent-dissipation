package greasenbrine.staterule.rule;

import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;
import greasenbrine.staterule.structures.cell.CellState;
import greasenbrine.staterule.structures.position.GridPosition2D;

public final class LangtonsAnt implements Rule {
    @Override
    public void apply(DiscreteWorld2D world, Agent agent) {
        GridPosition2D position = agent.getPosition();
        Cell2D cell = world.cellAt(position.getGridX(), position.getGridY());

        if (cell.isDisabled()) {
            cell.setState(CellState.ACTIVATED);
            agent.turnRight();
        } else {
            cell.setState(CellState.DISABLED);
            agent.turnLeft();
        }
        world.move(agent, agent.getDirection());
    }
}
