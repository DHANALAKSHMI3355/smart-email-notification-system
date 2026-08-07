package com.smartemail.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

public class CircularProgress extends JPanel {

    private double progress = 0.0; // 0.0 to 1.0
    private String centerText = "25:00";
    private Color ringColor = new Color(0, 122, 255);

    public CircularProgress() {
        setOpaque(false);
        setPreferredSize(new Dimension(200, 200));
    }

    public void setProgress(double progress, String centerText) {
        this.progress = Math.min(1.0, Math.max(0.0, progress));
        this.centerText = centerText;
        repaint();
    }

    public void setRingColor(Color color) {
        this.ringColor = color;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = Math.min(getWidth(), getHeight()) - 20;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        int strokeWidth = 14;

        // Background track
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(50, 54, 62));
        g2.drawOval(x + strokeWidth / 2, y + strokeWidth / 2, size - strokeWidth, size - strokeWidth);

        // Progress arc
        double angle = 360 * progress;
        g2.setColor(ringColor);
        g2.draw(new Arc2D.Double(x + strokeWidth / 2, y + strokeWidth / 2, size - strokeWidth, size - strokeWidth, 90, -angle, Arc2D.OPEN));

        // Center text
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
        FontMetrics fm = g2.getFontMetrics();
        int textWidth = fm.stringWidth(centerText);
        int textHeight = fm.getAscent();
        g2.drawString(centerText, (getWidth() - textWidth) / 2, (getHeight() + textHeight / 2) / 2 - 4);

        g2.dispose();
    }
}
