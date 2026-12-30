package greasenbrine.staterule.simulation.world;

import static org.junit.jupiter.api.Assertions.assertEquals;

import greasenbrine.staterule.structures.agent.Agent;

class DiscreteWorld2DTest {
    public static void assertPosition(Agent agent, int x, int y) {
        assertEquals(x, agent.getPosition().getGridX());
        assertEquals(y, agent.getPosition().getGridY());
    }
}
