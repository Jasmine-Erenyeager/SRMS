package com.srms;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddMarks extends JFrame {
    private static final long serialVersionUID = 1L;

    public AddMarks() {
        // --- 1. WINDOW SETTINGS ---
        setTitle("Admin - Add/Update Student Marks");
        setSize(450, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // --- 2. FORM PANEL ---
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 25));
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JTextField txtId = new JTextField();
        JTextField txtMaths = new JTextField();
        JTextField txtDbms = new JTextField();
        JTextField txtJava = new JTextField();

        Font labelFont = new Font("Arial", Font.BOLD, 14);
        
        formPanel.add(createLabel("Student ID:", labelFont));
        formPanel.add(txtId);
        formPanel.add(createLabel("Maths Marks:", labelFont));
        formPanel.add(txtMaths);
        formPanel.add(createLabel("DBMS Marks:", labelFont));
        formPanel.add(txtDbms);
        formPanel.add(createLabel("Java Marks:", labelFont));
        formPanel.add(txtJava);

        add(formPanel, BorderLayout.CENTER);

        // --- 3. SAVE BUTTON ---
        JButton btnSave = new JButton("UPDATE ALL MARKS");
        btnSave.setFont(new Font("Arial", Font.BOLD, 16));
        btnSave.setBackground(new Color(46, 204, 113));
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(0, 60));

        btnSave.addActionListener(e -> {
            try (Connection con = DBConnection.getConnection()) {
                int studentId = Integer.parseInt(txtId.getText().trim());
                
                String[] subjects = {"Maths", "DBMS", "Java"};
                int[] marksArray = {
                    Integer.parseInt(txtMaths.getText().trim()),
                    Integer.parseInt(txtDbms.getText().trim()),
                    Integer.parseInt(txtJava.getText().trim())
                };

                for (int i = 0; i < subjects.length; i++) {
                    int marks = marksArray[i];
                    String grade = (marks >= 90) ? "A+" : (marks >= 80) ? "A" : (marks >= 70) ? "B" : (marks >= 60) ? "C" : "F";
                    String status = grade.equals("F") ? "Fail" : "Pass";

                    // The "Upsert" logic: Insert if new, Update if exists
                    String sql = "INSERT INTO marks (student_id, subject_name, marks, grade, result_status) " +
                                 "VALUES (?, ?, ?, ?, ?) " +
                                 "ON DUPLICATE KEY UPDATE marks = ?, grade = ?, result_status = ?";
                    
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, studentId);
                    ps.setString(2, subjects[i]);
                    ps.setInt(3, marks);
                    ps.setString(4, grade);
                    ps.setString(5, status);
                    
                    // Parameters for the Update part
                    ps.setInt(6, marks);
                    ps.setString(7, grade);
                    ps.setString(8, status);

                    ps.executeUpdate();
                }

                JOptionPane.showMessageDialog(this, "✅ Marks for Student ID " + studentId + " updated!");
                this.dispose(); // Close window after success

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "❌ Please enter valid numbers for ID and Marks.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        add(btnSave, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        return label;
    }
}