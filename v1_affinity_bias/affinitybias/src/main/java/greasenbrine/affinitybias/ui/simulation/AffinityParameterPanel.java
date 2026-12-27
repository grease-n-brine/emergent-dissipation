package greasenbrine.affinitybias.ui.simulation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

import greasenbrine.affinitybias.config.AffinityParameters;
import greasenbrine.affinitybias.config.ExperimentConfig;

public final class AffinityParameterPanel extends JPanel {
    private final ExperimentConfig runtimeDefaults;
    private final Consumer<ExperimentConfig> applyAction;
    private final Map<String, JTextField> fields = new LinkedHashMap<>();
    private final Map<String, Double> overrides;
    private final JPanel parameters = new JPanel(new GridBagLayout());
    private final JButton runButton = new JButton("Start");
    private final JLabel tickLabel = new JLabel("Ticks: 0");
    private final JLabel elapsedLabel = new JLabel("Elapsed: 00:00:00");
    private int row;

    public AffinityParameterPanel(ExperimentConfig runtimeDefaults, Consumer<ExperimentConfig> applyAction,
            Runnable toggleAction, Runnable stepAction, Runnable resetAction) {
        super(new BorderLayout());
        this.runtimeDefaults = runtimeDefaults;
        this.applyAction = applyAction;
        overrides = new TreeMap<>(runtimeDefaults.affinityParameters().overrides());
        setBorder(new TitledBorder("Parameters"));
        setPreferredSize(new Dimension(330, 500));

        JButton stepButton = new JButton("Step");
        JButton resetButton = new JButton("Reset");
        runButton.addActionListener(event -> toggleAction.run());
        stepButton.addActionListener(event -> stepAction.run());
        resetButton.addActionListener(event -> resetAction.run());
        JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
        buttons.add(runButton);
        buttons.add(stepButton);
        buttons.add(resetButton);
        JPanel status = new JPanel(new GridLayout(1, 2, 8, 0));
        status.add(tickLabel);
        status.add(elapsedLabel);
        JPanel simulationControls = new JPanel(new BorderLayout(0, 6));
        simulationControls.add(buttons, BorderLayout.NORTH);
        simulationControls.add(status, BorderLayout.SOUTH);
        simulationControls.setBorder(new TitledBorder("Simulation"));
        add(simulationControls, BorderLayout.NORTH);
        add(new JScrollPane(parameters), BorderLayout.CENTER);

        addField("name", runtimeDefaults.name());
        addField("node_count", runtimeDefaults.nodeCount());
        addField("type_count", runtimeDefaults.affinityParameters().typeCount());
        addField("interaction_variation", runtimeDefaults.affinityParameters().variation());
        addField("interaction_seed", runtimeDefaults.affinityParameters().interactionSeed());
        addField("random_seed", runtimeDefaults.seed());
        addField("width", runtimeDefaults.width());
        addField("height", runtimeDefaults.height());
        addField("core_radius", runtimeDefaults.coreRadius());
        addField("interaction_radius", runtimeDefaults.interactionRadius());
        addField("core_strength", runtimeDefaults.coreStrength());
        addField("interaction_strength", runtimeDefaults.interactionStrength());
        addField("bias_scale", runtimeDefaults.affinityParameters().biasScale());
        addField("inner_same", runtimeDefaults.affinityParameters().innerSame());
        addField("inner_adjacent", runtimeDefaults.affinityParameters().innerAdjacent());
        addField("inner_two_steps", runtimeDefaults.affinityParameters().innerTwoSteps());
        addField("inner_opposite", runtimeDefaults.affinityParameters().innerOpposite());
        addField("outer_same", runtimeDefaults.affinityParameters().outerSame());
        addField("outer_adjacent", runtimeDefaults.affinityParameters().outerAdjacent());
        addField("outer_two_steps", runtimeDefaults.affinityParameters().outerTwoSteps());
        addField("outer_opposite", runtimeDefaults.affinityParameters().outerOpposite());
        addField("velocity_retention", runtimeDefaults.velocityRetention());
        addField("jitter", runtimeDefaults.jitter());
        addField("tick_millis", runtimeDefaults.tickMillis());

        JButton applyButton = new JButton("Apply");
        applyButton.addActionListener(event -> applyParameters());
        JButton defaultsButton = new JButton("Defaults");
        defaultsButton.addActionListener(event -> loadRuntimeDefaults());
        JButton saveButton = new JButton("Save");
        saveButton.addActionListener(event -> saveConfig());
        JButton vectorsButton = new JButton("Vectors");
        vectorsButton.addActionListener(event -> editVectors());
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
        actions.add(applyButton);
        actions.add(defaultsButton);
        actions.add(saveButton);
        actions.add(vectorsButton);
        add(actions, BorderLayout.SOUTH);
    }

    public void setRunning(boolean running) {
        runButton.setText(running ? "Stop" : "Start");
    }

    public void updateStatus(long tickCount, long elapsedMillis) {
        tickLabel.setText("Ticks: " + tickCount);
        long totalSeconds = elapsedMillis / 1000;
        long hours = totalSeconds / 3600;
        long minutes = totalSeconds / 60 % 60;
        long seconds = totalSeconds % 60;
        elapsedLabel.setText(String.format("Elapsed: %02d:%02d:%02d", hours, minutes, seconds));
    }

    private void addField(String name, Object defaultValue) {
        JTextField field = new JTextField(defaultValue.toString(), 12);
        fields.put(name, field);
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row++;
        constraints.insets = new Insets(5, 6, 2, 6);
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.gridx = 0;
        parameters.add(new JLabel(name), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        parameters.add(field, constraints);
        constraints.gridx = 0;
        constraints.gridy = row++;
        constraints.gridwidth = 2;
        constraints.insets = new Insets(0, 6, 5, 6);
        JLabel defaultLabel = new JLabel("Runtime default: " + defaultValue);
        defaultLabel.setForeground(new java.awt.Color(100, 100, 100));
        parameters.add(defaultLabel, constraints);
    }

    private void applyParameters() {
        try {
            applyAction.accept(readConfig());
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Invalid parameters",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Writes the sidebar values and hand-set pairs to a timestamped text file in the assets folder. */
    private void saveConfig() {
        try {
            readConfig();
            String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
            Path file = Path.of("v1_affinity_bias", "assets", "config-" + stamp + ".txt");
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            for (String name : fields.keySet()) {
                lines.add(name + "=" + text(name));
            }
            overrides.forEach((key, value) -> lines.add(key + "=" + value));
            Files.write(file, lines);
            JOptionPane.showMessageDialog(this, "Saved to " + file);
        } catch (IllegalArgumentException | IOException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Save failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editVectors() {
        try {
            Map<String, Double> edited = VectorEditor.edit(this, affinityParameters());
            if (edited != null) {
                overrides.clear();
                overrides.putAll(edited);
                applyParameters();
            }
        } catch (IllegalArgumentException exception) {
            JOptionPane.showMessageDialog(this, exception.getMessage(), "Invalid parameters",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private ExperimentConfig readConfig() {
        return new ExperimentConfig(
                text("name"), integer("node_count"), longValue("random_seed"),
                integer("width"), integer("height"), decimal("core_radius"),
                decimal("interaction_radius"), decimal("core_strength"),
                decimal("interaction_strength"), decimal("velocity_retention"),
                decimal("jitter"), affinityParameters(), integer("tick_millis"));
    }

    private void loadRuntimeDefaults() {
        fields.get("name").setText(runtimeDefaults.name());
        fields.get("node_count").setText(Integer.toString(runtimeDefaults.nodeCount()));
        fields.get("type_count").setText(Integer.toString(runtimeDefaults.affinityParameters().typeCount()));
        fields.get("interaction_variation").setText(Double.toString(runtimeDefaults.affinityParameters().variation()));
        fields.get("interaction_seed").setText(Long.toString(runtimeDefaults.affinityParameters().interactionSeed()));
        fields.get("random_seed").setText(Long.toString(runtimeDefaults.seed()));
        fields.get("width").setText(Integer.toString(runtimeDefaults.width()));
        fields.get("height").setText(Integer.toString(runtimeDefaults.height()));
        fields.get("core_radius").setText(Double.toString(runtimeDefaults.coreRadius()));
        fields.get("interaction_radius").setText(Double.toString(runtimeDefaults.interactionRadius()));
        fields.get("core_strength").setText(Double.toString(runtimeDefaults.coreStrength()));
        fields.get("interaction_strength").setText(Double.toString(runtimeDefaults.interactionStrength()));
        fields.get("bias_scale").setText(Double.toString(runtimeDefaults.affinityParameters().biasScale()));
        fields.get("inner_same").setText(Double.toString(runtimeDefaults.affinityParameters().innerSame()));
        fields.get("inner_adjacent").setText(Double.toString(runtimeDefaults.affinityParameters().innerAdjacent()));
        fields.get("inner_two_steps").setText(Double.toString(runtimeDefaults.affinityParameters().innerTwoSteps()));
        fields.get("inner_opposite").setText(Double.toString(runtimeDefaults.affinityParameters().innerOpposite()));
        fields.get("outer_same").setText(Double.toString(runtimeDefaults.affinityParameters().outerSame()));
        fields.get("outer_adjacent").setText(Double.toString(runtimeDefaults.affinityParameters().outerAdjacent()));
        fields.get("outer_two_steps").setText(Double.toString(runtimeDefaults.affinityParameters().outerTwoSteps()));
        fields.get("outer_opposite").setText(Double.toString(runtimeDefaults.affinityParameters().outerOpposite()));
        fields.get("velocity_retention").setText(Double.toString(runtimeDefaults.velocityRetention()));
        fields.get("jitter").setText(Double.toString(runtimeDefaults.jitter()));
        fields.get("tick_millis").setText(Integer.toString(runtimeDefaults.tickMillis()));
        overrides.clear();
        overrides.putAll(runtimeDefaults.affinityParameters().overrides());
    }

    private String text(String name) {
        return fields.get(name).getText().trim();
    }

    private int integer(String name) {
        return Integer.parseInt(text(name));
    }

    private long longValue(String name) {
        return Long.parseLong(text(name));
    }

    private double decimal(String name) {
        return Double.parseDouble(text(name));
    }

    private AffinityParameters affinityParameters() {
        return new AffinityParameters(decimal("bias_scale"), decimal("inner_same"),
                decimal("inner_adjacent"), decimal("inner_two_steps"), decimal("inner_opposite"),
                decimal("outer_same"), decimal("outer_adjacent"), decimal("outer_two_steps"),
                decimal("outer_opposite"), integer("type_count"), decimal("interaction_variation"),
                longValue("interaction_seed"), overrides);
    }
}
