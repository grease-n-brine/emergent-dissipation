package greasenbrine.life.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.life.config.ExperimentConfig;
import greasenbrine.life.rule.LifeRule;
import greasenbrine.life.simulation.world.LifeWorld2D;
import greasenbrine.life.structures.pattern.Pattern;

public class SimulationFrame {
    private final ExperimentConfig config;
    private final LifeWorld2D world;
    private final GridPanel gridPanel;
    private final JLabel status;
    private final JFrame frame;
    private final Timer timer;

    public SimulationFrame() {
        config = new ExperimentConfig();
        world = new LifeWorld2D(
                config.getWidth(),
                config.getHeight(),
                config.getBoundaryPolicy(),
                LifeRule.parse(config.getRule()));
        seed();

        gridPanel = new GridPanel(world, config.getCellSize());
        status = new JLabel();

        JButton pauseButton = new JButton("Pause");
        JButton stepButton = new JButton("Step");
        JButton resetButton = new JButton("Reset");
        JButton clearButton = new JButton("Clear");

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
        clearButton.addActionListener(event -> {
            world.clear();
            refresh();
        });

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(pauseButton);
        controls.add(stepButton);
        controls.add(resetButton);
        controls.add(clearButton);
        controls.add(status);

        frame = new JFrame(config.getName() + " (" + world.getRule().toNotation() + ")");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(gridPanel, BorderLayout.CENTER);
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
        refresh();
    }

    private void seed() {
        world.clear();
        if (config.getPattern().equalsIgnoreCase("random")) {
            world.randomize(config.getRandomSeed(), config.getDensity());
            return;
        }
        Pattern pattern = Pattern.named(config.getPattern());
        world.stamp(
                pattern,
                (world.getWidth() - pattern.getWidth()) / 2,
                (world.getHeight() - pattern.getHeight()) / 2);
    }

    private void refresh() {
        status.setText("Generation " + world.getGeneration()
                + "   Population " + world.getPopulation());
        gridPanel.repaint();
    }
}
