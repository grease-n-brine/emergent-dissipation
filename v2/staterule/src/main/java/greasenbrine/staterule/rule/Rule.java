package greasenbrine.staterule.rule;

import greasenbrine.staterule.structures.agent.Agent;

@FunctionalInterface
public interface Rule {
    void apply(Agent agent, RuleContext context);
}
