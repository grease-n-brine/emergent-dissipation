package greasenbrine.nonequilibrium.ui;

import javax.swing.JFrame;

public class SimulationFrame extends JFrame {
    
    public SimulationFrame() {
        setTitle("Nonequilibrium Particle-Based Self-Organizing Systems");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void start() {
        setVisible(true);
    }
}
