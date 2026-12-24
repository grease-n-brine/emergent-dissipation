package greasenbrine.affinitybias.simulation;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.structures.entity.Family;
import greasenbrine.affinitybias.structures.entity.Node;

class NodeSimulationTest {
    private final NodeSimulation sim = new NodeSimulation(new ExperimentConfig("test", 3, 42,
            100, 100, 10, 30, 2, 1, 0.5, 0));

    @ParameterizedTest
    @CsvSource({"5,TEAL,1,-1", "10,CORAL,1,0", "15,CORAL,0.5,0.9", "15,TEAL,0.5,-0.8",
                "25,CORAL,0.5,-0.5", "25,TEAL,0.5,0.75", "20,VIOLET,1,0", "15,VIOLET,1,0.8",
                "15,GOLD,0,-0.1", "30,BLUE,1,0", "31,CORAL,1,0"})
    void pairImpulse(double distance, Family family, double affinityBias, double expected) {
        var next = sim.step(List.of(new Node(40, 50, 0, 0, affinityBias, Family.CORAL),
                new Node(40 + distance, 50, 0, 0, affinityBias, family)));
        assertEquals(40 + expected, next.get(0).x(), 1e-12);
        assertEquals(40 + distance - expected, next.get(1).x(), 1e-12);
    }

    @Test void chainDoesNotTransmitForcesAcrossCutoffWithinATick() {
        Node a = new Node(10, 50, 0, 0, 1, Family.GOLD), b = new Node(25, 50, 0, 0, 1, Family.GOLD);
        var chain = sim.step(List.of(a, b, new Node(40, 50, 0, 0, 1, Family.GOLD)));
        assertEquals(sim.step(List.of(a, b)).get(0), chain.get(0));
        assertEquals(b, chain.get(1));
    }

    @Test void coincidentNodesSeparateWithoutMovingTheirCenter() {
        Node a = new Node(50, 50, 0, 0, 0.5, Family.LEAF);
        var next = sim.step(List.of(a, a));
        assertEquals(2, Math.hypot(next.get(0).vx(), next.get(0).vy()), 1e-12);
        assertEquals(100, next.get(0).x() + next.get(1).x(), 1e-12);
        assertEquals(100, next.get(0).y() + next.get(1).y(), 1e-12);
    }

    @Test void wallStopsOnlyNormalMotion() {
        assertEquals(new Node(100, 51, 0, 1, 0.3, Family.BLUE), sim.step(List.of(new Node(99, 50, 4, 2, 0.3, Family.BLUE))).get(0));
    }

    @Test void seededResetReplaysMotionIncludingJitter() {
        NodeSimulation defaults = new NodeSimulation(ExperimentConfig.load());
        for (int i = 0; i < 12; i++) defaults.update();
        var first = defaults.getNodes();
        defaults.reset();
        for (int i = 0; i < 12; i++) defaults.update();
        assertEquals(first, defaults.getNodes());
    }
}