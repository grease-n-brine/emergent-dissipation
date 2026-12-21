package greasenbrine.life;

import javax.swing.SwingUtilities;

import greasenbrine.life.ui.simulation.SimulationFrame;

public class Life {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationFrame frame = new SimulationFrame();
            frame.start();
        });
    }
}
