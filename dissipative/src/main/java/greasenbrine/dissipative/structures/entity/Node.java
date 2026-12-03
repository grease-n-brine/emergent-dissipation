package greasenbrine.dissipative.structures.entity;

import greasenbrine.dissipative.structures.Entity;
import greasenbrine.dissipative.structures.spatial.BiPosition;

public class Node extends Entity {
    private int id;
    private double energy;
    private double stabilityFactor;
    private BiPosition position;
    private double velocityX;
    private double velocityY;
    private double energySoftLimit;
    private double baseLeakageRate;
    private Node[] withinRangeNodes;
    
    @Override
    public void update() {
        // TODO
    }
}
