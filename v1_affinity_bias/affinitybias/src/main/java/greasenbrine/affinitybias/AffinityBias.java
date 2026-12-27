/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package greasenbrine.affinitybias;

import javax.swing.SwingUtilities;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.ui.simulation.SimulationFrame;

/**
 *
 * @author nepsauce
 */
public class AffinityBias {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new SimulationFrame(ExperimentConfig.load()).start();
        });
    }
}
