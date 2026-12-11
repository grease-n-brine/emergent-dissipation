package greasenbrine.staterule;

import javax.swing.SwingUtilities;

import greasenbrine.staterule.ui.simulation.SimulationFrame;

public class StateRule {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
