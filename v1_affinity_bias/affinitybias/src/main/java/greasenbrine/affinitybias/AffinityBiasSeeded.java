package greasenbrine.affinitybias;

import javax.swing.SwingUtilities;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.ui.simulation.SimulationFrame;

public class AffinityBiasSeeded {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimulationFrame(ExperimentConfig.load(), true).start();
        });
    }
}
