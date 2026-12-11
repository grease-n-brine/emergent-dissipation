package greasenbrine.staterule.ui.simulation;

import greasenbrine.shared.structures.Entity;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

public class GridPanel extends JPanel {
    private final SimulationGrid<? extends Entity> grid;

    public GridPanel(SimulationGrid<? extends Entity> grid) {
        this.grid = grid;
        setBackground(new Color(250, 250, 247));
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();
        g.setColor(new Color(220, 220, 215));

        double scaleX = getWidth() / grid.getWidth();
        double scaleY = getHeight() / grid.getHeight();
        double scaledCellSizeX = grid.getCellSize() * scaleX;
        double scaledCellSizeY = grid.getCellSize() * scaleY;

        for (int column = 0; column <= grid.getColumnCount(); column++) {
            int x = (int) Math.round(column * scaledCellSizeX);
            g.drawLine(x, 0, x, getHeight());
        }
        for (int row = 0; row <= grid.getRowCount(); row++) {
            int y = (int) Math.round(row * scaledCellSizeY);
            g.drawLine(0, y, getWidth(), y);
        }

        g.dispose();
    }
}
