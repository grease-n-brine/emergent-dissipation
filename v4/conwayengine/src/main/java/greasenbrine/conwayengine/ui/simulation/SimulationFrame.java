package greasenbrine.conwayengine.ui.simulation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.SplittableRandom;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import greasenbrine.conwayengine.rule.ConwayRule;
import greasenbrine.conwayengine.structures.Environment;
import greasenbrine.conwayengine.structures.parameters.CellGainParameters;
import greasenbrine.conwayengine.structures.parameters.DiffusionParameters;

public class SimulationFrame {
    private static final int GRID_SIZE = 200;
    private static final int BUFFER_WIDTH = 100;
    private static final int CELL_SIZE = 3;
    private static final int TICK_MILLIS = 100;
    private static final int LEGEND_HEIGHT = 48;
    private final Environment environment;
    private final ActivityGridPanel activityPanel;
    private final EnergyHeatmapPanel energyPanel;
    private final JFrame frame;
    private final Timer timer;

    public SimulationFrame() {
        environment = createEnvironment();
        seed();
        activityPanel = new ActivityGridPanel(environment, CELL_SIZE);
        energyPanel = new EnergyHeatmapPanel(environment, CELL_SIZE);
        frame = new JFrame("Conway Engine");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(createDiagrams());
        frame.pack();
        frame.setLocationRelativeTo(null);
        timer = new Timer(TICK_MILLIS, event -> update());
        timer.setCoalesce(true);
        refresh();
    }

    public void start() {
        frame.setVisible(true);
        timer.start();
    }

    private Environment createEnvironment() {
        return new Environment(GRID_SIZE, GRID_SIZE, BUFFER_WIDTH, ConwayRule.CONWAY,
                Environment.Model.M0, new DiffusionParameters(0.02),
                new CellGainParameters(0.05, 1.5));
    }

    private JPanel createDiagrams() {
        int diagramWidth = GRID_SIZE * CELL_SIZE;
        JPanel diagrams = new JPanel(new GridLayout(1, 2, 12, 0));
        diagrams.add(createDiagram("Activity", activityPanel,
            new JLabel("Black: alive    White: dead", SwingConstants.CENTER)));
        diagrams.add(createDiagram("Substrate energy", energyPanel,
            new EnergyGradientLegend(diagramWidth)));
        return diagrams;
    }

    private JPanel createDiagram(String title, JPanel grid, JComponent legend) {
        legend.setPreferredSize(new Dimension(GRID_SIZE * CELL_SIZE, LEGEND_HEIGHT));
        JPanel diagram = new JPanel(new BorderLayout(0, 4));
        diagram.setBorder(BorderFactory.createTitledBorder(title));
        diagram.add(legend, BorderLayout.NORTH);
        diagram.add(grid, BorderLayout.CENTER);
        return diagram;
    }

    private void seed() {
        SplittableRandom random = new SplittableRandom();
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int column = 0; column < GRID_SIZE; column++) {
                environment.setAlive(row, column, random.nextDouble() < 0.25);
                environment.setSubstrateEnergy(row, column, random.nextDouble(5.0));
            }
        }
    }

    private void update() {
        environment.step();
        refresh();
    }

    private void refresh() {
        activityPanel.repaint();
        energyPanel.repaint();
    }
}