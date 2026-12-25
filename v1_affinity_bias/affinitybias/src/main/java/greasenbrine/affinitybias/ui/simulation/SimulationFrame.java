package greasenbrine.affinitybias.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.Timer;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;

public final class SimulationFrame extends JFrame {
    private final NodeSimulation simulation;
    private final NodeFieldPanel view;
    private final Timer timer;

    public SimulationFrame(ExperimentConfig config) {
        super(config.name());
        simulation = new NodeSimulation(config);
        view = new NodeFieldPanel(simulation, config.width(), config.height());
        AffinityParameterPanel parameters = new AffinityParameterPanel(config, this::applyConfig);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, view, parameters);
        split.setResizeWeight(0.82);
        split.setOneTouchExpandable(true);
        add(split, BorderLayout.CENTER);

        JButton pause = new JButton("Pause");
        JButton step = new JButton("Step");
        JButton reset = new JButton("Reset");
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(pause);
        controls.add(step);
        controls.add(reset);
        add(controls, BorderLayout.SOUTH);

        timer = new Timer(config.tickMillis(), event -> advance());
        timer.setCoalesce(true);
        pause.addActionListener(event -> {
            if (timer.isRunning()) {
                timer.stop();
                pause.setText("Resume");
            } else {
                timer.start();
                pause.setText("Pause");
            }
        });
        step.addActionListener(event -> advance());
        reset.addActionListener(event -> {
            simulation.reset();
            view.repaint();
        });

        pack();
        setLocationRelativeTo(null);
    }

    public void start() {
        setVisible(true);
        timer.start();
    }

    private void advance() {
        simulation.update();
        view.repaint();
    }

    private void applyConfig(ExperimentConfig config) {
        simulation.reconfigure(config);
        view.setWorldSize(config.width(), config.height());
        setTitle(config.name());
        timer.setDelay(config.tickMillis());
        timer.setInitialDelay(config.tickMillis());
        view.repaint();
    }
}
