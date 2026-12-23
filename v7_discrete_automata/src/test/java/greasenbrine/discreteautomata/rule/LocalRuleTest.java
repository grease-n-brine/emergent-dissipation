package greasenbrine.discreteautomata.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LocalRuleTest {
    @Test
    void conwayUsesThreeNeighborsForBirthAndTwoOrThreeForSurvival() {
        LocalRule rule = AutomatonModel.CONWAY.getRule();

        assertEquals("B3/S23", rule.toNotation());
        assertTrue(rule.next(false, 3));
        assertFalse(rule.next(false, 2));
        assertTrue(rule.next(true, 2));
        assertTrue(rule.next(true, 3));
        assertFalse(rule.next(true, 4));
    }
}