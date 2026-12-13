package greasenbrine.briansbrain.simulation.world;

import java.util.Arrays;
import java.util.Objects;
import java.util.SplittableRandom;

import greasenbrine.briansbrain.rule.BriansBrainRule;
import greasenbrine.briansbrain.structures.cell.CellState;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.StateSpace;

public class BrainWorld2D implements StateSpace<Entity> {
    private final int width;
    private final int height;
    private final BoundaryPolicy2D boundaryPolicy;
    private CellState[] current;
    private CellState[] next;
    private long generation;

    public BrainWorld2D(int width, int height, BoundaryPolicy2D boundaryPolicy) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.boundaryPolicy = Objects.requireNonNull(boundaryPolicy, "boundaryPolicy");
        this.current = new CellState[width * height];
        this.next = new CellState[width * height];
        Arrays.fill(current, CellState.READY);
    }

    public void step() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = index(x, y);
                next[index] = BriansBrainRule.next(current[index], countFiringNeighbors(x, y));
            }
        }
        CellState[] previous = current;
        current = next;
        next = previous;
        generation++;
    }

    public void clear() {
        Arrays.fill(current, CellState.READY);
        generation = 0;
    }

    public void randomize(long seed, double density) {
        SplittableRandom random = new SplittableRandom(seed);
        for (int index = 0; index < current.length; index++) {
            current[index] = random.nextDouble() < density
                    ? CellState.FIRING
                    : CellState.READY;
        }
        generation = 0;
    }

    public CellState getState(int x, int y) {
        requireInside(x, y);
        return current[index(x, y)];
    }

    public void setState(int x, int y, CellState state) {
        requireInside(x, y);
        current[index(x, y)] = Objects.requireNonNull(state, "state");
    }

    public int count(CellState state) {
        int count = 0;
        for (CellState cell : current) {
            if (cell == state) {
                count++;
            }
        }
        return count;
    }

    public long getGeneration() {
        return generation;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public int getDimensions() {
        return 2;
    }

    @Override
    public int getExtent(int axis) {
        return switch (axis) {
            case 0 -> width;
            case 1 -> height;
            default -> throw new IllegalArgumentException("Axis must be 0 (x) or 1 (y).");
        };
    }

    private int countFiringNeighbors(int x, int y) {
        int firing = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if ((dx != 0 || dy != 0) && isFiringAt(x + dx, y + dy)) {
                    firing++;
                }
            }
        }
        return firing;
    }

    private boolean isFiringAt(int x, int y) {
        if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
            return current[index(Math.floorMod(x, width), Math.floorMod(y, height))]
                    == CellState.FIRING;
        }
        return contains(x, y) && current[index(x, y)] == CellState.FIRING;
    }

    private void requireInside(int x, int y) {
        if (!contains(x, y)) {
            throw new IndexOutOfBoundsException("Cell is outside world bounds.");
        }
    }

    private int index(int x, int y) {
        return y * width + x;
    }
}
