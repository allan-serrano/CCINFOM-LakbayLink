package database;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Scanner;

public class Main {
	private static Connection connection = null;
	public static void main(String[] args) {
		Scanner scan = new Scanner(System.in);
			
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
				
			String URL = "jdbc:mysql://localhost:3306/";
				
			// get username
			System.out.print("Username: ");
			String username = scan.nextLine();
				
			// get password
			System.out.print("Password: ");
			String password = scan.nextLine();
					
			connection = DriverManager.getConnection(URL, username, password);
				
			// create database
			String sql = Files.readString(
							Path.of("C:\\Users\\Allan\\Downloads\\GROUP02 Project Initial DB Creation Script.sql")); // CHANGE PATH TO WHERE THE CREATION SCRIPT IS
				
			
			// remove single line comments
			sql = sql.replaceAll("(?m)^\\s*--.*$", "");

			// remove block comments
			sql = sql.replaceAll("(?s)/\\*.*?\\*/", "");
			
			// extract each command
			String[] commands = sql.split(";");
				
			Statement statement = connection.createStatement();
				
			// execute each command if it exists
			for (String command : commands) {
				if (!command.trim().isEmpty()) {
					statement.execute(command);
				}
			}
			
			// check if database has been created
			ResultSet results = statement.executeQuery("SELECT opno, opname FROM operators;");
			
			while (results.next()) {
				String id = results.getString("opno");
				String name = results.getString("opname");
				
				System.out.println("OPNO: " + id
								+ ", Name: " + name);
			}
				
			statement.close();
	        connection.close();
				
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
