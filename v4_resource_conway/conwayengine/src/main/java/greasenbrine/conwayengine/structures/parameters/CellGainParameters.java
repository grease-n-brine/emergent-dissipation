package greasenbrine.conwayengine.structures.parameters;

public record CellGainParameters(double maintenance, double birthGainFactor) {
    public CellGainParameters {
        if (!Double.isFinite(maintenance) || maintenance <= 0.0) {
            throw new IllegalArgumentException("maintenance must be finite and positive");
        }
        if (!Double.isFinite(birthGainFactor) || birthGainFactor < 1.0) {
            throw new IllegalArgumentException("birthGainFactor must be finite and at least 1");
        }
        if (!Double.isFinite(maintenance * birthGainFactor)) {
            throw new IllegalArgumentException("birth threshold must be finite");
        }
    }
}
