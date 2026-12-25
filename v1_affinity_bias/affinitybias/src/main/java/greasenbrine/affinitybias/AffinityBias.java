package greasenbrine.affinitybias;

import javax.swing.SwingUtilities;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.ui.simulation.SimulationFrame;

public class AffinityBias {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimulationFrame(ExperimentConfig.load()).start();
        });
    }
}
