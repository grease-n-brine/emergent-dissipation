package greasenbrine.elementary.simulation.history;

public class SpaceTimeHistory {
    private final boolean[][] rows;
    private int start;
    private int size;

    public SpaceTimeHistory(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("History capacity must be positive.");
        }
        this.rows = new boolean[capacity][];
    }

    public void record(boolean[] row) {
        int slot = (start + size) % rows.length;
        rows[slot] = row;
        if (size < rows.length) {
            size++;
        } else {
            start = (start + 1) % rows.length;
        }
    }

    public boolean[] get(int age) {
        if (age < 0 || age >= size) {
            throw new IndexOutOfBoundsException("No row recorded at " + age + ".");
        }
        return rows[(start + age) % rows.length];
    }

    public void clear() {
        start = 0;
        size = 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return rows.length;
    }
}
