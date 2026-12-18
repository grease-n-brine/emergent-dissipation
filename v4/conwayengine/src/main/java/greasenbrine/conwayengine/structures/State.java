package greasenbrine.conwayengine.structures;

import java.util.Objects;

import greasenbrine.shared.structures.Entity;

public record State(CellState cellState, double substrateEnergy) implements Entity {
    public State {
        Objects.requireNonNull(cellState, "cellState");
        if (!Double.isFinite(substrateEnergy) || substrateEnergy < 0.0) {
            throw new IllegalArgumentException("substrateEnergy must be finite and non-negative");
        }
    }

    public CellState getCellState() {
        return cellState;
    }

    public double getSubstrateEnergy() {
        return substrateEnergy;
    }
}
