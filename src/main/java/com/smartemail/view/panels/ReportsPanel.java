package com.smartemail.view.panels;

import com.smartemail.controller.ReportController;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class ReportsPanel extends JPanel {

    private final ReportController reportController;

    private JComboBox<String> reportTypeCombo;
    private JTextArea previewArea;

    public ReportsPanel(ReportController rc) {
        this.reportController = rc;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel("Analytics & PDF Reports Generator");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));

        JPanel controlBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlBox.setOpaque(false);

        String[] reportTypes = {"Daily Report", "Weekly Report", "Monthly Report"};
        reportTypeCombo = new JComboBox<>(reportTypes);

        JButton previewBtn = new JButton("Generate Report Preview");
        previewBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        previewBtn.addActionListener(e -> generatePreview());

        JButton exportPdfBtn = new JButton("📄 Export to PDF File");
        exportPdfBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        exportPdfBtn.setBackground(new Color(220, 53, 69));
        exportPdfBtn.setForeground(Color.WHITE);
        exportPdfBtn.addActionListener(e -> exportPdf());

        controlBox.add(new JLabel("Report Time Horizon:"));
        controlBox.add(reportTypeCombo);
        controlBox.add(previewBtn);
        controlBox.add(exportPdfBtn);

        previewArea = new JTextArea();
        previewArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        previewArea.setEditable(false);
        previewArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(previewArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Executive Summary Preview"));

        add(titleLbl, BorderLayout.NORTH);
        add(controlBox, BorderLayout.SOUTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void refreshData() {
        generatePreview();
    }

    private void generatePreview() {
        String type = (String) reportTypeCombo.getSelectedItem();
        previewArea.setText(String.format("""
            =================================================================================
                            SMART EMAIL & MESSAGE NOTIFICATION SYSTEM
                                   %s EXECUTIVE SUMMARY
            =================================================================================

            [1] OVERVIEW METRICS:
            ---------------------------------------------------------------------------------
            • Period Horizon: %s
            • High Priority Emails Filtered: Active
            • System Security Status: Operational
            • PDF Export Engine: Apache PDFBox Ready

            [2] RECOMMENDATIONS FOR STUDENT FOCUS:
            ---------------------------------------------------------------------------------
            • Review Placement Cell notifications immediately to avoid missing deadlines.
            • Ensure pending tasks with HIGH priority are completed prior to due dates.
            • Maintain at least 120 minutes of Pomodoro Focus study sessions daily.

            Click 'Export to PDF File' below to generate and save a formatted PDF report.
            =================================================================================
            """, type.toUpperCase(), type));
    }

    private void exportPdf() {
        String type = (String) reportTypeCombo.getSelectedItem();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save PDF Report");
        fileChooser.setSelectedFile(new File(type.toLowerCase().replace(" ", "_") + "_summary.pdf"));

        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            if (!fileToSave.getAbsolutePath().endsWith(".pdf")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".pdf");
            }

            try {
                File exported = reportController.exportPdfReport(type, fileToSave);
                JOptionPane.showMessageDialog(this, "PDF Report exported successfully!\nLocation: " + exported.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Failed to export PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
