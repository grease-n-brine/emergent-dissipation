package greasenbrine.conwayengine.structures;

public class Environment {
    private CellState[][] grid;

    public Environment(int rows, int cols) {
        grid = new CellState[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                grid[i][j] = CellState.DEAD;
            }
        }
    }
}
