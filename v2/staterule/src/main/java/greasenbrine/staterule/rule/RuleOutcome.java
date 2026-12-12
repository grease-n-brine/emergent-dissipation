package greasenbrine.staterule.rule;

import java.util.Objects;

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

    public static RuleOutcome point(MovementDirection2D direction) {
        return new RuleOutcome(
                Objects.requireNonNull(direction, "direction"),
                null,
                null,
                null);
    }

    public static RuleOutcome stay() {
        return new RuleOutcome(null, MovementAction2D.STAY, null, null);
    }

    public static RuleOutcome turnLeft() {
        return new RuleOutcome(null, MovementAction2D.TURN_LEFT, null, null);
    }

    public static RuleOutcome turnRight() {
        return new RuleOutcome(null, MovementAction2D.TURN_RIGHT, null, null);
    }

    public static RuleOutcome forward() {
        return new RuleOutcome(null, MovementAction2D.FORWARD, null, null);
    }

    public static RuleOutcome backward() {
        return new RuleOutcome(null, MovementAction2D.BACKWARD, null, null);
    }

    public static RuleOutcome turnLeftAndForward() {
        return new RuleOutcome(
                null,
                MovementAction2D.TURN_LEFT_AND_FORWARD,
                null,
                null);
    }

    public static RuleOutcome turnRightAndForward() {
        return new RuleOutcome(
                null,
                MovementAction2D.TURN_RIGHT_AND_FORWARD,
                null,
                null);
    }

    public static RuleOutcome updateState(CellState state) {
        return new RuleOutcome(
                null,
                null,
                Objects.requireNonNull(state, "state"),
                null);
    }

    public static RuleOutcome updateMagnitude(double magnitude) {
        if (!Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Magnitude must be finite.");
        }
        return new RuleOutcome(null, null, null, magnitude);
    }

    public static RuleOutcome update(
            CellState state,
            double magnitude) {
        if (!Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Magnitude must be finite.");
        }
        return new RuleOutcome(
                null,
                null,
                Objects.requireNonNull(state, "state"),
                magnitude);
    }

    public static RuleOutcome moveAndUpdate(
            MovementAction2D action,
            CellState state,
            double magnitude) {
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(state, "state");
        if (!Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Magnitude must be finite.");
        }
        return new RuleOutcome(null, action, state, magnitude);
    }

    public static RuleOutcome pointAndMove(
            MovementDirection2D direction,
            MovementAction2D action) {
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(action, "action");
        return new RuleOutcome(direction, action, null, null);
    }

    public boolean hasDirectionChange() {
        return direction != null;
    }

    public boolean hasMovement() {
        return action != null;
    }

    public boolean hasStateChange() {
        return state != null;
    }

    public boolean hasMagnitudeChange() {
        return magnitude != null;
    }

    public boolean hasEffect() {
        return hasDirectionChange()
                || hasMovement()
                || hasStateChange()
                || hasMagnitudeChange();
    }
}
