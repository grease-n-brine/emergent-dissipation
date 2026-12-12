package greasenbrine.staterule.rule;

import greasenbrine.staterule.structures.agent.Agent;

@FunctionalInterface
public interface Rule<TContext> {
    void apply(Agent<TContext> agent, TContext context);
}
