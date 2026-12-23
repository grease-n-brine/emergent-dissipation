package greasenbrine.nonequilibrium.structures.entity;

public enum Polarity {
    POSITIVE,
    NEGATIVE,
    NEUTRAL;

    public int sign() {
        return switch (this) {
            case POSITIVE -> 1;
            case NEGATIVE -> -1;
            case NEUTRAL -> 0;
        };
    }

    public boolean attracts(Polarity other) {
        if (this == NEUTRAL || other == NEUTRAL) {
            return false;
        }
        return this.sign() != other.sign();
    }
}