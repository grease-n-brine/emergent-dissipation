package greasenbrine.affinitybias.config;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import greasenbrine.affinitybias.simulation.NodeSimulation;

class AffinityParametersTest {
    @Test
    void testFamilyDistance() {
        AffinityParameters parameters = new AffinityParameters(
                0.35,
                List.of(new InteractionFamily(0), new InteractionFamily(1), new InteractionFamily(2), new InteractionFamily(3)),
                List.of(10.0, 20.0, 30.0),
                List.of(-10.0, -20.0, -30.0));

        assertEquals(10.0, parameters.innerCoefficient(0, 0), 0.0);
        assertEquals(20.0, parameters.innerCoefficient(0, 1), 0.0);
        assertEquals(20.0, parameters.innerCoefficient(0, 3), 0.0);
        assertEquals(30.0, parameters.innerCoefficient(0, 2), 0.0);
        assertEquals(-30.0, parameters.outerCoefficient(1, 3), 0.0);
    }

    @Test
    void testSeededAffinityBias() {
        List<InteractionFamily> families = List.of(
                new InteractionFamily(0),
                new InteractionFamily(1),
                new InteractionFamily(2),
                new InteractionFamily(3),
                new InteractionFamily(4),
                new InteractionFamily(5));
        AffinityParameters affinities = new AffinityParameters(
                0.5,
                families,
                List.of(0.9, 0.35, -0.65, -0.8),
                List.of(-0.5, 0.2, -0.35, 0.75));
        ExperimentConfig config = new ExperimentConfig(
                "Test", 100, 5, 100, 100,
                12, 50, 1, 0.1, 0.95, 0.3,
                affinities);

        NodeSimulation simulation = new NodeSimulation(config, true);
        long highBiasCount = simulation.getNodes().stream()
                .filter(node -> node.affinityBias() > 0.6)
                .count();

        assertEquals(66, highBiasCount);
    }
}
