package greasenbrine.staterule.structures.cell;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class Cell3D {
    private final int x;
    private final int y;
    private final int z;
    private final EnumSet<CellState> states;

    public Cell3D(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.states = EnumSet.of(CellState.EMPTY);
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

    public Set<CellState> getStates() {
        return Collections.unmodifiableSet(states);
    }

    public boolean hasState(CellState state) {
        return states.contains(state);
    }

    public void addState(CellState state) {
        if (state == CellState.EMPTY) {
            states.clear();
            states.add(CellState.EMPTY);
            return;
        }
        states.remove(CellState.EMPTY);
        states.add(state);
    }

    public void removeState(CellState state) {
        states.remove(state);
        if (states.isEmpty()) {
            states.add(CellState.EMPTY);
        }
    }

    public void clearToEmpty() {
        states.clear();
        states.add(CellState.EMPTY);
    }
}
