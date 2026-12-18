package greasenbrine.conwayengine.structures;

import java.util.Objects;

import greasenbrine.conwayengine.rule.ConwayRule;
import greasenbrine.conwayengine.structures.parameters.DiffusionParameters;
import greasenbrine.shared.structures.StateSpace;

public class Environment implements StateSpace<State> {
    private final int rows;
    private final int columns;
    private final ConwayRule rule;
    private final DiffusionParameters diffusion;
    private State[][] grid;
    private State[][] nextGrid;
    private long generation;

    public Environment(int rows, int columns) {
        this(rows, columns, ConwayRule.CONWAY, new DiffusionParameters(0.0));
    }

    public Environment(int rows, int columns, ConwayRule rule) {
        this(rows, columns, rule, new DiffusionParameters(0.0));
    }

    public Environment(int rows, int columns, DiffusionParameters diffusion) {
        this(rows, columns, ConwayRule.CONWAY, diffusion);
    }

    public Environment(int rows, int columns, ConwayRule rule, DiffusionParameters diffusion) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.rows = rows;
        this.columns = columns;
        this.rule = Objects.requireNonNull(rule, "rule");
        this.diffusion = Objects.requireNonNull(diffusion, "diffusion");
        this.grid = new State[rows][columns];
        this.nextGrid = new State[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = new State(CellState.DEAD, 0.0);
                nextGrid[row][column] = new State(CellState.DEAD, 0.0);
            }
        }
        generation = 0;
    }

    public void step() {
        diffuse();

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int neighbors = countAliveNeighbors(row, column);
                boolean nextAlive = rule.next(isAlive(row, column), neighbors);
                double substrateEnergy = grid[row][column].substrateEnergy();
                nextGrid[row][column] = new State(nextAlive ? CellState.ALIVE : CellState.DEAD,
                        substrateEnergy);
            }
        }

        swapGrids();
        generation++;
    }

    public void diffuse() {
        double coefficient = diffusion.getCoefficient(0);

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                double substrateEnergy = grid[row][column].substrateEnergy();

                if (coefficient != 0.0) {
                    double differenceSum = 0.0;
                    for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
                        for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                            if (rowOffset == 0 && columnOffset == 0) {
                                continue;
                            }

                            int neighborRow = row + rowOffset;
                            int neighborColumn = column + columnOffset;
                            if (neighborRow >= 0 && neighborRow < rows
                                    && neighborColumn >= 0 && neighborColumn < columns) {
                                differenceSum += grid[neighborRow][neighborColumn].substrateEnergy()
                                        - substrateEnergy;
                            }
                        }
                    }
                    substrateEnergy += coefficient * differenceSum;
                }

                nextGrid[row][column] = new State(grid[row][column].cellState(), substrateEnergy);
            }
        }

        swapGrids();
    }

    public void clear() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = new State(CellState.DEAD, 0.0);
                nextGrid[row][column] = new State(CellState.DEAD, 0.0);
            }
        }
        generation = 0;
    }

    public boolean isAlive(int row, int column) {
        requireInside(row, column);
        return grid[row][column].cellState().isAlive();
    }

    public void setAlive(int row, int column, boolean alive) {
        requireInside(row, column);
        State current = grid[row][column];
        grid[row][column] = new State(alive ? CellState.ALIVE : CellState.DEAD,
                current.substrateEnergy());
    }

    public State getState(int row, int column) {
        requireInside(row, column);
        return grid[row][column];
    }

    public void setState(int row, int column, State state) {
        requireInside(row, column);
        grid[row][column] = Objects.requireNonNull(state, "state");
    }

    public double getSubstrateEnergy(int row, int column) {
        requireInside(row, column);
        return grid[row][column].substrateEnergy();
    }

    public void setSubstrateEnergy(int row, int column, double substrateEnergy) {
        requireInside(row, column);
        State current = grid[row][column];
        grid[row][column] = new State(current.cellState(), substrateEnergy);
    }

    public double getTotalSubstrateEnergy() {
        double total = 0.0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                total += grid[row][column].substrateEnergy();
            }
        }
        return total;
    }

    public int getPopulation() {
        int population = 0;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                if (grid[row][column].cellState().isAlive()) {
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
                        && grid[neighborRow][neighborColumn].cellState().isAlive()) {
                    neighbors++;
                }
            }
        }
        return neighbors;
    }

    private void swapGrids() {
        State[][] previousGrid = grid;
        grid = nextGrid;
        nextGrid = previousGrid;
    }

    private void requireInside(int row, int column) {
        if (row < 0 || row >= rows || column < 0 || column >= columns) {
            throw new IndexOutOfBoundsException("Cell is outside environment bounds.");
        }
    }
}