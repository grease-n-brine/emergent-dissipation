package greasenbrine.shared.ui.simulation;

import javax.swing.JPanel;

import greasenbrine.shared.structures.StateSpace;

public class SimulationPanel extends JPanel {
    private StateSpace stateSpace;

    public SimulationPanel(StateSpace stateSpace) {
        this.stateSpace = stateSpace;
    }
}
