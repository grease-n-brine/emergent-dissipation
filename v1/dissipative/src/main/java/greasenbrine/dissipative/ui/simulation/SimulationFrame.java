package greasenbrine.dissipative.ui.simulation;

import greasenbrine.dissipative.config.ExperimentConfig;
import greasenbrine.dissipative.simulation.NodeSimulation;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SimulationFrame extends JFrame {
    private final NodeSimulation simulation;
    private final NodeFieldPanel nodeFieldPanel;
    private final Timer timer;
    private boolean running;

    private static final ExperimentConfig CONFIG = new ExperimentConfig();

    public SimulationFrame() {
        super(CONFIG.getName());

        simulation = new NodeSimulation(CONFIG,
                                        CONFIG.getWidth(),
                                        CONFIG.getHeight());
        nodeFieldPanel = new NodeFieldPanel(simulation);
        running = true;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setMinimumSize(new Dimension(860, 560));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        controls.setBackground(new Color(242, 242, 238));
        controls.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                                                           new Color(220, 222, 218)));

        JButton pauseButton = createButton("Pause");
        pauseButton.addActionListener(event -> {
            running = !running;
            pauseButton.setText(running ? "Pause" : "Resume");
        });

        JButton stepButton = createButton("Step");
        stepButton.addActionListener(event -> {
            if (!running) {
                simulation.update();
                nodeFieldPanel.repaint();
            }
        });

        JButton resetButton = createButton("Reset");
        resetButton.addActionListener(event -> {
            simulation.reset();
            nodeFieldPanel.repaint();
        });

        controls.add(pauseButton);
        controls.add(stepButton);
        controls.add(resetButton);

        add(nodeFieldPanel, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);

        timer = new Timer(40, event -> {
            if (running) {
                simulation.update();
                nodeFieldPanel.repaint();
            }
        });
        timer.start();

        setSize(CONFIG.getWidth(), CONFIG.getHeight() + 60);
        setLocationRelativeTo(null);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusable(false);
        button.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        button.setForeground(new Color(55, 58, 63));
        button.setBackground(new Color(250, 250, 247));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(205, 207, 202)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return button;
    }

    public void start() {
        setVisible(true);
    }
}