package greasenbrine.nonequilibrium.simulation;

import greasenbrine.nonequilibrium.structures.entity.Particle;

public class TriDimensionalEnvironment {
    private final double dimensionX;
    private final double dimensionY;
    private final double dimensionZ;
    private Particle[] particles;

    public TriDimensionalEnvironment(double dimensionX, double dimensionY, double dimensionZ) {
        this.dimensionX = dimensionX;
        this.dimensionY = dimensionY;
        this.dimensionZ = dimensionZ;
    }

    public Particle[] getParticles() {
        return particles;
    }

    public void initializeParticles(int numberOfParticles, Particle[] particle) {
        this.particles = new Particle[numberOfParticles];
        if (particle == null) {
            throw new IllegalArgumentException("Particle array must not be null");
        }
        if (particle.length != numberOfParticles) {
            throw new IllegalArgumentException("Particle array length must match numberOfParticles");
        }

        for (int i = 0; i < numberOfParticles; i++) {
            if (!isParticleWithinBounds(particle[i])) {
                throw new IllegalArgumentException("Particle position out of bounds");
            }
        }
        for (int i = 0; i < numberOfParticles; i++) {
            if (particle[i].getMagnitude() < 0) {
                throw new IllegalArgumentException("Particle magnitude must be non-negative");
            }
            if (particle[i].getPolarity() == null) {
                throw new IllegalArgumentException("Particle polarity must not be null");
            }
            if (particle[i].getPosition() == null) {
                throw new IllegalArgumentException("Particle position must not be null");
            }
        }
        for (int i = 0; i < numberOfParticles; i++) {
            this.particles[i] = new Particle(particle[i]);
        }
    }

    public void setParticles(Particle[] particles) {
        this.particles = new Particle[particles.length];

        for (int i = 0; i < particles.length; i++) {
            this.particles[i] = new Particle(particles[i]);
        }
    }

    public boolean isParticleWithinBounds(Particle particle) {
        if (particle.getPosition().getX() > dimensionX || particle.getPosition().getY() > dimensionY || particle.getPosition().getZ() > dimensionZ) {
            return false;
        }
        return !(particle.getPosition().getX() < 0 || particle.getPosition().getY() < 0 || particle.getPosition().getZ() < 0);
    }
}
