package greasenbrine.staterule.ui.simulation;

import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.Grid;

/**
 * Experiment-local grid contract used by the staterule UI.
 */
public interface SimulationGrid<T extends Entity> extends Grid<T> {
    double getWidth();
    double getHeight();
    double getCellSize();
    int getColumnCount();
    int getRowCount();
}
