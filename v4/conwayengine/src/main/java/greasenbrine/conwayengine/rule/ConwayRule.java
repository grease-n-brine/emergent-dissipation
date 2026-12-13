package greasenbrine.conwayengine.rule;

public final class ConwayRule {
    public static final ConwayRule CONWAY = new ConwayRule();

    private ConwayRule() {
    }

    public boolean next(boolean alive, int neighbors) {
        if (neighbors < 0 || neighbors > 8) {
            throw new IllegalArgumentException("Neighbor count must be between 0 and 8.");
        }

        if (alive) {
            return neighbors == 2 || neighbors == 3;
        }

        return neighbors == 3;
    }
}
