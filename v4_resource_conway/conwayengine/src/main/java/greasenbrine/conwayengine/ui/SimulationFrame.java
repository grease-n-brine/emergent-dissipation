package greasenbrine.conwayengine.ui;

import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.util.SplittableRandom;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import greasenbrine.conwayengine.rule.ConwayRule;
import greasenbrine.conwayengine.structures.Environment;
import greasenbrine.conwayengine.structures.parameters.CellGainParameters;
import greasenbrine.conwayengine.structures.parameters.DiffusionParameters;
import greasenbrine.conwayengine.ui.simulation.ActivityGridPanel;
import greasenbrine.conwayengine.ui.simulation.EnergyHeatmapPanel;

/** Displays Conway activity and substrate energy side by side. */
public class SimulationFrame {
    private static final int GRID_SIZE = 100;
    private static final int BUFFER_WIDTH = 50;
    private static final int CELL_SIZE = 3;
    private static final int TICK_MILLIS = 100;

    private final Environment environment;
    private final ActivityGridPanel activityPanel;
    private final EnergyHeatmapPanel energyPanel;
    private final JFrame frame;
    private final Timer timer;

    /** Creates the simulation, random initial state, panels, and update timer. */
    public SimulationFrame() {
        environment = createEnvironment();
        seed();
        activityPanel = new ActivityGridPanel(environment, CELL_SIZE);
        energyPanel = new EnergyHeatmapPanel(environment, CELL_SIZE);
        frame = new JFrame("Conway Engine");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(1, 2));
        frame.add(activityPanel);
        frame.add(energyPanel);
        bindStartKey();
        frame.pack();
        frame.setLocationRelativeTo(null);
        timer = new Timer(TICK_MILLIS, event -> update());
        timer.setCoalesce(true);
        refresh();
    }

    /** Shows the window and begins timed simulation updates. */
    public void start() {
        frame.setVisible(true);
    }

    /** Starts the timer when Space is pressed. */
    private void bindStartKey() {
        InputMap inputMap = frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = frame.getRootPane().getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "startSimulation");
        actionMap.put("startSimulation", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent event) {
                timer.start();
            }
        });
    }

    /** Creates the buffered M0 Conway environment used by both panels. */
    private Environment createEnvironment() {
        return new Environment(GRID_SIZE, GRID_SIZE, BUFFER_WIDTH, ConwayRule.CONWAY,
                Environment.Model.M0, new DiffusionParameters(0.02),
                new CellGainParameters(0.05, 1.5));
    }

    /** Randomizes visible activity and substrate energy for an initial run. */
    private void seed() {
        SplittableRandom random = new SplittableRandom();
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int column = 0; column < GRID_SIZE; column++) {
                environment.setAlive(row, column, random.nextDouble() < 0.50);
                environment.setSubstrateEnergy(row, column, random.nextDouble() * 5.0);
            }
        }
    }

    /** Advances the environment once and schedules both panels for repainting. */
    private void update() {
        environment.step();
        refresh();
    }

    /** Requests both panels to draw the latest environment state. */
    private void refresh() {
        activityPanel.repaint();
        energyPanel.repaint();
    }
}