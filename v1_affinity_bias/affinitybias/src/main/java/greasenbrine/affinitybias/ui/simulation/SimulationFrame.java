package greasenbrine.affinitybias.ui.simulation;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JSplitPane;
import javax.swing.Timer;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;

public final class SimulationFrame extends JFrame {
    private final NodeSimulation simulation;
    private final NodeFieldPanel view;
    private final Timer timer;
    private final AffinityParameterPanel parameters;
    private long accumulatedRunNanos;
    private long runStartedAtNanos;

    public SimulationFrame(ExperimentConfig config) {
        super(config.name());
        simulation = new NodeSimulation(config);
        view = new NodeFieldPanel(simulation, config.width(), config.height());
        timer = new Timer(config.tickMillis(), event -> advance());
        timer.setCoalesce(true);
        parameters = new AffinityParameterPanel(
                config,
                newConfig -> applyConfig(newConfig),
                this::toggleSimulation,
                this::advance,
                this::resetSimulation);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, view, parameters);
        split.setResizeWeight(0.82);
        split.setOneTouchExpandable(true);
        add(split, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    public void start() {
        setVisible(true);
        startSimulation();
    }

    private void advance() {
        simulation.update();
        view.repaint();
        updateStatus();
    }

    private void toggleSimulation() {
        if (timer.isRunning()) {
            accumulatedRunNanos += System.nanoTime() - runStartedAtNanos;
            timer.stop();
            parameters.setRunning(false);
        } else {
            startSimulation();
        }
        updateStatus();
    }

    private void startSimulation() {
        if (!timer.isRunning()) {
            runStartedAtNanos = System.nanoTime();
            timer.start();
            parameters.setRunning(true);
        }
    }

    private void resetSimulation() {
        simulation.reset();
        accumulatedRunNanos = 0;
        if (timer.isRunning()) {
            runStartedAtNanos = System.nanoTime();
        }
        view.repaint();
        updateStatus();
    }

    private void updateStatus() {
        long elapsedNanos = accumulatedRunNanos;
        if (timer.isRunning()) {
            elapsedNanos += System.nanoTime() - runStartedAtNanos;
        }
        parameters.updateStatus(simulation.getTickCount(), elapsedNanos / 1_000_000);
    }

    /** Restarts the run with the settings from the sidebar. */
    private void applyConfig(ExperimentConfig config) {
        simulation.reconfigure(config);
        accumulatedRunNanos = 0;
        if (timer.isRunning()) {
            runStartedAtNanos = System.nanoTime();
        }
        view.setWorldSize(config.width(), config.height());
        pack();
        setTitle(config.name());
        timer.setDelay(config.tickMillis());
        timer.setInitialDelay(config.tickMillis());
        view.repaint();
        updateStatus();
    }
}
