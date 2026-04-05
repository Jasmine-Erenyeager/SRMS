package com.srms;

import java.sql.*;
import javax.swing.*; // This covers JOptionPane and JTextArea

public class NewAdmin {

    public static void generateSingleReport() {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            String input = JOptionPane.showInputDialog("Enter Student ID to Generate Report:");

            if (input == null || input.trim().isEmpty()) {
                return; 
            }

            int id = Integer.parseInt(input.trim());

            String sql = "SELECT s.student_id, s.name, m.subject_name, m.marks, m.grade, m.result_status " +
                         "FROM students s JOIN marks m ON s.student_id = m.student_id " +
                         "WHERE s.student_id = ? ORDER BY m.subject_name";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            boolean found = false;
            int totalMarks = 0;

            while (rs.next()) {
                if (!found) {
                    sb.append("==========================\n");
                    sb.append("ID: ").append(rs.getInt("student_id")).append("\n");
                    sb.append("Name: ").append(rs.getString("name")).append("\n");
                    sb.append("==========================\n");
                    found = true;
                }
                sb.append(rs.getString("subject_name"))
                  .append(": ").append(rs.getInt("marks"))
                  .append(" (").append(rs.getString("grade")).append(")\n");
                
                totalMarks += rs.getInt("marks");
            }

            if (!found) {
                JOptionPane.showMessageDialog(null, "❌ No marks found for Student ID: " + id);
            } else {
                sb.append("--------------------------\n");
                sb.append("TOTAL MARKS: ").append(totalMarks).append("\n");
                // Using JTextArea makes the report look like a real document
                JOptionPane.showMessageDialog(null, new JTextArea(sb.toString()));
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "❌ Please enter a numeric Student ID.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "❌ Database Error: " + e.getMessage());
        } finally {
            // This finally block ensures the connection closes even if an error occurs
            try { 
                if (con != null) con.close(); 
            } catch (SQLException e) { 
                e.printStackTrace(); 
            }
        }
    }
}