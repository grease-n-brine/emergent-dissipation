package greasenbrine.nonequilibrium;

import javax.swing.SwingUtilities;

import greasenbrine.nonequilibrium.ui.simulation.SimulationFrame;

public final class Nonequilibrium {
    private Nonequilibrium() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().start());
    }
}
