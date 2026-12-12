package greasenbrine.staterule.rule;

import greasenbrine.shared.structures.rule.Rule;
import greasenbrine.staterule.structures.agent.Agent;

@FunctionalInterface
public interface MagniRule extends Rule {
    void apply(Agent agent, double magnitude);
}
