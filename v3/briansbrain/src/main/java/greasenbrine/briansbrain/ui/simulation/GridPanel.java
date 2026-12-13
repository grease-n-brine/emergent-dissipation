package greasenbrine.briansbrain.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import greasenbrine.briansbrain.simulation.world.BrainWorld2D;
import greasenbrine.briansbrain.structures.cell.CellState;

public class GridPanel extends JPanel {
    private static final Color READY_COLOR = new Color(250, 250, 247);
    private static final Color FIRING_COLOR = new Color(35, 55, 75);
    private static final Color REFRACTORY_COLOR = new Color(120, 160, 200);

    private final BrainWorld2D world;
    private final int cellSize;

    public GridPanel(BrainWorld2D world, int cellSize) {
        this.world = world;
        this.cellSize = cellSize;
        setBackground(READY_COLOR);
        setPreferredSize(new Dimension(world.getWidth() * cellSize, world.getHeight() * cellSize));

        MouseAdapter painter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                fire(event);
            }

            @Override
            public void mouseDragged(MouseEvent event) {
                fire(event);
            }
        };
        addMouseListener(painter);
        addMouseMotionListener(painter);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();

        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                CellState state = world.getState(x, y);
                if (state == CellState.READY) {
                    continue;
                }
                g.setColor(state == CellState.FIRING ? FIRING_COLOR : REFRACTORY_COLOR);
                g.fillRect(x * cellSize, y * cellSize, cellSize, cellSize);
            }
        }

        g.dispose();
    }

    private void fire(MouseEvent event) {
        int x = event.getX() / cellSize;
        int y = event.getY() / cellSize;
        if (world.contains(x, y)) {
            world.setState(x, y, CellState.FIRING);
            repaint();
        }
    }
}
