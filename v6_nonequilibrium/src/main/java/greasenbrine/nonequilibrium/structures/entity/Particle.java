package greasenbrine.nonequilibrium.structures.entity;

import java.util.Objects;

import greasenbrine.nonequilibrium.structures.spatial.BiPosition;
import greasenbrine.shared.structures.Entity;
import greasenbrine.shared.structures.Position;
    
public class Particle implements Entity {
    private final Polarity polarity;
    private final double magnitude;
    private final BiPosition position;

    public Particle(Polarity polarity, double magnitude, BiPosition position) {
        Objects.requireNonNull(polarity, "polarity");
        Objects.requireNonNull(position, "position");

        if (!Double.isFinite(magnitude) || magnitude < 0.0) {
            throw new IllegalArgumentException("magnitude must be finite and non-negative");
        }
        this.polarity = polarity;
        this.magnitude = magnitude;
        this.position = position;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    public Polarity getPolarity() {
        return polarity;
    }

    public double getMagnitude() {
        return magnitude;
    }
}