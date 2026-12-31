package greasenbrine.boids.ui.simulation;

import javax.swing.JFrame;

public final class SimulationFrame extends JFrame {
    public SimulationFrame() {
        super("Boids");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }

    public void start() {
        setVisible(true);
    }
}
