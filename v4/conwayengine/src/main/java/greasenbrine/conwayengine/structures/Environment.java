package greasenbrine.conwayengine.structures;

import java.util.Objects;

import greasenbrine.conwayengine.rule.ConwayRule;
import greasenbrine.shared.structures.StateSpace;

public class Environment implements StateSpace<CellState> {
    private final int rows;
    private final int columns;
    private final ConwayRule rule;
    private CellState[][] grid;
    private CellState[][] nextGrid;
    private long generation;

    public Environment(int rows, int columns) {
        this(rows, columns, ConwayRule.CONWAY);
    }

    public Environment(int rows, int columns, ConwayRule rule) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }

        this.rows = rows;
        this.columns = columns;
        this.rule = Objects.requireNonNull(rule, "rule");
        this.grid = new CellState[rows][columns];
        this.nextGrid = new CellState[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = CellState.DEAD;
                nextGrid[row][column] = CellState.DEAD;
            }
        }
    }

    public void step() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int neighbors = countAliveNeighbors(row, column);
                boolean nextAlive = rule.next(isAlive(row, column), neighbors);
                nextGrid[row][column] = nextAlive
                        ? CellState.ALIVE
                        : CellState.DEAD;
            }
        }

        CellState[][] previousGrid = grid;
        grid = nextGrid;
        nextGrid = previousGrid;
        generation++;
    }

    public void clear() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = CellState.DEAD;
                nextGrid[row][column] = CellState.DEAD;
            }
        }
        generation = 0;
    }

    public boolean isAlive(int row, int column) {
        requireInside(row, column);
        return grid[row][column].isAlive();
    }

    public void setAlive(int row, int column, boolean alive) {
        requireInside(row, column);
        grid[row][column] = alive ? CellState.ALIVE : CellState.DEAD;
    }

    public int getPopulation() {
        int population = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (grid[row][column].isAlive()) {
                    population++;
                }
            }
        }
        return population;
    }

    public long getGeneration() {
        return generation;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    @Override
    public int getDimensions() {
        return 2;
    }

    @Override
    public int getExtent(int axis) {
        return switch (axis) {
            case 0 -> columns;
            case 1 -> rows;
            default -> throw new IllegalArgumentException("Axis must be 0 or 1.");
        };
    }

    public int getWidth() {
        return columns;
    }

    public int getHeight() {
        return rows;
    }

    private int countAliveNeighbors(int row, int column) {
        int neighbors = 0;

        for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
            for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                if (rowOffset == 0 && columnOffset == 0) {
                    continue;
                }

                int neighborRow = row + rowOffset;
                int neighborColumn = column + columnOffset;

                if (neighborRow >= 0 && neighborRow < rows
                        && neighborColumn >= 0 && neighborColumn < columns
                        && grid[neighborRow][neighborColumn].isAlive()) {
                    neighbors++;
                }
            }
        }

        return neighbors;
    }

    private void requireInside(int row, int column) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            throw new IndexOutOfBoundsException("Cell is outside environment bounds.");
        }
    }
}
