package greasenbrine.elementary.simulation.world;

import java.util.Arrays;
import java.util.Objects;
import java.util.SplittableRandom;

import greasenbrine.elementary.rule.ElementaryRule;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.StateSpace;

public class ElementaryWorld1D implements StateSpace<Entity> {
    private final int width;
    private final BoundaryPolicy1D boundaryPolicy;
    private final ElementaryRule rule;
    private boolean[] current;
    private boolean[] next;
    private long generation;

    public ElementaryWorld1D(int width, BoundaryPolicy1D boundaryPolicy, ElementaryRule rule) {
        if (width <= 0) {
            throw new IllegalArgumentException("World width must be positive.");
        }
        this.width = width;
        this.boundaryPolicy = Objects.requireNonNull(boundaryPolicy, "boundaryPolicy");
        this.rule = Objects.requireNonNull(rule, "rule");
        this.current = new boolean[width];
        this.next = new boolean[width];
    }

    public void step() {
        for (int x = 0; x < width; x++) {
            next[x] = rule.next(isAliveAt(x - 1), current[x], isAliveAt(x + 1));
        }
        boolean[] previous = current;
        current = next;
        next = previous;
        generation++;
    }

    public void seedSingle(int x) {
        Arrays.fill(current, false);
        current[x] = true;
        generation = 0;
    }

    public void randomize(long seed, double density) {
        SplittableRandom random = new SplittableRandom(seed);
        for (int x = 0; x < width; x++) {
            current[x] = random.nextDouble() < density;
        }
        generation = 0;
    }

    public boolean[] snapshot() {
        return current.clone();
    }

    public long getGeneration() {
        return generation;
    }

    public ElementaryRule getRule() {
        return rule;
    }

    public int getWidth() {
        return width;
    }

    @Override
    public int getDimensions() {
        return 1;
    }

    @Override
    public int getExtent(int axis) {
        if (axis != 0) {
            throw new IllegalArgumentException("Axis must be 0 (x).");
        }
        return width;
    }

    private boolean isAliveAt(int x) {
        if (boundaryPolicy == BoundaryPolicy1D.WRAP) {
            return current[Math.floorMod(x, width)];
        }
        return x >= 0 && x < width && current[x];
    }
}
