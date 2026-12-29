package greasenbrine.staterule.simulation.world;

import greasenbrine.shared.structures.StateSpace;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.Cell3D;

public class DiscreteWorld3D implements StateSpace<Agent> {
    private final int width;
    private final int height;
    private final int depth;
    private final Cell3D[][][] cells;

    public DiscreteWorld3D(int width, int height, int depth) {
        if (width <= 0 || height <= 0 || depth <= 0) {
            throw new IllegalArgumentException("World dimensions must be positive.");
        }
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.cells = new Cell3D[depth][height][width];
        
        for (int z = 0; z < depth; z++) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    cells[z][y][x] = new Cell3D(x, y, z);
                }
            }
        }
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public int getDimensions() {
        return 3;
    }

    @Override
    public int getExtent(int axis) {
        return switch (axis) {
            case 0 -> width;
            case 1 -> height;
            case 2 -> depth;
            default -> throw new IllegalArgumentException("Axis must be 0 (x), 1 (y), or 2 (z).");
        };
    }

    public Cell3D cellAt(int x, int y, int z) {
        if (!contains(x, y, z)) {
            throw new IndexOutOfBoundsException("Cell is outside world bounds.");
        }
        return cells[z][y][x];
    }
}
