package com.srms;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {
    private static final long serialVersionUID = 1L;

    public Login() {
        // --- 1. WINDOW SETTINGS ---
        setTitle("SRMS Portal - Login");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new GridLayout(3, 1, 20, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        mainPanel.setBackground(new Color(245, 245, 245));

        JLabel lblHeader = new JLabel("SELECT LOGIN TYPE", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));

        JButton btnAdmin = new JButton("ADMIN LOGIN");
        JButton btnStudent = new JButton("STUDENT LOGIN");

        // Styling
        btnAdmin.setBackground(new Color(41, 128, 185));
        btnAdmin.setForeground(Color.WHITE);
        btnAdmin.setFont(new Font("Arial", Font.BOLD, 14));

        btnStudent.setBackground(new Color(39, 174, 96));
        btnStudent.setForeground(Color.WHITE);
        btnStudent.setFont(new Font("Arial", Font.BOLD, 14));

        btnAdmin.addActionListener(e -> showLoginDialog("Admin"));
        btnStudent.addActionListener(e -> showLoginDialog("Student"));

        mainPanel.add(lblHeader);
        mainPanel.add(btnAdmin);
        mainPanel.add(btnStudent);
        add(mainPanel);
    }

    private void showLoginDialog(String type) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JLabel lblUser = new JLabel(type.equals("Admin") ? "Username:" : "Student ID:");
        JLabel lblPass = new JLabel("Password:");
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        panel.add(lblUser);
        panel.add(txtUser);
        panel.add(lblPass);
        panel.add(txtPass);

        int result = JOptionPane.showConfirmDialog(this, panel, type + " Login", 
                     JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword());
            
            if (type.equals("Admin")) {
                verifyLogin("SELECT * FROM admin WHERE username=? AND password=?", user, pass, true);
            } else {
                // CHANGED 'id' TO 'student_id' TO FIX YOUR ERROR
                verifyLogin("SELECT * FROM students WHERE student_id=? AND password=?", user, pass, false);
            }
        }
    }

    private void verifyLogin(String sql, String user, String pass, boolean isAdmin) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, user);
            ps.setString(2, pass);
            
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                MainDashboard md = new MainDashboard();
                md.enableAdminFeatures(isAdmin); 
                md.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid ID or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
            ex.printStackTrace(); 
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}