package greasenbrine.staterule.ui.simulation;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.SplittableRandom;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import greasenbrine.staterule.config.ExperimentConfig;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.LangtonsAnt;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;

public class SimulationFrame {

    private final ExperimentConfig config;
    private final JFrame frame;
    private final JLabel status;
    private final Timer timer;
    private DiscreteWorld2D world;
    private WorldPanel view;
    private long tick;

    public SimulationFrame() {
        config = new ExperimentConfig();
        status = new JLabel();

        frame = new JFrame(config.getName());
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
        world = new DiscreteWorld2D(config.getWidth(), config.getHeight());
        populateAgents();
        tick = 0;

        if (view != null) {
            frame.remove(view);
        }
        view = new WorldPanel(world, config.getCellSize());
        frame.add(view, BorderLayout.CENTER);
        frame.revalidate();
        refresh();
    }

    private void populateAgents() {
        int count = config.getAgentCount();
        MovementDirection2D[] directions = MovementDirection2D.values();
        SplittableRandom random = new SplittableRandom(config.getRandomSeed());
        LangtonsAnt langtonsAnt = new LangtonsAnt();

        for (int index = 0; index < count; index++) {
            int x;
            int y;
            MovementDirection2D direction;

            if (count == 1) {
                x = world.getWidth() / 2;
                y = world.getHeight() / 2;
                direction = MovementDirection2D.NORTH;
            } else {
                x = random.nextInt(world.getWidth());
                y = random.nextInt(world.getHeight());
                direction = directions[random.nextInt(directions.length)];
            }

            long agentId = index + 1L;
            Agent agent = new Agent(agentId, x, y, direction, langtonsAnt);
            world.addAgent(agent);
        }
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
