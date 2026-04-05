package com.srms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentProfile extends JFrame {
    private static final long serialVersionUID = 1L;

    public StudentProfile(String studentId) {
        setTitle("Student Portal - ID: " + studentId);
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // --- 1. TOP PANEL: PROFILE SUMMARY ---
        JPanel infoPanel = new JPanel(new GridLayout(2, 2, 20, 10));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Academic & Fee Status"));
        infoPanel.setBackground(new Color(240, 248, 255));

        JLabel lblClass = new JLabel("Class: ");
        JLabel lblSection = new JLabel("Section: ");
        JLabel lblBacklogs = new JLabel("Backlogs: ");
        JLabel lblFees = new JLabel("Fee Due: ");

        infoPanel.add(lblClass); infoPanel.add(lblSection);
        infoPanel.add(lblBacklogs); infoPanel.add(lblFees);
        add(infoPanel, BorderLayout.NORTH);

        // --- 2. CENTER PANEL: MARKS TABLE ---
        String[] columns = {"Subject", "Marks", "Grade", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- 3. BOTTOM PANEL: LOGOUT ---
        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> {
            this.dispose();
            new Login().setVisible(true);
        });
        add(btnLogout, BorderLayout.SOUTH);

        // --- 4. DATABASE FETCHING ---
        try (Connection con = DBConnection.getConnection()) {
            // Fetch Info
            PreparedStatement ps1 = con.prepareStatement("SELECT * FROM students WHERE student_id=?");
            ps1.setString(1, studentId);
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) {
                lblClass.setText("Class: " + rs1.getString("class"));
                lblSection.setText("Section: " + rs1.getString("section"));
                lblBacklogs.setText("Backlogs: " + rs1.getInt("backlogs"));
                double due = rs1.getDouble("total_fee") - rs1.getDouble("fee_paid");
                lblFees.setText("Fee Due: ₹" + due);
            }

            // Fetch Marks
            PreparedStatement ps2 = con.prepareStatement("SELECT * FROM marks WHERE student_id=?");
            ps2.setString(1, studentId);
            ResultSet rs2 = ps2.executeQuery();
            while (rs2.next()) {
                model.addRow(new Object[]{
                    rs2.getString("subject_name"), rs2.getInt("marks"),
                    rs2.getString("grade"), rs2.getString("result_status")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}