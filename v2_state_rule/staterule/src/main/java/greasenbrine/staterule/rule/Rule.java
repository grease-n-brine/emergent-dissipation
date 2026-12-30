package greasenbrine.staterule.rule;

import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;

@FunctionalInterface
public interface Rule {
    void apply(DiscreteWorld2D world, Agent agent);
}
