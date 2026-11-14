package services;
import models.Passengers;
import database.DBConnection;
import java.util.*;
import java.sql.*;

public class PassengerRecords {
	private static Scanner scan = new Scanner(System.in);
	private static Connection connection = null;
	
	public static void recordsMenu() throws SQLException{
		while(true) {
			System.out.println("\n========Passenger Records========"
							+ "\n\n[1] Registration"
							+ "\n\n[2] Update"
							+ "\n\n[3] Search");
			
			int choice = 0;
			
			// input error control
			while(true) {
				try {
					System.out.print("\nChoice: ");
					String input = scan.nextLine();
					choice = Integer.parseInt(input);
								
					if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
						break;
				} catch(IllegalArgumentException e) {
						System.out.println(e.getMessage());
				}
			}
			
			switch(choice) {
				case 1:
					registration();
					break;
				case 2:
					update();
					break;
				case 3:
					search();
					break;
			}
			
			System.out.println("\nReturn to Passenger Records?[Y/N]: ");
			String goback;
			boolean quit = false;
			while(true) {
				try {
					goback = scan.nextLine();
					
					switch(goback.trim().toUpperCase()) {
						case "Y": 
							break;
						case "N":
							quit = true;
							break;
						default:
							throw new IllegalArgumentException("Invalid input! Please try again.");
					}
					
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			if (quit) break;
		}
	}
	
	public static void displayPassenger(Passengers passenger) {
		// check if record has a email
		boolean hasEmail = true;
		try {
			passenger.getEmail();
		} catch (Exception e) {
			hasEmail = false;
		}
				
		// display passenger record
		System.out.print("Passno: " + passenger.getPassno()
							+", Name: " + passenger.getFullname()
							+", Phone: " + passenger.getPhone());
		if (hasEmail) System.out.print(", Email: " + passenger.getEmail());
		System.out.println();
	}
	
	public static ArrayList<Passengers> getMatches(String input, int choice) throws SQLException {
		PreparedStatement statement;
		
		switch (choice) {
		    case 1:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE passno = ?");
		        statement.setInt(1, Integer.parseInt(input.trim()));
		        break;
		    case 2:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE fullname LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		    default:
		        statement = connection.prepareStatement(
		                "SELECT passno, fullname, phone, email FROM passengers WHERE phone LIKE ?");
		        statement.setString(1, "%" + input + "%");
		        break;
		}
		
		ResultSet results = statement.executeQuery();
		
		// convert data to objects
		// we do this to prevent data leakage from not closing statements
		ArrayList<Passengers> passengers = new ArrayList<Passengers>();
		while (results.next()) {
			String id = results.getString("passno");
			String name = results.getString("fullname");
			String phone = results.getString("phone");
			String email = results.getString("email");
			
			passengers.add(new Passengers(id, name, phone, email));
		}
		
		return passengers;
	}
	
	public static void registration() throws SQLException{
		
			connection = DBConnection.getConnection();
			
			System.out.println("\n========REGISTRATION========");
			
			// get name
			System.out.print("\nFull Name (First Name, Last Name): ");
			String name = scan.nextLine();
			
			// get number
			System.out.print("Phone Number: ");
			String phone = scan.nextLine();
			
			// get email
			System.out.print("Do you want to add an Email?[Y/N]: ");
			String hasEmail;
			String email = null;
			
			while(true) {
				try {
					hasEmail = scan.nextLine();
					
					switch(hasEmail.trim().toUpperCase()) {
						case "Y": 
							System.out.print("Email: ");
							email = scan.nextLine();
							break;
						case "N":
							break;
						default:
							throw new IllegalArgumentException("Invalid input! Please try again.");
					}
					
					break;
				} catch(IllegalArgumentException e) {
					System.out.println(e.getMessage());
				}
			}
			
			
			// get total passengers
			PreparedStatement statement = connection.prepareStatement(
	                "SELECT count(*) AS total FROM passengers;");
			
			int total = 0;

			try (ResultSet result = statement.executeQuery()) {
			    if (result.next()) {
			        total = result.getInt("total");
			    }
			}
			
			if(total > 0) total++;
			
			int zeroes = 5;
			
			// get the digits of total
			int total_digits = 0;
			int temp = total;
			while(temp > 0) {
				temp /= 10;
				total_digits++;
				
			}
			
			zeroes -= total_digits;
			
			// example id: PAX00073
			String id = "PAX";
			
			// append zeroes if any
			while(zeroes > 0) {
				id += "0";
				zeroes--;
			}
			
			// append unique number
			id += total;
			
			if(email != null) {
				statement = connection.prepareStatement(
					"INSERT INTO passengers (passno, fullname, phone, email) VALUES (?, ?, ?, ?)");
				statement.setString(1, id);
				statement.setString(2, name);
				statement.setString(3, phone);
				statement.setString(4, email);
			}
			else {
				statement = connection.prepareStatement(
						"INSERT INTO passengers (passno, fullname, phone) VALUES (?, ?, ?)");
					statement.setString(1, id);
					statement.setString(2, name);
					statement.setString(3, phone);
			}
			
			int inserted = statement.executeUpdate();
			statement.close();
			
			if(inserted > 0) System.out.println("Successfully Registered!");
	}
	
	public static Passengers search() throws SQLException{
		connection = DBConnection.getConnection();
			
		System.out.println("\n========SEARCH========");
		System.out.println("\nSearch By:");
		System.out.println("[1] - Passenger Number"
								+ "\n[2] - Name"
								+ "\n[3] - Telephone Number");
			
		int choice;
			
		// input error control
		while(true) {
			try {
				System.out.print("\nChoice: ");
				String input = scan.nextLine();
				choice = Integer.parseInt(input);
					
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}
			
		// get passno/name/phone no.
		System.out.print("Input: ");
		ArrayList<Passengers> passengers = getMatches(scan.nextLine(), choice);
			
		// print matches
		int ctr = 1;
		System.out.println("[0] NO MATCH");
		for (Passengers passenger : passengers) {
				
			System.out.print("[" + ctr + "] ");
			displayPassenger(passenger);
			ctr++;
		}
		
		System.out.print("\nEnter the index of your correct match: ");
		int index = Integer.parseInt(scan.nextLine());
		
		// TODO: ADD CASE FOR WHEN THERE IS NO MATCH
		return passengers.get(index - 1);
	}
	
	public static void update() throws SQLException, NullPointerException{
		connection = DBConnection.getConnection();
			
		System.out.println("\n========UPDATE========");
		
		Passengers passenger = null;
		try {
			passenger = search();
		} catch(Exception e) {
			e.printStackTrace();
		}
		
		if (passenger == null) throw new NullPointerException("Passenger was not found.");
		
		
		displayPassenger(passenger);
		
		System.out.println("\nEdit:");
		System.out.println("[1] - Name"
						+ "\n[2] - Telephone Number"
						+ "\n[3] - Email");
		
		int choice = 0;
		// input error control
		while(true) {
			try {
				System.out.print("\nChoice: ");
				String input = scan.nextLine();
				choice = Integer.parseInt(input);
							
				if (choice <= 0 || choice > 3) throw new IllegalArgumentException("Invalid input! Please try again.");
				break;
			} catch(IllegalArgumentException e) {
				System.out.println(e.getMessage());
			}
		}
		
		displayPassenger(passenger);
		String new_input = null;
		PreparedStatement statement = null;
		
		switch(choice) {
			case 1: 
				System.out.print("New Name: ");
				new_input = scan.nextLine();
				
				statement = connection.prepareStatement(
		                "UPDATE passengers SET fullname = ? WHERE passno = ?;");
				break;
			case 2:
				System.out.print("New Phone: ");
				new_input = scan.nextLine();
				
				statement = connection.prepareStatement(
		                "UPDATE passengers SET phone = ? WHERE passno = ?;");
				break;
			case 3:
				System.out.print("New Email: ");
				new_input = scan.nextLine();
				
				statement = connection.prepareStatement(
		                "UPDATE passengers SET email = ? WHERE passno = ?;");
				break;
		}
		
		statement.setString(1, new_input);
		statement.setString(2, passenger.getPassno());
		
		statement.executeUpdate();
		
		System.out.println("Successfully edited!");
		statement.close();
	}
}
