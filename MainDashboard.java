package com.srms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class MainDashboard extends JFrame {
    private static final long serialVersionUID = 1L;
    private JTable resultTable;
    private DefaultTableModel tableModel;
    private JButton btnAddMarks;
    private JLabel lblStatus;

    public MainDashboard() {
        setTitle("SRMS Admin Dashboard");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // TOP PANEL
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topPanel.setBackground(new Color(236, 240, 241));
        
        JTextField txtSearch = new JTextField(10);
        JButton btnSearch = new JButton("Search ID");
        topPanel.add(new JLabel("Search Student ID:"));
        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        add(topPanel, BorderLayout.NORTH);

        // SIDEBAR
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(44, 62, 80));
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        btnAddMarks = new JButton("ADD/UPDATE MARKS");
        JButton btnViewAll = new JButton("VIEW ALL");
        JButton btnLogout = new JButton("LOGOUT");

        // Styling
        btnAddMarks.setMaximumSize(new Dimension(210, 40));
        btnViewAll.setMaximumSize(new Dimension(210, 40));
        btnLogout.setMaximumSize(new Dimension(210, 40));
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);

        sidebar.add(btnAddMarks); sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnViewAll); sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        add(sidebar, BorderLayout.WEST);

        // TABLE
        String[] columns = {"ID", "Subject", "Marks", "Grade", "Status", "Section"};
        tableModel = new DefaultTableModel(columns, 0);
        resultTable = new JTable(tableModel);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);

        lblStatus = new JLabel(" Total Records: 0");
        add(lblStatus, BorderLayout.SOUTH);

        // ACTIONS
        // Make sure this matches your file name 'AddMark'
        btnAddMarks.addActionListener(e -> new AddMarks().setVisible(true));
        btnSearch.addActionListener(e -> loadData("id", txtSearch.getText().trim()));
        btnViewAll.addActionListener(e -> loadData("all", ""));
        btnLogout.addActionListener(e -> { this.dispose(); new Login().setVisible(true); });

        loadData("all", "");
    }

    private void loadData(String type, String value) {
        tableModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT m.student_id, m.subject_name, m.marks, m.grade, m.result_status, s.section " +
                         "FROM marks m JOIN students s ON m.student_id = s.student_id";
            if (type.equals("id") && !value.isEmpty()) sql += " WHERE m.student_id = ?";
            
            PreparedStatement ps = con.prepareStatement(sql);
            if (type.equals("id") && !value.isEmpty()) ps.setString(1, value);
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("student_id"), rs.getString("subject_name"),
                    rs.getInt("marks"), rs.getString("grade"),
                    rs.getString("result_status"), rs.getString("section")
                });
            }
            lblStatus.setText(" Total Records: " + tableModel.getRowCount());
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void enableAdminFeatures(boolean isAdmin) {
        btnAddMarks.setVisible(isAdmin);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainDashboard().setVisible(true));
    }
}