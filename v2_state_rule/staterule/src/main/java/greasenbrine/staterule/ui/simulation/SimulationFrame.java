package greasenbrine.staterule.ui.simulation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.staterule.config.ExperimentConfig;
import greasenbrine.staterule.simulation.scenario.Scenario;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.AgentKind;

public class SimulationFrame {

    private final ExperimentConfig config;
    private final Scenario scenario;
    private final JFrame frame;
    private final JLabel status;
    private final Timer timer;
    private DiscreteWorld2D world;
    private JComponent view;
    private long tick;

    public SimulationFrame() {
        config = new ExperimentConfig();
        scenario = Scenario.named(config.getScenario());
        status = new JLabel();

        frame = new JFrame(config.getName() + ": " + config.getScenario());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        JButton pauseButton = new JButton("Pause");
        JButton stepButton = new JButton("Step");
        JButton resetButton = new JButton("Reset");

        timer = new Timer(config.getTickMillis(), event -> advance(config.getStepsPerTick()));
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
        stepButton.addActionListener(event -> advance(1));
        resetButton.addActionListener(event -> build());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.add(pauseButton);
        controls.add(stepButton);
        controls.add(resetButton);
        controls.add(status);
        frame.add(controls, BorderLayout.SOUTH);

        build();
        frame.pack();
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        timer.start();
        frame.setVisible(true);
    }

    private void build() {
        world = new DiscreteWorld2D(config.getWidth(), config.getHeight(), config.getBoundaryPolicy());
        Map<Long, AgentKind> kinds = scenario.populate(world, config);
        tick = 0;

        if (view != null) {
            frame.remove(view);
        }
        if (config.isFollowView()) {
            view = new GridPanel(world, world.getAgents().get(0));
            view.setPreferredSize(new Dimension(630, 630));
        } else {
            view = new WorldPanel(world, kinds, config.getCellSize());
        }
        frame.add(view, BorderLayout.CENTER);
        frame.revalidate();
        refresh();
    }

    private void advance(int steps) {
        for (int step = 0; step < steps; step++) {
            world.step();
        }
        tick += steps;
        refresh();
    }

    private void refresh() {
        status.setText("Tick " + tick
                + "   Agents " + world.getAgents().size()
                + "   Activated " + world.countActivated());
        view.repaint();
    }
}
