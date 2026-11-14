package database;

import services.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.Scanner;

public class Main {
	private static Connection connection = null;
	public static void main(String[] args) {
		Scanner scan = new Scanner(System.in);
		// get username
		System.out.print("Username: ");
		String username = scan.nextLine();
						
		// get password
		System.out.print("Password: ");
		String password = scan.nextLine();
			
		try {
			// login user
			DBConnection.setUser(username, password);
			
			// setup connection
			connection = DBConnection.getConnection();
				
			// create database
			String sql = Files.readString(
							Path.of("C:\\Users\\Allan\\OneDrive\\Desktop\\CCINFOM-LakbayLink\\GROUP02 Project Initial DB Creation Script.sql")); // CHANGE PATH TO WHERE THE CREATION SCRIPT IS
				
			
			// remove single line comments
			sql = sql.replaceAll("(?m)^\\s*--.*$", "");

			// remove block comments
			sql = sql.replaceAll("(?s)/\\*.*?\\*/", "");
			
			// extract each command
			String[] commands = sql.split(";");
				
			Statement statement = connection.createStatement();

			System.out.println("Total commands detected: " + commands.length);
				
			for (int i = 0; i < commands.length; i++) {
			    String command = commands[i].trim();

			    if (!command.isEmpty()) {
			        System.out.println("BEFORE #" + (i + 1));
			        System.out.println(command);

			        statement.execute(command);

			        System.out.println("AFTER #" + (i + 1));
			    }
			}

			System.out.println("ALL COMMANDS COMPLETED!");
			
			// check if database has been created
			ResultSet results = statement.executeQuery("SELECT opno, opname FROM operators;");
			
			while (results.next()) {
				String id = results.getString("opno");
				String name = results.getString("opname");
				
				System.out.println("OPNO: " + id
								+ ", Name: " + name);
			}
			
			// feel free to change this to show ur part's menu
			PassengerRecords.recordsMenu();
			
			statement.close();
	        connection.close();
	        scan.close();
				
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
