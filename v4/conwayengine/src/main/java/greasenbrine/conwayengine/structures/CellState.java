package greasenbrine.conwayengine.structures;

import greasenbrine.shared.structures.Entity;

public enum CellState implements Entity {
    ALIVE,
    DEAD;

    public boolean isAlive() {
        return this == ALIVE;
    }

    public boolean isDead() {
        return this == DEAD;
    }
}
