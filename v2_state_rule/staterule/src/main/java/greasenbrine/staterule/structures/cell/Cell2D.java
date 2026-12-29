package greasenbrine.staterule.structures.cell;

import java.util.Objects;

public class Cell2D {
    private final int x;
    private final int y;
    private CellState state;
    private double magnitude;

    public Cell2D(int x, int y) {
        this(x, y, CellState.DISABLED, 0.0);
    }

    public Cell2D(int x, int y, CellState state) {
        this(x, y, state, 0.0);
    }

    public Cell2D(int x, int y, CellState state, double magnitude) {
        this.x = x;
        this.y = y;
        this.state = Objects.requireNonNull(state, "state");
        
        if (!Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Cell magnitude must be finite.");
        }
        this.magnitude = magnitude;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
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

    public double getMagnitude() {
        return magnitude;
    }

    public void setMagnitude(double magnitude) {
        if (!Double.isFinite(magnitude)) {
            throw new IllegalArgumentException("Cell magnitude must be finite.");
        }
        this.magnitude = magnitude;
    }
}
