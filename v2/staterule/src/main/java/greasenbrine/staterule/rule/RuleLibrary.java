package greasenbrine.staterule.rule;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import greasenbrine.staterule.motion.MovementAction2D;
import greasenbrine.staterule.structures.cell.CellState;

public final class RuleLibrary {
    private RuleLibrary() {
    }

    public static List<Rule> langton() {
        return table(
                CellState.ACTIVATED, MovementAction2D.TURN_RIGHT_AND_FORWARD,
                CellState.DISABLED, MovementAction2D.TURN_LEFT_AND_FORWARD);
    }

    public static List<Rule> mirroredLangton() {
        return table(
                CellState.ACTIVATED, MovementAction2D.TURN_LEFT_AND_FORWARD,
                CellState.DISABLED, MovementAction2D.TURN_RIGHT_AND_FORWARD);
    }

    public static List<Rule> builder() {
        return table(
                CellState.ACTIVATED, MovementAction2D.TURN_RIGHT_AND_FORWARD,
                CellState.ACTIVATED, MovementAction2D.FORWARD);
    }

    public static List<Rule> eraser() {
        return table(
                CellState.DISABLED, MovementAction2D.FORWARD,
                CellState.DISABLED, MovementAction2D.TURN_LEFT_AND_FORWARD);
    }

    public static List<Rule> table(
            CellState writeOnDisabled,
            MovementAction2D actionOnDisabled,
            CellState writeOnActivated,
            MovementAction2D actionOnActivated) {
        return List.of(
                respond(CellState.DISABLED, writeOnDisabled, actionOnDisabled),
                respond(CellState.ACTIVATED, writeOnActivated, actionOnActivated));
    }

    public static List<Rule> turmite(String turns) {
        Objects.requireNonNull(turns, "turns");
        String sequence = turns.trim().toUpperCase(Locale.ROOT);
        if (sequence.length() < 2 || !sequence.matches("[LRNU]+")) {
            throw new IllegalArgumentException(
                    "Turmite turns must be at least two of L, R, N, U: " + turns);
        }
        int colors = sequence.length();
        Rule rule = (agent, cell) -> {
            int color = Math.floorMod((int) cell.getMagnitude(), colors);
            int nextColor = (color + 1) % colors;
            CellState state = nextColor == 0 ? CellState.DISABLED : CellState.ACTIVATED;
            return switch (sequence.charAt(color)) {
                case 'L' -> RuleOutcome.moveAndUpdate(
                        MovementAction2D.TURN_LEFT_AND_FORWARD, state, nextColor);
                case 'R' -> RuleOutcome.moveAndUpdate(
                        MovementAction2D.TURN_RIGHT_AND_FORWARD, state, nextColor);
                case 'N' -> RuleOutcome.moveAndUpdate(
                        MovementAction2D.FORWARD, state, nextColor);
                default -> new RuleOutcome(
                        agent.getDirection().opposite(),
                        MovementAction2D.FORWARD,
                        state,
                        (double) nextColor);
            };
        };
        return List.of(rule);
    }

    private static Rule respond(CellState when, CellState write, MovementAction2D action) {
        Objects.requireNonNull(when, "when");
        Objects.requireNonNull(write, "write");
        Objects.requireNonNull(action, "action");
        return (agent, cell) -> cell.hasState(when)
                ? RuleOutcome.moveAndUpdate(action, write, cell.getMagnitude())
                : RuleOutcome.none();
    }
}
