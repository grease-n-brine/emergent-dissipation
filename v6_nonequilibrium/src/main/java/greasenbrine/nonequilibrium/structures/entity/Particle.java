package greasenbrine.nonequilibrium.structures.entity;

import java.util.Objects;

import greasenbrine.nonequilibrium.structures.spatial.BiPosition;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.Position;

public class Particle implements Entity {
    private final long id;
    private Polarity polarity;
    private double magnitude;
    private BiPosition position;

    public Particle(long id, Polarity polarity, double magnitude, BiPosition position) {
        if (id < 0) {
            throw new IllegalArgumentException("id must be non-negative");
        }
        Objects.requireNonNull(polarity, "polarity");
        Objects.requireNonNull(position, "position");
        this.id = id;
        this.polarity = polarity;
        
        if (!Double.isFinite(magnitude) || magnitude < 0.0) {
            throw new IllegalArgumentException("magnitude must be finite and non-negative");
        }
        this.magnitude = magnitude;
        this.position = position;
    }


    @Override
    public long getId() {
        return id;
    }

    @Override
    public Position getPosition() {
        return position;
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

    public void setPosition(BiPosition position) {
        Objects.requireNonNull(position, "position");
        this.position = position;
    }

    public Polarity getPolarity() {
        return polarity;
    }

    public double getMagnitude() {
        return magnitude;
    }

    public BiPosition getBiPosition() {
        return position;
    }
}