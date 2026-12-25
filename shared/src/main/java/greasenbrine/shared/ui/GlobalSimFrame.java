package greasenbrine.shared.ui;

import java.util.Map;

import greasenbrine.shared.ui.simulation.ParameterPanel;
import greasenbrine.shared.ui.simulation.SimulationPanel;

public final class GlobalSimFrame {
    private SimulationPanel simulationPanel;
    private ParameterPanel parameterPanel;
    private Map<String, Object> config;

    public GlobalSimFrame(Map<String, Object> config, SimulationPanel simulationPanel, ParameterPanel parameterPanel) {
        this.config = config;
        this.simulationPanel = simulationPanel;
        this.parameterPanel = parameterPanel;
        this.initialize();
    }

    public void initialize() {
        if (simulationPanel == null) {
            simulationPanel = new SimulationPanel();
        }
        if (parameterPanel == null) {
            parameterPanel = new ParameterPanel();
        }
    }

    public Object getConfig(String key) {
        return config.get(key);
    }
}