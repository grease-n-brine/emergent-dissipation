package greasenbrine.staterule.ui.simulation;

import java.awt.Dimension;
import javax.swing.JFrame;

public class SimulationFrame {

    private final JFrame frame;

    public SimulationFrame() {
        frame = new JFrame("Staterule");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(800, 600));
        frame.setSize(new Dimension(800, 600));
        frame.setLocationRelativeTo(null);
    }

    public void start() {
        frame.setVisible(true);
    }
}
