package greasenbrine.affinitybias.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.affinitybias.config.ExperimentConfig;
import greasenbrine.affinitybias.simulation.NodeSimulation;

public final class SimulationFrame extends JFrame {
    private static final int TIMER_DELAY_MILLIS = 5;

    private final NodeSimulation simulation;
    private final NodeFieldPanel view;
    private final JLabel status;
    private final Timer timer;

    public SimulationFrame(ExperimentConfig config) {
        this(config, false);
    }

    public SimulationFrame(ExperimentConfig config, boolean seededAffinityBias) {
        super(config.name());
        simulation = new NodeSimulation(config, seededAffinityBias);
        view = new NodeFieldPanel(simulation, config.width(), config.height());
        status = new JLabel();
        timer = new Timer(TIMER_DELAY_MILLIS, event -> tick());
        timer.setCoalesce(true);

        JButton pauseButton = new JButton("Pause");
        JButton stepButton = new JButton("Step");
        JButton resetButton = new JButton("Reset");
        pauseButton.addActionListener(event -> {
            if (timer.isRunning()) {
                timer.stop();
                pauseButton.setText("Resume");
            } else {
                timer.start();
                pauseButton.setText("Pause");
            }
        });
        stepButton.addActionListener(event -> tick());
        resetButton.addActionListener(event -> resetSimulation());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(pauseButton);
        controls.add(stepButton);
        controls.add(resetButton);
        controls.add(status);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(view, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        updateStatus();
    }

    public void start() {
        timer.start();
        setVisible(true);
    }

    private void tick() {
        simulation.tick();
        view.repaint();
        updateStatus();
    }

    private void resetSimulation() {
        simulation.reset();
        view.repaint();
        updateStatus();
    }

    private void updateStatus() {
        status.setText("Tick " + simulation.getTickCount()
                + "   Nodes " + simulation.getNodes().size());
    }
}
