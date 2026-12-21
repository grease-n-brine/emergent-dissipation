package greasenbrine.briansbrain.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.briansbrain.config.ExperimentConfig;
import greasenbrine.briansbrain.simulation.world.BrainWorld2D;
import greasenbrine.briansbrain.structures.cell.CellState;

public class SimulationFrame {
    private final ExperimentConfig config;
    private final BrainWorld2D world;
    private final GridPanel gridPanel;
    private final JLabel status;
    private final JFrame frame;
    private final Timer timer;

    public SimulationFrame() {
        config = new ExperimentConfig();
        world = new BrainWorld2D(config.getWidth(), config.getHeight(), config.getBoundaryPolicy());
        world.randomize(config.getRandomSeed(), config.getDensity());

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
            world.randomize(config.getRandomSeed(), config.getDensity());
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

        frame = new JFrame(config.getName());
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

    private void refresh() {
        status.setText("Generation " + world.getGeneration()
                + "   Firing " + world.count(CellState.FIRING)
                + "   Refractory " + world.count(CellState.REFRACTORY));
        gridPanel.repaint();
    }
}
