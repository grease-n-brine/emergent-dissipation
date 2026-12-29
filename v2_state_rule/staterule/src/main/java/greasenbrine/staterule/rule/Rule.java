package greasenbrine.staterule.rule;

import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell2D;

@FunctionalInterface
public interface Rule {
    RuleOutcome apply(Agent agent, Cell2D cell);
}
