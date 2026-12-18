package greasenbrine.conwayengine.structures;

public record State(CellState cellState, double substrateEnergy) {
    public State {
        if (substrateEnergy < 0) {
            throw new IllegalArgumentException("substrateEnergy must be non-negative");
        }
        if (cellState == null) {
            throw new IllegalArgumentException("cellState must not be null");
        }
    }
}
