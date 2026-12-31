package greasenbrine.boids;

import javax.swing.SwingUtilities;

import greasenbrine.boids.ui.simulation.SimulationFrame;

public final class Boids {
    private Boids() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().start());
    }
}
