package greasenbrine.nonequilibrium.structures.entity;

import java.util.Objects;

import greasenbrine.nonequilibrium.structures.spatial.TriPosition;
import greasenbrine.shared.structures.Entity;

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

    public Particle(Particle other) {
        this.id = other.id;
        this.polarity = other.polarity;
        this.magnitude = other.magnitude;
        this.position = other.position;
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

    @Override
    public TriPosition getPosition() {
        return position;
    }
}