package greasenbrine.staterule.rule;

import greasenbrine.staterule.motion.MovementAction2D;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.structures.cell.CellState;

public record RuleOutcome(
        MovementDirection2D direction,
        MovementAction2D action,
        CellState state,
        Double magnitude) {

    public RuleOutcome {
        if (magnitude != null && !Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Magnitude must be finite.");
        }
    }

    public static RuleOutcome none() {
        return new RuleOutcome(null, null, null, null);
    }

    public static RuleOutcome transition(
            MovementDirection2D direction,
            MovementAction2D action,
            CellState state,
            double magnitude) {
        return new RuleOutcome(direction, action, state, magnitude);
    }

    public boolean hasEffect() {
        return direction != null || action != null || state != null || magnitude != null;
    }
}
