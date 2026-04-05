package com.srms;

import javax.swing.JOptionPane;

public class AdminMenu {

    public static void showMenu() {
        String[] options = {
            "Add Student", 
            "Update Student", 
            "Delete Student", 
            "Add Marks", 
            "View All Students", 
            "Generate Report", 
            "Logout"
        };

        while (true) {
            int choice = JOptionPane.showOptionDialog(
                null, 
                "Select an Administrative Task", 
                "SRMS Admin Menu", 
                JOptionPane.DEFAULT_OPTION, 
                JOptionPane.PLAIN_MESSAGE, 
                null, 
                options, 
                options[0]
            );

            // choice corresponds to the index of the options array
            switch (choice) {
                case 0: Admin.addStudent(); break;
                case 1: Admin.updateStudent(); break;
                case 2: Admin.deleteStudent(); break;
                case 3: Admin.addMarks(); break;
                case 4: Admin.viewAllStudents(); break;
                case 5: Admin.generateSingleReport(); break;
                case 6: 
                case -1: // -1 is for if they close the window
                    JOptionPane.showMessageDialog(null, "Logging out...");
                    return; 
                default:
                    return;
            }
        }
    }
}