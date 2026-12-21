package greasenbrine.elementary;

import javax.swing.SwingUtilities;

import greasenbrine.elementary.ui.simulation.SimulationFrame;

public class Elementary {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
