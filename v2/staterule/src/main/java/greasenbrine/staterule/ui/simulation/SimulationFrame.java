package greasenbrine.staterule.ui.simulation;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.Timer;

import greasenbrine.staterule.motion.MovementAction2D;
import greasenbrine.staterule.motion.MovementDirection2D;
import greasenbrine.staterule.rule.Rule;
import greasenbrine.staterule.rule.RuleOutcome;
import greasenbrine.staterule.simulation.world.DiscreteWorld2D;
import greasenbrine.staterule.structures.agent.Agent;
import greasenbrine.staterule.structures.cell.CellState;

public class SimulationFrame {

    private final JFrame frame;
    private final DiscreteWorld2D world;
    private final GridPanel gridPanel;
    private final Timer timer;

    public SimulationFrame() {
        world = new DiscreteWorld2D(101, 101);
        Rule activateAndTurnRight = (agent, cell) -> {
            if (cell.isDisabled() && cell.getMagnitude() == 0.0) {
                return RuleOutcome.moveAndUpdate(
                        MovementAction2D.TURN_RIGHT_AND_FORWARD,
                        CellState.ACTIVATED,
                        0.0);
            }
            return RuleOutcome.none();
        };
        Rule deactivateAndTurnLeft = (agent, cell) -> {
            if (cell.isActivated()) {
                return RuleOutcome.moveAndUpdate(
                        MovementAction2D.TURN_LEFT_AND_FORWARD,
                        CellState.DISABLED,
                        0.0);
            }
            return RuleOutcome.none();
        };
        Agent agent = new Agent(
                1,
                50,
                50,
                MovementDirection2D.NORTH,
                activateAndTurnRight,
                deactivateAndTurnLeft);
        world.addAgent(agent);
        gridPanel = new GridPanel(world, agent);
        frame = new JFrame("StateRule: One Agent");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setSize(new Dimension(800, 600));
        frame.setLocationRelativeTo(null);
        frame.setContentPane(gridPanel);
        timer = new Timer(650, event -> {
            world.step();
            gridPanel.repaint();
        });
        timer.setCoalesce(true);
    }

    public void start() {
        timer.start();
        frame.setVisible(true);
    }
}
