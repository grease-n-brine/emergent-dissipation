package greasenbrine.shared.structures.entity;

import greasenbrine.shared.structures.position.Position;

public interface Entity {
    default void update() {
    }

    default Position getPosition() {
        return null;
    }

    default long getId() {
        return -1L;
    }
}
