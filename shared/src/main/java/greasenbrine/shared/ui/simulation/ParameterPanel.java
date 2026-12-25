package greasenbrine.shared.ui.simulation;

import javax.swing.JPanel;

import greasenbrine.shared.structures.StateSpace;

@SuppressWarnings("rawtypes")
public class ParameterPanel extends JPanel{
    private StateSpace stateSpace;
    
    public ParameterPanel(StateSpace stateSpace){
        this.stateSpace = stateSpace;
    }
}
