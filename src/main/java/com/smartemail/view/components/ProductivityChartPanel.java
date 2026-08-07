package com.smartemail.view.components;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;

public class ProductivityChartPanel extends JPanel {

    private Map<String, Integer> dataMap;

    public ProductivityChartPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(500, 240));
    }

    public void setData(Map<String, Integer> data) {
        this.dataMap = data;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Panel background
        g2.setColor(new Color(33, 37, 43));
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, 16, 16));

        // Title
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString("Weekly Study Time & Focus Productivity (Minutes)", 20, 30);

        if (dataMap == null || dataMap.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            g2.drawString("No recent study sessions logged. Start a Focus session to track productivity!", 20, 120);
            g2.dispose();
            return;
        }

        int maxVal = dataMap.values().stream().max(Integer::compareTo).orElse(60);
        if (maxVal == 0) maxVal = 60;

        int chartX = 50;
        int chartY = 50;
        int chartW = w - 70;
        int chartH = h - 90;

        // Draw baseline grid
        g2.setColor(new Color(60, 64, 72));
        g2.drawLine(chartX, chartY + chartH, chartX + chartW, chartY + chartH);

        int count = dataMap.size();
        int barWidth = Math.max(20, (chartW / Math.max(1, count)) - 25);
        int index = 0;

        for (Map.Entry<String, Integer> entry : dataMap.entrySet()) {
            int val = entry.getValue();
            int barHeight = (int) (((double) val / maxVal) * chartH);

            int x = chartX + index * (barWidth + 25) + 15;
            int y = chartY + chartH - barHeight;

            // Bar Gradient
            GradientPaint barGradient = new GradientPaint(x, y, new Color(0, 198, 255), x, y + barHeight, new Color(0, 114, 255));
            g2.setPaint(barGradient);
            g2.fill(new RoundRectangle2D.Double(x, y, barWidth, barHeight, 8, 8));

            // Bar Value label
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            String valStr = val + "m";
            g2.drawString(valStr, x + (barWidth - g2.getFontMetrics().stringWidth(valStr)) / 2, Math.max(y - 5, chartY + 15));

            // Date label
            g2.setColor(new Color(170, 170, 170));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String dateStr = entry.getKey();
            if (dateStr.length() > 5) dateStr = dateStr.substring(5); // MM-DD
            g2.drawString(dateStr, x + (barWidth - g2.getFontMetrics().stringWidth(dateStr)) / 2, chartY + chartH + 18);

            index++;
        }

        g2.dispose();
    }
}
