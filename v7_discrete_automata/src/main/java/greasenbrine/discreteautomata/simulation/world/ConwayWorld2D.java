package greasenbrine.discreteautomata.simulation.world;

import java.util.Arrays;
import java.util.Objects;

import greasenbrine.discreteautomata.rule.ConwayRule;
import greasenbrine.discreteautomata.structures.CellState;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.StateSpace;

public final class ConwayWorld2D implements StateSpace<Entity> {
    private final int width;
    private final int height;
    private final ConwayRule rule;
    private CellState[] current;
    private CellState[] next;
    private long generation;

    public ConwayWorld2D(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.rule = ConwayRule.CONWAY;
        int cellCount = Math.multiplyExact(width, height);
        this.current = new CellState[cellCount];
        this.next = new CellState[cellCount];
        clear();
    }

    public void step() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int cell = index(x, y);
                boolean alive = rule.next(current[cell].isAlive(), countAliveNeighbors(x, y));
                next[cell] = alive ? CellState.ALIVE : CellState.DEAD;
            }
        }
        CellState[] previous = current;
        current = next;
        next = previous;
        generation++;
    }

    public void clear() {
        Arrays.fill(current, CellState.DEAD);
        Arrays.fill(next, CellState.DEAD);
        generation = 0;
    }

    public boolean isAlive(int x, int y) {
        return getState(x, y).isAlive();
    }

    public void setAlive(int x, int y, boolean alive) {
        setState(x, y, alive ? CellState.ALIVE : CellState.DEAD);
    }

    public CellState getState(int x, int y) {
        requireInside(x, y);
        return current[index(x, y)];
    }

    public void setState(int x, int y, CellState state) {
        requireInside(x, y);
        current[index(x, y)] = Objects.requireNonNull(state, "state");
    }

    public int getPopulation() {
        int population = 0;

        for (CellState state : current) {
            if (state.isAlive()) {
                population++;
            }
        }
        return population;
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

    private int countAliveNeighbors(int x, int y) {
        int neighbors = 0;
        
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if ((dx != 0 || dy != 0) && isAliveAt(x + dx, y + dy)) {
                    neighbors++;
                }
            }
        }
        return neighbors;
    }

    private boolean isAliveAt(int x, int y) {
        return contains(x, y) && current[index(x, y)].isAlive();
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