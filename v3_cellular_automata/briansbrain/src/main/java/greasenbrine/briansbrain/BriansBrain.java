package greasenbrine.briansbrain;

import javax.swing.SwingUtilities;

import greasenbrine.briansbrain.ui.simulation.SimulationFrame;

public class BriansBrain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
