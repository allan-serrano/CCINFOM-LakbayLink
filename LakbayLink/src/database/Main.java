package database;

import services.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

public class Main {
	public static void main(String[] args) {
		Scanner scan = new Scanner(System.in);
		while(true) {
			// get username
			System.out.print("Username: ");
			String username = scan.nextLine().trim();
							
			// get password
			System.out.print("Password: ");
			String password = scan.nextLine().trim();
			
			try {
				DBConnection.setUser(username, password);
				try (
					Connection connection = DBConnection.getConnection();
					Statement statement = connection.createStatement()
					) {
					// create database
					String sql = Files.readString(
									Path.of("src", "database", "GROUP02 Project Initial DB Creation Script.sql")); // CHANGE PATH TO WHERE THE CREATION SCRIPT IS
						
					
					// remove single line comments
					sql = sql.replaceAll("(?m)^\\s*--.*$", "");
		
					// remove block comments
					sql = sql.replaceAll("(?s)/\\*.*?\\*/", "");
					
					// extract each command
					String[] commands = sql.split(";");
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
					try (ResultSet results = statement.executeQuery("SELECT opno, opname FROM operators;")) { 
						while (results.next()) {
							String id = results.getString("opno");
							String name = results.getString("opname");
							
							System.out.println("OPNO: " + id
											+ ", Name: " + name);
						}
					}
					
					// feel free to change this to show ur part's menu
					PassengerRecords.recordsMenu();
					
					DBConnection.closeConnection();
					break;
				// TODO: DISCUSS WHAT TO DO WITH CONVENTIONAL EXCEPTIONS
				} catch (IOException e) {
				    System.out.println("Could not read script: " + e.getMessage());
				    break;
				}
			} catch(SQLException e) {
				// error code: 1045 is for invalid username/password
				// error code: 1044 is for denied access to database
				// error code: 1143 is for insufficient permissions (command denied)
			    int errorCode = e.getErrorCode();
			    
			    boolean endProgram = false;

			    switch (errorCode) {
				    case 1045:
				        System.out.println("\n[!] Invalid username or password! Try again!\n");
				        continue; // retry login
				    case 1044:
				    case 1142:
				    case 1143:
				        System.out.println("\n[!] You do not have permission to access this resource.");
				        break;
				    default:
				        System.out.println("\n" + e.getMessage());
				        e.printStackTrace();
				        endProgram = true;
				        break;
			    }
			    
			    if (endProgram) { 
			    	scan.close();
			    	break;
			    }
			}
		}
        scan.close();
	}
}
