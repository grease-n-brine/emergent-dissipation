/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package greasenbrine.dissipative;

import greasenbrine.dissipative.ui.SimulationWindow;
import javax.swing.SwingUtilities;

/**
 *
 * @author nepsauce
 */
public class Dissipative {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationWindow window = new SimulationWindow();
            window.start();
        });
    }
}
