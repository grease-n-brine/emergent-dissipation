package greasenbrine.conwayengine.structures;

import java.util.Objects;

import greasenbrine.shared.structures.Entity;

/**
 * Represents the state of a cell in the Conway Engine simulation.
 * Contains the cell's current state and substrate energy.
 * M0 model includes substrate energy for cell maintenance and growth.
 * @param cellState the current state of the cell, either alive or dead
 * @param substrateEnergy the residing energy of the cell
 */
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
