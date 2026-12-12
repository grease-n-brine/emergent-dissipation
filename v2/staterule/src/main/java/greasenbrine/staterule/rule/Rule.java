package greasenbrine.staterule.rule;

import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.CellState;

@FunctionalInterface
public interface Rule extends greasenbrine.shared.structures.rule.Rule {
    RuleOutcome apply(Agent agent, CellState state, double magnitude);
}
