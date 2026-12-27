package greasenbrine.affinitybias.simulation;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import greasenbrine.affinitybias.config.AffinityParameters;
import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.rule.InteractionMatrix;
import greasenbrine.affinitybias.structures.entity.Node;

class NodeSimulationTest {
    private final NodeSimulation sim = new NodeSimulation(new ExperimentConfig("test", 3, 42,
            100, 100, 10, 30, 2, 1, 0.5, 0, AffinityParameters.defaults(), 5));

    @Test void chainDoesNotTransmitForcesAcrossCutoffWithinATick() {
        Node a = new Node(10, 50, 0, 0, 1, 0), b = new Node(25, 50, 0, 0, 1, 0);
        var chain = sim.step(List.of(a, b, new Node(40, 50, 0, 0, 1, 0)));
        assertEquals(sim.step(List.of(a, b)).get(0), chain.get(0));
        assertEquals(b, chain.get(1));
    }

    @Test void coincidentNodesSeparateWithoutMovingTheirCenter() {
        Node a = new Node(50, 50, 0, 0, 0.5, 2);
        var next = sim.step(List.of(a, a));
        assertEquals(2, Math.hypot(next.get(0).vx(), next.get(0).vy()), 1e-12);
        assertEquals(100, next.get(0).x() + next.get(1).x(), 1e-12);
        assertEquals(100, next.get(0).y() + next.get(1).y(), 1e-12);
    }

    @Test void wallStopsOnlyNormalMotion() {
        assertEquals(new Node(100, 51, 0, 1, 0.3, 3), sim.step(List.of(new Node(99, 50, 4, 2, 0.3, 3))).get(0));
    }

    @Test void seededResetReplaysMotionIncludingJitter() {
        NodeSimulation defaults = new NodeSimulation(ExperimentConfig.load());
        for (int i = 0; i < 12; i++) defaults.update();
        var first = defaults.getNodes();
        defaults.reset();
        for (int i = 0; i < 12; i++) defaults.update();
        assertEquals(first, defaults.getNodes());
    }

    @Test void sixTypesWithoutVariationReproduceTheDriveValues() {
        InteractionMatrix matrix = new InteractionMatrix(parameters(6, 0));
        double[] inner = {0.90, 0.35, -0.65, -0.80, -0.65, 0.35};
        double[] outer = {-0.50, 0.20, -0.35, 0.75, -0.35, 0.20};
        for (int type = 0; type < 6; type++) {
            assertEquals(inner[type], matrix.coefficient(0, type, true), 1e-12);
            assertEquals(outer[type], matrix.coefficient(0, type, false), 1e-12);
        }
        assertEquals(0.90, new InteractionMatrix(parameters(1, 0)).coefficient(0, 0, true), 1e-12);
    }

    @Test void generatedVectorsAreSymmetricAndRepeatable() {
        InteractionMatrix first = new InteractionMatrix(parameters(20, 0.5));
        InteractionMatrix second = new InteractionMatrix(parameters(20, 0.5));
        for (int p = 0; p < 20; p++) {
            for (int q = 0; q < 20; q++) {
                assertEquals(first.coefficient(p, q, true), first.coefficient(q, p, true));
                assertEquals(first.coefficient(p, q, false), first.coefficient(q, p, false));
                assertEquals(first.coefficient(p, q, true), second.coefficient(p, q, true));
                assertEquals(first.coefficient(p, q, false), second.coefficient(p, q, false));
            }
        }
    }

    @Test void typeCountOutsideOneToTwentyIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> parameters(0, 0));
        assertThrows(IllegalArgumentException.class, () -> parameters(21, 0));
    }

    @Test void overridesApplyBothWaysWithoutShiftingOtherCoefficients() {
        InteractionMatrix generated = new InteractionMatrix(parameters(6, 0.5));
        InteractionMatrix edited = new InteractionMatrix(parameters(6, 0.5, Map.of("inner_3_0", 0.125)));
        assertEquals(0.125, edited.coefficient(0, 3, true));
        assertEquals(0.125, edited.coefficient(3, 0, true));
        assertEquals(generated.coefficient(0, 3, false), edited.coefficient(0, 3, false));
        assertEquals(generated.coefficient(4, 5, true), edited.coefficient(4, 5, true));
    }

    private static AffinityParameters parameters(int typeCount, double variation) {
        return parameters(typeCount, variation, Map.of());
    }

    private static AffinityParameters parameters(int typeCount, double variation, Map<String, Double> overrides) {
        return new AffinityParameters(0.45, 0.90, 0.35, -0.65, -0.80,
                -0.50, 0.20, -0.35, 0.75, typeCount, variation, 5, overrides);
    }
}