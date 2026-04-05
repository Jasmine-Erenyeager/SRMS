package com.srms;

import java.sql.*;
import javax.swing.JOptionPane;

public class Admin {

    // ================= ADD STUDENT =================
    public static void addStudent() {
        try {
            Connection con = DBConnection.getConnection();

            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Student ID:"));
            String name = JOptionPane.showInputDialog("Enter Student Name:");
            String branch = JOptionPane.showInputDialog("Enter Branch:");
            int year = Integer.parseInt(JOptionPane.showInputDialog("Enter Year:"));
            String password = JOptionPane.showInputDialog("Enter Password:");

            String sql = "INSERT INTO students(student_id,name,branch,year,password) VALUES(?,?,?,?,?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, branch);
            ps.setInt(4, year);
            ps.setString(5, password);

            ps.executeUpdate();
            JOptionPane.showMessageDialog(null, "✅ Student Added Successfully");
            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    // ================= UPDATE STUDENT =================
    public static void updateStudent() {
        try {
            Connection con = DBConnection.getConnection();

            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Student ID to Update:"));
            String name = JOptionPane.showInputDialog("Enter New Name:");

            String sql = "UPDATE students SET name=? WHERE student_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setInt(2, id);

            int rows = ps.executeUpdate();
            if (rows > 0)
                JOptionPane.showMessageDialog(null, "✅ Student Updated");
            else
                JOptionPane.showMessageDialog(null, "❌ Student Not Found");
            
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    // ================= DELETE STUDENT =================
    public static void deleteStudent() {
        try {
            Connection con = DBConnection.getConnection();

            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Student ID to Delete:"));

            String sql = "DELETE FROM students WHERE student_id=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);

            int rows = ps.executeUpdate();
            if (rows > 0)
                JOptionPane.showMessageDialog(null, "✅ Student Deleted");
            else
                JOptionPane.showMessageDialog(null, "❌ Student Not Found");
            
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    // ================= ADD MARKS =================
    public static void addMarks() {
        try {
            Connection con = DBConnection.getConnection();

            int studentId = Integer.parseInt(JOptionPane.showInputDialog("Enter Student ID:"));
            int mathsMarks = Integer.parseInt(JOptionPane.showInputDialog("Enter Maths Marks:"));
            int dbmsMarks = Integer.parseInt(JOptionPane.showInputDialog("Enter DBMS Marks:"));
            int javaMarks = Integer.parseInt(JOptionPane.showInputDialog("Enter Java Marks:"));

            String[] subjects = {"Maths", "DBMS", "Java"};
            int[] marksArray = {mathsMarks, dbmsMarks, javaMarks};

            for (int i = 0; i < subjects.length; i++) {
                int marks = marksArray[i];
                String grade;

                if (marks >= 90) grade = "A+";
                else if (marks >= 80) grade = "A";
                else if (marks >= 70) grade = "B";
                else if (marks >= 60) grade = "C";
                else grade = "F";

                String status = grade.equals("F") ? "Fail" : "Pass";

                // Check if exists
                String checkQuery = "SELECT * FROM marks WHERE student_id=? AND subject_name=?";
                PreparedStatement psCheck = con.prepareStatement(checkQuery);
                psCheck.setInt(1, studentId);
                psCheck.setString(2, subjects[i]);
                ResultSet rs = psCheck.executeQuery();

                if (rs.next()) {
                    String updateQuery = "UPDATE marks SET marks=?, grade=?, result_status=? WHERE student_id=? AND subject_name=?";
                    PreparedStatement psUpdate = con.prepareStatement(updateQuery);
                    psUpdate.setInt(1, marks);
                    psUpdate.setString(2, grade);
                    psUpdate.setString(3, status);
                    psUpdate.setInt(4, studentId);
                    psUpdate.setString(5, subjects[i]);
                    psUpdate.executeUpdate();
                } else {
                    String insertQuery = "INSERT INTO marks(student_id, subject_name, marks, grade, result_status) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement psInsert = con.prepareStatement(insertQuery);
                    psInsert.setInt(1, studentId);
                    psInsert.setString(2, subjects[i]);
                    psInsert.setInt(3, marks);
                    psInsert.setString(4, grade);
                    psInsert.setString(5, status);
                    psInsert.executeUpdate();
                }
            }
            JOptionPane.showMessageDialog(null, "✅ Marks Added/Updated Successfully!");
            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error adding marks: " + e.getMessage());
        }
    }

    // ================= VIEW ALL STUDENTS =================
    public static void viewAllStudents() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");

            StringBuilder sb = new StringBuilder("ID | Name | Branch | Year\n--------------------------\n");
            while (rs.next()) {
                sb.append(rs.getInt("student_id")).append(" | ")
                  .append(rs.getString("name")).append(" | ")
                  .append(rs.getString("branch")).append(" | ")
                  .append(rs.getInt("year")).append("\n");
            }
            JOptionPane.showMessageDialog(null, new javax.swing.JTextArea(sb.toString()));
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= GENERATE REPORT =================
    public static void generateSingleReport() {
        try {
            Connection con = DBConnection.getConnection();
            int id = Integer.parseInt(JOptionPane.showInputDialog("Enter Student ID:"));

            String sql = "SELECT s.student_id, s.name, m.subject_name, m.marks, m.grade, m.result_status " +
                         "FROM students s JOIN marks m ON s.student_id = m.student_id " +
                         "WHERE s.student_id = ? ORDER BY m.subject_name";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            StringBuilder sb = new StringBuilder();
            boolean found = false;
            int total = 0;

            while (rs.next()) {
                if (!found) {
                    sb.append("ID: ").append(rs.getInt("student_id")).append("\n");
                    sb.append("Name: ").append(rs.getString("name")).append("\n");
                    sb.append("-------------------\n");
                    found = true;
                }
                sb.append(rs.getString("subject_name")).append(": ").append(rs.getInt("marks"))
                  .append(" | Grade: ").append(rs.getString("grade")).append("\n");
                total += rs.getInt("marks");
            }

            if (!found) {
                JOptionPane.showMessageDialog(null, "❌ Record Not Found");
            } else {
                sb.append("-------------------\nTotal: ").append(total);
                JOptionPane.showMessageDialog(null, sb.toString());
            }
            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}