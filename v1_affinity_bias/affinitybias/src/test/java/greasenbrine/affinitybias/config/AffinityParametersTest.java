package greasenbrine.affinitybias.config;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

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
}
