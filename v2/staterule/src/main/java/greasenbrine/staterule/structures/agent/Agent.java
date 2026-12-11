package greasenbrine.staterule.structures.agent;

import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.Position;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.motion.MovementVector;

public interface Agent extends Entity {
    @Override
    long getId();

    @Override
    Position getPosition();

    MovementVector getMovement();

    void setMovement(MovementVector movement);

    void setGridPosition(int x, int y);

    default void turnLeft() {
        MovementVector movement = getMovement();
        if (movement instanceof MovementDirection2D direction) {
            setMovement(direction.turnLeft());
        }
    }

    default void turnRight() {
        MovementVector movement = getMovement();
        if (movement instanceof MovementDirection2D direction) {
            setMovement(direction.turnRight());
        }
    }
}
