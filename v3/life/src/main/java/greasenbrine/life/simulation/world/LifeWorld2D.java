package greasenbrine.life.simulation.world;

import java.util.Arrays;
import java.util.Objects;
import java.util.SplittableRandom;

import greasenbrine.life.rule.LifeRule;
import greasenbrine.life.structures.pattern.Pattern;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.StateSpace;

public class LifeWorld2D implements StateSpace<Entity> {
    private final int width;
    private final int height;
    private final BoundaryPolicy2D boundaryPolicy;
    private final LifeRule rule;
    private boolean[] current;
    private boolean[] next;
    private long generation;

    public LifeWorld2D(
            int width,
            int height,
            BoundaryPolicy2D boundaryPolicy,
            LifeRule rule) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.boundaryPolicy = Objects.requireNonNull(boundaryPolicy, "boundaryPolicy");
        this.rule = Objects.requireNonNull(rule, "rule");
        this.current = new boolean[width * height];
        this.next = new boolean[width * height];
    }

    public void step() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = index(x, y);
                next[index] = rule.next(current[index], countNeighbors(x, y));
            }
        }
        boolean[] previous = current;
        current = next;
        next = previous;
        generation++;
    }

    public void clear() {
        Arrays.fill(current, false);
        generation = 0;
    }

    public void randomize(long seed, double density) {
        SplittableRandom random = new SplittableRandom(seed);
        for (int index = 0; index < current.length; index++) {
            current[index] = random.nextDouble() < density;
        }
        generation = 0;
    }

    public void stamp(Pattern pattern, int left, int top) {
        for (int row = 0; row < pattern.getHeight(); row++) {
            for (int column = 0; column < pattern.getWidth(); column++) {
                if (pattern.isAlive(column, row)) {
                    int x = Math.floorMod(left + column, width);
                    int y = Math.floorMod(top + row, height);
                    current[index(x, y)] = true;
                }
            }
        }
    }

    public boolean isAlive(int x, int y) {
        requireInside(x, y);
        return current[index(x, y)];
    }

    public void setAlive(int x, int y, boolean alive) {
        requireInside(x, y);
        current[index(x, y)] = alive;
    }

    public int getPopulation() {
        int population = 0;
        for (boolean alive : current) {
            if (alive) {
                population++;
            }
        }
        return population;
    }

    public long getGeneration() {
        return generation;
    }

    public LifeRule getRule() {
        return rule;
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

    private int countNeighbors(int x, int y) {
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
        if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
            return current[index(Math.floorMod(x, width), Math.floorMod(y, height))];
        }
        return contains(x, y) && current[index(x, y)];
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
