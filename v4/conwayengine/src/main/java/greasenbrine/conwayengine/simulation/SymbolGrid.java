package greasenbrine.conwayengine.simulation;

import greasenbrine.conwayengine.simulation.world.Symbol;

public class SymbolGrid {
    private final Symbol[][] grid;

    public SymbolGrid(int rows, int columns) {
        grid = new Symbol[rows][columns];
    }

    public Symbol getSymbol(int row, int column) {
        return grid[row][column];
    }

    public void setSymbol(int row, int column, Symbol symbol) {
        grid[row][column] = symbol;
    }
}
