package greasenbrine.staterule.structures.cell;

import java.util.Objects;

public class Cell3D {
    private final int x;
    private final int y;
    private final int z;
    private CellState state;
    private double value;

    public Cell3D(int x, int y, int z) {
        this(x, y, z, CellState.DISABLED, 0.0);
    }

    public Cell3D(int x, int y, int z, CellState state) {
        this(x, y, z, state, 0.0);
    }

    public Cell3D(int x, int y, int z, CellState state, double value) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.state = Objects.requireNonNull(state, "state");
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Cell value must be finite.");
        }
        this.value = value;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public CellState getState() {
        return state;
    }

    public void setState(CellState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    public boolean hasState(CellState state) {
        return this.state == state;
    }

    public boolean isActivated() {
        return state == CellState.ACTIVATED;
    }

    public boolean isDisabled() {
        return state == CellState.DISABLED;
    }

    public void activate() {
        state = CellState.ACTIVATED;
    }

    public void disable() {
        state = CellState.DISABLED;
    }

    public double getValue() {
        return value;
    }

    public void setValue(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Cell value must be finite.");
        }
        this.value = value;
    }

    public double getMagnitude() {
        return getValue();
    }

    public void setMagnitude(double magnitude) {
        setValue(magnitude);
    }
}
