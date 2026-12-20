package greasenbrine.conwayengine.simulation;

import greasenbrine.conwayengine.simulation.world.Symbol;

public class SymbolGrid {
    private final Symbol[][] grid;
    private final int rows;
    private final int columns;

    public SymbolGrid(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
        grid = new Symbol[rows][columns];
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public Symbol getSymbol(int row, int column) {
        return grid[row][column];
    }

    public void setSymbol(int row, int column, Symbol symbol) {
        grid[row][column] = symbol;
    }
}
