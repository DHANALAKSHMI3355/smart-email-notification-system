package com.smartemail.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class MetricCard extends JPanel {

    private final JLabel valueLabel;
    private final JLabel titleLabel;
    private final Color accentColor;

    public MetricCard(String title, String initialValue, Color accentColor) {
        this.accentColor = accentColor;
        setLayout(new BorderLayout(10, 10));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(new Color(170, 170, 170));

        valueLabel = new JLabel(initialValue);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(Color.WHITE);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(String val) {
        valueLabel.setText(val);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Card background
        g2.setColor(new Color(40, 44, 52));
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 16, 16));

        // Top accent line
        g2.setColor(accentColor);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, 5, 8, 8));

        g2.dispose();
        super.paintComponent(g);
    }
}
