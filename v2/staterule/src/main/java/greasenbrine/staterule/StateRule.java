package greasenbrine.staterule;

import greasenbrine.staterule.ui.simulation.SimulationFrame;
import javax.swing.SwingUtilities;

public class StateRule {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
