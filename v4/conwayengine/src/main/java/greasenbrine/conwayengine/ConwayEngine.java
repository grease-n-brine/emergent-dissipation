package greasenbrine.conwayengine;

import javax.swing.SwingUtilities;

import greasenbrine.conwayengine.ui.simulation.SimulationFrame;

public class ConwayEngine {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimulationFrame().start());
    }
}
