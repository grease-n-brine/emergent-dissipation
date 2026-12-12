package greasenbrine.staterule.rule;

import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.CellState;

@FunctionalInterface
public interface ClassRule extends Rule {
    void applyForState(Agent agent, RuleContext context, CellState state);

    @Override
    default void apply(Agent agent, RuleContext context) {
        CellState state = context.getStateAt(agent.getPosition());
        if (state != null) {
            applyForState(agent, context, state);
        }
    }
}
