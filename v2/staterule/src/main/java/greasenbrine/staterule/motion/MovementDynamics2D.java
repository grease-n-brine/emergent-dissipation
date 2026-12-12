package greasenbrine.staterule.motion;

import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.position.GridPosition2D;

public class MovementDynamics2D {
    private final BoundaryPolicy2D boundaryPolicy;

    public MovementDynamics2D(BoundaryPolicy2D boundaryPolicy) {
        this.boundaryPolicy = boundaryPolicy;
    }

    public GridPosition2D nextPosition(Agent agent, int width, int height) {
        GridPosition2D current = (GridPosition2D) agent.getPosition();
        MovementVector movement = agent.getMovement();
        int nextX = current.getGridX() + movement.deltaX();
        int nextY = current.getGridY() + movement.deltaY();

        if (boundaryPolicy == BoundaryPolicy2D.WRAP) {
            nextX = wrap(nextX, width);
            nextY = wrap(nextY, height);
        } else {
            nextX = clamp(nextX, 0, width - 1);
            nextY = clamp(nextY, 0, height - 1);
        }
        return new GridPosition2D(nextX, nextY);
    }

    private int wrap(int value, int upperExclusive) {
        if (upperExclusive <= 0) {
            return 0;
        }
        int wrapped = value % upperExclusive;
        return wrapped < 0 ? wrapped + upperExclusive : wrapped;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
