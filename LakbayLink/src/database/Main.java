package database;

import services.*;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

import dao.BusesDAO;
import dao.InspectionsDAO;
import dao.LocationRefDAO;
import dao.OperatorsDAO;
import dao.PassengersDAO;
import dao.TripStatusRefDAO;
import dao.TripsDAO;

public class Main {
	public static void main(String[] args) {
		Scanner scan = new Scanner(System.in);
		while(true) {
			// get username
			System.out.print("Username: ");
			String username = scan.nextLine().trim();
							
			// get password
			System.out.print("Password: ");
			String password = scan.nextLine();
			
			try {
				DBConnection.setUser(username, password);
				try (
					Connection connection = DBConnection.getConnection();
					Statement statement = connection.createStatement()
					) {
<<<<<<< HEAD

					BusesDAO.setConnection();
					OperatorsDAO.setConnection();
					InspectionsDAO.setConnection();
					TripsDAO.setConnection();
					PassengersDAO.setConnection();
					TripStatusRefDAO.setConnection();
					LocationRefDAO.setConnection();
=======
>>>>>>> origin/BookingsModelAndService
					
					// feel free to change this to show ur part's menu
					Menu.displayMenu(scan);
					
					DBConnection.closeConnection();
					break;
				// TODO: DISCUSS WHAT TO DO WITH CONVENTIONAL EXCEPTIONS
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
				        System.out.println("\n[!] Access denied to the database.");
				        break;
				    case 1142:
				        System.out.println("\n[!] You do not have permission to execute this command.");
				        break;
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