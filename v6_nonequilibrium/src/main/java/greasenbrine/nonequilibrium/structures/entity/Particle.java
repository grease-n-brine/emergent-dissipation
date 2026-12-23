package greasenbrine.nonequilibrium.structures.entity;

import java.util.Objects;

import greasenbrine.shared.structures.Entity;
import greasenbrine.nonequilibrium.structures.spatial.TriPosition;

public class Particle implements Entity {
    private final long id;
    private Polarity polarity;
    private double magnitude;
    private TriPosition position;

    public Particle(long id, Polarity polarity, double magnitude, TriPosition position) {
        this.id = id;
        this.polarity = polarity;
        this.magnitude = magnitude;
        this.position = position;
    }


    @Override
    public long getId() {
        return id;
    }
    
    public void setPolarity(Polarity polarity) {
        Objects.requireNonNull(polarity, "polarity");
        this.polarity = polarity;
    }

    public void setMagnitude(double magnitude) {
        if (!Double.isFinite(magnitude) || magnitude < 0.0) {
            throw new IllegalArgumentException("magnitude must be finite and non-negative");
        }
        this.magnitude = magnitude;
    }

    public void setPosition(TriPosition position) {
        Objects.requireNonNull(position, "position");
        this.position = position;
    }

    public Polarity getPolarity() {
        return polarity;
    }

    public double getMagnitude() {
        return magnitude;
    }

    public TriPosition getPosition() {
        return position;
    }
}