package greasenbrine.conwayengine.ui.simulation;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

final class EnergyGradientLegend extends JPanel {
    private static final int MARGIN = 12;
    private static final int BAR_HEIGHT = 10;

    EnergyGradientLegend(int width) {
        setPreferredSize(new Dimension(width, 48));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D drawing = (Graphics2D) graphics.create();

        try {
            int barWidth = Math.max(1, getWidth() - 2 * MARGIN);
            int barY = 16;
            drawing.setColor(Color.DARK_GRAY);
            drawing.drawString("Normalized energy", MARGIN, 12);
            drawing.setPaint(new GradientPaint(
                    MARGIN, barY, EnergyGradient.LOW,
                    MARGIN + barWidth, barY, EnergyGradient.HIGH));
            drawing.fillRect(MARGIN, barY, barWidth, BAR_HEIGHT);
            drawing.setPaint(Color.DARK_GRAY);
            drawing.drawRect(MARGIN, barY, barWidth, BAR_HEIGHT);
            drawing.drawString("0", MARGIN, 42);
            String maximum = "1.0";
            int labelX = MARGIN + barWidth - drawing.getFontMetrics().stringWidth(maximum);
            drawing.drawString(maximum, labelX, 42);
        } finally {
            drawing.dispose();
        }
    }
}