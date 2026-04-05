package com.srms;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class Student {
	public static void login() {

	    Scanner sc = new Scanner(System.in);
	    sc.close();

	    System.out.print("Enter Student ID: ");
	    String id = sc.next();

	    try {
	        Connection con = DBConnection.getConnection();

	        String query = "SELECT * FROM students WHERE student_id=?";
	        PreparedStatement ps = con.prepareStatement(query);
	        ps.setString(1, id);

	        ResultSet rs = ps.executeQuery();

	        if (rs.next()) {

	            System.out.println("\n===== STUDENT DETAILS =====");
	            System.out.println("Name: " + rs.getString("name"));
	            System.out.println("Branch: " + rs.getString("branch"));
	            System.out.println("Year: " + rs.getInt("year"));

	        } else {
	            System.out.println("Student Not Found!");
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
}