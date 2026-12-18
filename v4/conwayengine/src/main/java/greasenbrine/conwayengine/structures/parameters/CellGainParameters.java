package greasenbrine.conwayengine.structures.parameters;

public record CellGainParameters(double maintenance, double birthGainFactor) {
    public CellGainParameters {
        if (maintenance <= 0) {
            throw new IllegalArgumentException("maintenance must be non-negative");
        }
        if (birthGainFactor < 0) {
            throw new IllegalArgumentException("birthGainFactor must be non-negative");
        }
    }
}
