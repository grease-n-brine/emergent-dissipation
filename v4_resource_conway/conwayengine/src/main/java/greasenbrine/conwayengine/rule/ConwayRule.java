package greasenbrine.conwayengine.rule;

public final class ConwayRule {
    public static final ConwayRule CONWAY = new ConwayRule();

    private ConwayRule() {
    }

    /**
     * The B3/S23 rule. A live cell stays with two or three neighbors, a dead one is born with three.
     *
     * @param alive whether the cell is alive now
     * @param neighbors live neighbors, 0 to 8
     * @return whether the cell is alive next generation
     * @throws IllegalArgumentException if the neighbor count is out of range
     */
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
