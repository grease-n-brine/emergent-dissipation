package greasenbrine.staterule.rule;

import java.util.List;
import java.util.Objects;

import greasenbrine.staterule.motion.MovementAction2D;
import greasenbrine.staterule.structures.cell.CellState;

public final class RuleLibrary {
    private RuleLibrary() {
    }

    public static List<Rule> langton() {
        return table(
                CellState.ACTIVATED,
                MovementAction2D.TURN_RIGHT_AND_FORWARD,
                CellState.DISABLED,
                MovementAction2D.TURN_LEFT_AND_FORWARD);
    }

    public static List<Rule> table(
            CellState writeOnDisabled,
            MovementAction2D actionOnDisabled,
            CellState writeOnActivated,
            MovementAction2D actionOnActivated) {
        Rule responseOnDisabled = createResponse(
                CellState.DISABLED,
                writeOnDisabled,
                actionOnDisabled);
        Rule responseOnActivated = createResponse(
                CellState.ACTIVATED,
                writeOnActivated,
                actionOnActivated);

        return List.of(responseOnDisabled, responseOnActivated);
    }

    private static Rule createResponse(
            CellState when,
            CellState write,
            MovementAction2D action) {
        Objects.requireNonNull(when, "when");
        Objects.requireNonNull(write, "write");
        Objects.requireNonNull(action, "action");

        return (agent, cell) -> {
            if (!cell.hasState(when)) {
                return RuleOutcome.none();
            }

            return RuleOutcome.transition(
                    null,
                    action,
                    write,
                    cell.getMagnitude());
        };
    }
}
