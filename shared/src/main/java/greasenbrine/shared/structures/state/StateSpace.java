package greasenbrine.shared.structures.state;

import greasenbrine.shared.structures.entity.Entity;

public interface StateSpace<T extends Entity> {
    int getDimensions();

    int getExtent(int axis);

    default boolean contains(int... coordinates) {
        if (coordinates == null || coordinates.length != getDimensions()) {
            return false;
        }
        for (int axis = 0; axis < coordinates.length; axis++) {
            int coordinate = coordinates[axis];
            int extent = getExtent(axis);
            if (coordinate < 0 || coordinate >= extent) {
                return false;
            }
        }
        return true;
    }
}
