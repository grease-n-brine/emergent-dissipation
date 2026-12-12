package greasenbrine.elementary.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.elementary.config.ExperimentConfig;
import greasenbrine.elementary.rule.ElementaryRule;
import greasenbrine.elementary.simulation.history.SpaceTimeHistory;
import greasenbrine.elementary.simulation.world.ElementaryWorld1D;

public class SimulationFrame {
    private final ExperimentConfig config;
    private final ElementaryWorld1D world;
    private final SpaceTimeHistory history;
    private final SpaceTimePanel spaceTimePanel;
    private final JLabel status;
    private final JFrame frame;
    private final Timer timer;

    public SimulationFrame() {
        config = new ExperimentConfig();
        world = new ElementaryWorld1D(
                config.getWidth(),
                config.getBoundaryPolicy(),
                new ElementaryRule(config.getRule()));
        history = new SpaceTimeHistory(config.getGenerations());
        seed();

        spaceTimePanel = new SpaceTimePanel(history, world.getWidth(), config.getCellSize());
        status = new JLabel();

        JButton pauseButton = new JButton("Pause");
        JButton stepButton = new JButton("Step");
        JButton resetButton = new JButton("Reset");

        timer = new Timer(config.getTickMillis(), event -> advance());
        timer.setCoalesce(true);

        pauseButton.addActionListener(event -> {
            if (timer.isRunning()) {
                timer.stop();
                pauseButton.setText("Resume");
            } else {
                timer.start();
                pauseButton.setText("Pause");
            }
        });
        stepButton.addActionListener(event -> advance());
        resetButton.addActionListener(event -> {
            seed();
            refresh();
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(pauseButton);
        controls.add(stepButton);
        controls.add(resetButton);
        controls.add(status);

        frame = new JFrame(config.getName() + " (Rule " + world.getRule().number() + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(spaceTimePanel, BorderLayout.CENTER);
        frame.add(controls, BorderLayout.SOUTH);
        frame.pack();
        frame.setLocationRelativeTo(null);
        refresh();
    }

    public void start() {
        frame.setVisible(true);
        timer.start();
    }

    private void advance() {
        world.step();
        history.record(world.snapshot());
        refresh();
    }

    private void seed() {
        switch (config.getStart()) {
            case "random" -> world.randomize(config.getRandomSeed(), config.getDensity());
            case "right" -> world.seedSingle(world.getWidth() - 1);
            default -> world.seedSingle(world.getWidth() / 2);
        }
        history.clear();
        history.record(world.snapshot());
    }

    private void refresh() {
        status.setText("Generation " + world.getGeneration());
        spaceTimePanel.repaint();
    }
}
