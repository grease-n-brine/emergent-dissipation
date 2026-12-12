package greasenbrine.staterule.rule;

import greasenbrine.shared.structures.rule.Rule;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.CellState;

@FunctionalInterface
public interface ClassRule extends Rule {
    void apply(Agent agent, CellState state);
}
