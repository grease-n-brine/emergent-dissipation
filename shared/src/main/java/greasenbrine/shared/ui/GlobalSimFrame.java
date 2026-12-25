package greasenbrine.shared.ui;

import java.util.Map;

import greasenbrine.shared.structures.StateSpace;
import greasenbrine.shared.ui.simulation.ParameterPanel;
import greasenbrine.shared.ui.simulation.SimulationPanel;

public final class GlobalSimFrame {
    private SimulationPanel simulationPanel;
    private ParameterPanel parameterPanel;
    private static Map<String, Object> config;

    public GlobalSimFrame(Map<String, Object> config, SimulationPanel simulationPanel, ParameterPanel parameterPanel) {
        GlobalSimFrame.config = config;
        this.simulationPanel = simulationPanel;
        this.parameterPanel = parameterPanel;
        this.initialize();
    }

    public void initialize() {
        if (simulationPanel == null) {
            simulationPanel = new SimulationPanel((StateSpace) config.get("stateSpace"));
        }
        if (parameterPanel == null) {
            parameterPanel = new ParameterPanel((StateSpace) config.get("stateSpace"));
        }
    }

    public Object getConfig(String key) {
        return config.get(key);
    }

    public void repaint() {
        if (simulationPanel != null) {
            simulationPanel.repaint();
        }
        if (parameterPanel != null) {
            parameterPanel.repaint();
        }
    }
}