package greasenbrine.briansbrain.rule;

import java.util.Objects;

import greasenbrine.briansbrain.structures.cell.CellState;

public final class BriansBrainRule {
    public static final int FIRING_NEIGHBORS_TO_FIRE = 2;

    private BriansBrainRule() {
    }

    public static CellState next(CellState state, int firingNeighbors) {
        Objects.requireNonNull(state, "state");
        return switch (state) {
            case READY -> firingNeighbors == FIRING_NEIGHBORS_TO_FIRE
                    ? CellState.FIRING
                    : CellState.READY;
            case FIRING -> CellState.REFRACTORY;
            case REFRACTORY -> CellState.READY;
        };
    }
}
