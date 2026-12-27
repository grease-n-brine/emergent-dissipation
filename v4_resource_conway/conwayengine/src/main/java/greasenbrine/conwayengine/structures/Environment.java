package greasenbrine.conwayengine.structures;

import java.util.Objects;

import greasenbrine.conwayengine.rule.ConwayRule;
import greasenbrine.conwayengine.structures.parameters.CellGainParameters;
import greasenbrine.conwayengine.structures.parameters.DiffusionParameters;
import greasenbrine.shared.structures.StateSpace;

/**
 * Represents the stateful environment for the Conway Engine simulation.
 */
public class Environment implements StateSpace<State> {
    public static final int DEFAULT_BUFFER_WIDTH = 100;

    public enum Model {
        BASELINE,
        M0
    }
    private final int rows;
    private final int columns;
    private final int visibleRows;
    private final int visibleColumns;
    private final int bufferWidth;
    private final ConwayRule rule;
    private final Model model;
    private final DiffusionParameters diffusion;
    private final CellGainParameters gains;
    private final double[][] injection;
    private State[][] grid;
    private State[][] nextGrid;
    private double dissipation;
    private long generation;

    /**
     * Constructs an environment with the specified viewport dimensions, rule, model, diffusion, and gains.
     * Uses the default buffer width of {@link #DEFAULT_BUFFER_WIDTH}.
     * @param rows the number of simulated rows in the environment
     * @param columns the number of simulated columns in the environment
     * @param rule the Conway rule to use for cell updates
     * @param model the model to use for the simulation, depends on the methodology
     * @param diffusion the diffusion parameters, required for M0+ models
     * @param gains the cell gain parameters, required for M0+ models
     * @throws IllegalArgumentException if any of the parameters are invalid
     */
    public Environment(int rows, int columns, ConwayRule rule, Model model,
            DiffusionParameters diffusion, CellGainParameters gains) {
        this(rows, columns, DEFAULT_BUFFER_WIDTH, rule, model, diffusion, gains);
    }

    public Environment(int visibleRows, int visibleColumns, int bufferWidth,
            ConwayRule rule, Model model, DiffusionParameters diffusion, CellGainParameters gains) {
        if (visibleRows <= 0 || visibleColumns <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        if (bufferWidth < 0) {
            throw new IllegalArgumentException("Buffer width must be non-negative.");
        }
        this.visibleRows = visibleRows;
        this.visibleColumns = visibleColumns;
        this.bufferWidth = bufferWidth;
        this.rows = visibleRows + 2 * bufferWidth;
        this.columns = visibleColumns + 2 * bufferWidth;
        this.rule = Objects.requireNonNull(rule, "rule");
        this.model = Objects.requireNonNull(model, "model");

        if (model == Model.M0) {
            this.diffusion = Objects.requireNonNull(diffusion, "diffusion");
            this.gains = Objects.requireNonNull(gains, "gains");
        } else {
            // fallback for baseline model
            this.diffusion = null;
            this.gains = null;
        }
        this.injection = new double[rows][columns];
        this.grid = new State[rows][columns];
        this.nextGrid = new State[rows][columns];

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                grid[row][column] = new State(CellState.DEAD, 0.0);
                nextGrid[row][column] = new State(CellState.DEAD, 0.0);
                injection[row][column] = 0.0;
            }
        }
        dissipation = 0.0;
        generation = 0;
    }

    /**
     * Wraps the step logic for the specified model.
     */
    public void step() {
        if (model == Model.M0) {
            stepM0();
        } else {
            stepBaseline();
        }
        generation++;
    }

    /**
     * Advances the environment by one simulation step.
     * Uses the baseline B3/S23 Conway rule for cell updates.
     */
    private void stepBaseline() {
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int neighbors = countAliveNeighbors(row, column);
                boolean nextAlive = rule.next(grid[row][column].cellState().isAlive(), neighbors);
                nextGrid[row][column] = new State(nextAlive ? CellState.ALIVE : CellState.DEAD,
                        grid[row][column].substrateEnergy());
            }
        }
        swapGrids();
    }

    /**
     * One M0 generation. Energy diffuses first, then a cell is alive only if Conway allows it and it
     * holds more than the threshold. A birth needs the higher threshold but pays the same
     * maintenance. Injection is added last.
     */
    private void stepM0() {
        diffuse();
        double nextDissipation = dissipation;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                boolean currentAlive = grid[row][column].cellState().isAlive();
                int neighbors = countAliveNeighbors(row, column);
                boolean conwayAlive = rule.next(currentAlive, neighbors);
                double substrateEnergy = grid[row][column].substrateEnergy();
                double threshold = currentAlive // true for maintenance, false for birth
                        ? gains.maintenance()
                        : gains.maintenance() * gains.birthGainFactor();
                boolean survives = conwayAlive && substrateEnergy > threshold;

                if (survives) {
                    substrateEnergy -= gains.maintenance();
                    nextDissipation += gains.maintenance();
                }
                substrateEnergy += injection[row][column];
                nextGrid[row][column] = new State(survives ? CellState.ALIVE : CellState.DEAD,
                        substrateEnergy);
            }
        }
        swapGrids();
        dissipation = nextDissipation;
    }

    /**
     * Shares substrate energy between each cell and its eight neighbors. Nothing leaves through the
     * edges, so the total stays the same. Does nothing in the baseline model.
     */
    public void diffuse() {
        if (model == Model.BASELINE) {
            return;
        }
        double coefficient = diffusion.coefficient();

        if (coefficient == 0.0) {
            return;
        }
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                double substrateEnergy = grid[row][column].substrateEnergy();

                int degree = 0;
                double incomingEnergy = 0.0;
                for (int rowOffset = -1; rowOffset <= 1; rowOffset++) {
                    for (int columnOffset = -1; columnOffset <= 1; columnOffset++) {
                        if (rowOffset == 0 && columnOffset == 0) {
                            continue;
                        }
                        int neighborRow = row + rowOffset;
                        int neighborColumn = column + columnOffset;

                        if (isInsideSimulation(neighborRow, neighborColumn)) {
                            degree++;
                            incomingEnergy += coefficient
                                    * grid[neighborRow][neighborColumn].substrateEnergy();
                        }
                    }
                }
                substrateEnergy = (1.0 - degree * coefficient) * substrateEnergy + incomingEnergy;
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
                injection[row][column] = 0.0;
            }
        }
        dissipation = 0.0;
        generation = 0;
    }

    public boolean isAlive(int row, int column) {
        requireInside(row, column);
        return grid[toSimulationRow(row)][toSimulationColumn(column)].cellState().isAlive();
    }

    public void setAlive(int row, int column, boolean alive) {
        requireInside(row, column);
        int simulationRow = toSimulationRow(row);
        int simulationColumn = toSimulationColumn(column);
        State current = grid[simulationRow][simulationColumn];
        grid[simulationRow][simulationColumn] = new State(alive ? CellState.ALIVE : CellState.DEAD,
                current.substrateEnergy());
    }

    public State getState(int row, int column) {
        requireInside(row, column);
        return grid[toSimulationRow(row)][toSimulationColumn(column)];
    }

    public void setState(int row, int column, State state) {
        requireInside(row, column);
        grid[toSimulationRow(row)][toSimulationColumn(column)] = Objects.requireNonNull(state, "state");
    }

    public double getSubstrateEnergy(int row, int column) {
        requireInside(row, column);
        return grid[toSimulationRow(row)][toSimulationColumn(column)].substrateEnergy();
    }

    public void setSubstrateEnergy(int row, int column, double substrateEnergy) {
        requireInside(row, column);
        int simulationRow = toSimulationRow(row);
        int simulationColumn = toSimulationColumn(column);
        State current = grid[simulationRow][simulationColumn];
        grid[simulationRow][simulationColumn] = new State(current.cellState(), substrateEnergy);
    }

    public void setInjection(int row, int column, double energy) {
        requireInside(row, column);
        
        if (!Double.isFinite(energy) || energy < 0.0) {
            throw new IllegalArgumentException("injection must be finite and non-negative");
        }
        injection[toSimulationRow(row)][toSimulationColumn(column)] = energy;
    }

    public void setUniformInjection(double energy) {
        if (!Double.isFinite(energy) || energy < 0.0) {
            throw new IllegalArgumentException("injection must be finite and non-negative");
        }
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                injection[row][column] = energy;
            }
        }
    }

    public double getInjection(int row, int column) {
        requireInside(row, column);
        return injection[toSimulationRow(row)][toSimulationColumn(column)];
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

    public double getTotalInjection() {
        double total = 0.0;

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                total += injection[row][column];
            }
        }
        return total;
    }

    public double getDissipation() {
        return dissipation;
    }

    public Model getModel() {
        return model;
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

    public int getVisiblePopulation() {
        int population = 0;

        for (int row = bufferWidth; row < bufferWidth + visibleRows; row++) {
            for (int column = bufferWidth; column < bufferWidth + visibleColumns; column++) {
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
        return visibleRows;
    }

    public int getColumns() {
        return visibleColumns;
    }

    public int getBufferWidth() {
        return bufferWidth;
    }

    public int getSimulationRows() {
        return rows;
    }

    public int getSimulationColumns() {
        return columns;
    }

    @Override
    public int getDimensions() {
        return 2;
    }

    @Override
    public int getExtent(int axis) {
        return switch (axis) {
            case 0 -> visibleColumns;
            case 1 -> visibleRows;
            default -> throw new IllegalArgumentException("Axis must be 0 or 1.");
        };
    }

    public int getWidth() {
        return visibleColumns;
    }

    public int getHeight() {
        return visibleRows;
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
                
                if (isInsideSimulation(neighborRow, neighborColumn)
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

    private boolean isInsideSimulation(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }

    private void requireInside(int row, int column) {
        if (row < 0 || row >= visibleRows || column < 0 || column >= visibleColumns) {
            throw new IndexOutOfBoundsException("Cell is outside the visible environment bounds.");
        }
    }

    private int toSimulationRow(int row) {
        return row + bufferWidth;
    }

    private int toSimulationColumn(int column) {
        return column + bufferWidth;
    }
}